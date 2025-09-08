package com.proiect.camin.ui.chat;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.model.CreateMessageDto;
import com.proiect.camin.model.MessageDto;
import com.proiect.camin.network.ChatApi;
import com.proiect.camin.network.RetrofitProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatViewModel extends AndroidViewModel {

    private static final String TAG = "ChatViewModel";
    private static final int AUTO_REFRESH_INTERVAL = 5000; // 5 seconds

    private final ChatApi chatApi;
    private final TokenStore tokenStore;
    private final Handler refreshHandler;

    // LiveData
    private final MutableLiveData<List<MessageDto>> messages = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> messageSent = new MutableLiveData<>();
    private final MutableLiveData<Boolean> autoRefresh = new MutableLiveData<>();

    // Chat state
    private Long currentUserId;
    private Long roommateId;
    private Long roomId;
    private boolean isInitialized = false;
    private Call<List<MessageDto>> currentCall;

    public ChatViewModel(@NonNull Application application) {
        super(application);
        this.chatApi = RetrofitProvider.getChatApi(application);
        this.tokenStore = TokenStore.getInstance(application);
        this.refreshHandler = new Handler(Looper.getMainLooper());
        
        this.currentUserId = tokenStore.getUserId();
    }

    // Public API
    public void initialize(Long roommateId, Long roomId) {
        this.roommateId = roommateId;
        this.roomId = roomId;
        this.isInitialized = true;
        
        Log.d(TAG, "Initialized chat: currentUserId=" + currentUserId + 
                  ", roommateId=" + roommateId + ", roomId=" + roomId);
    }

    public void loadMessages() {
        if (!isInitialized || currentUserId == null || roommateId == null) {
            error.setValue("Chat nu a fost inițializat corect");
            return;
        }

        // Cancel previous call if still running
        if (currentCall != null && !currentCall.isExecuted()) {
            currentCall.cancel();
        }

        loading.setValue(true);
        error.setValue(null);

        currentCall = chatApi.getConversation(currentUserId, roommateId);
        currentCall.enqueue(new Callback<List<MessageDto>>() {
            @Override
            public void onResponse(Call<List<MessageDto>> call, Response<List<MessageDto>> response) {
                loading.setValue(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    List<MessageDto> messageList = response.body();
                    messages.setValue(messageList);
                    
                    Log.d(TAG, "Loaded " + messageList.size() + " messages");
                    
                    // Start auto-refresh if we have messages
                    if (!messageList.isEmpty()) {
                        startAutoRefresh();
                    }
                } else {
                    String errorMsg = "Eroare la încărcarea mesajelor: " + response.code();
                    error.setValue(errorMsg);
                    Log.e(TAG, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<List<MessageDto>> call, Throwable t) {
                loading.setValue(false);
                if (!call.isCanceled()) {
                    String errorMsg = "Eroare de rețea: " + t.getMessage();
                    error.setValue(errorMsg);
                    Log.e(TAG, errorMsg, t);
                }
            }
        });
    }

    public void sendMessage(String content) {
        if (!isInitialized || currentUserId == null || roommateId == null) {
            error.setValue("Chat nu a fost inițializat corect");
            return;
        }

        if (content.trim().isEmpty()) {
            error.setValue("Mesajul nu poate fi gol");
            return;
        }

        loading.setValue(true);
        error.setValue(null);
        messageSent.setValue(false);

        CreateMessageDto createMessage = new CreateMessageDto(roommateId, content.trim());

        chatApi.sendMessage(currentUserId, createMessage).enqueue(new Callback<MessageDto>() {
            @Override
            public void onResponse(Call<MessageDto> call, Response<MessageDto> response) {
                loading.setValue(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    messageSent.setValue(true);
                    Log.d(TAG, "Message sent successfully");
                    
                    // Add message to current list for immediate UI update
                    List<MessageDto> currentMessages = messages.getValue();
                    if (currentMessages == null) {
                        currentMessages = new ArrayList<>();
                    } else {
                        currentMessages = new ArrayList<>(currentMessages);
                    }
                    currentMessages.add(response.body());
                    messages.setValue(currentMessages);
                    
                } else {
                    String errorMsg = "Eroare la trimiterea mesajului: " + response.code();
                    error.setValue(errorMsg);
                    Log.e(TAG, errorMsg);
                }
            }

            @Override
            public void onFailure(Call<MessageDto> call, Throwable t) {
                loading.setValue(false);
                String errorMsg = "Eroare de rețea: " + t.getMessage();
                error.setValue(errorMsg);
                Log.e(TAG, errorMsg, t);
            }
        });
    }

    public void markMessagesAsRead() {
        if (!isInitialized || currentUserId == null || roomId == null) {
            return;
        }

        chatApi.markMessagesAsRead(currentUserId, roomId).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Messages marked as read");
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Log.e(TAG, "Failed to mark messages as read", t);
            }
        });
    }

    private void startAutoRefresh() {
        stopAutoRefresh(); // Stop any existing refresh
        
        refreshHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isInitialized) {
                    autoRefresh.setValue(true);
                    refreshHandler.postDelayed(this, AUTO_REFRESH_INTERVAL);
                }
            }
        }, AUTO_REFRESH_INTERVAL);
    }

    private void stopAutoRefresh() {
        refreshHandler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopAutoRefresh();
        if (currentCall != null && !currentCall.isExecuted()) {
            currentCall.cancel();
        }
    }

    // Getters for LiveData
    public LiveData<List<MessageDto>> getMessages() { return messages; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getMessageSent() { return messageSent; }
    public LiveData<Boolean> getAutoRefresh() { return autoRefresh; }
}
