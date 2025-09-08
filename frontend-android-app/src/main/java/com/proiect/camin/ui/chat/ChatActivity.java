package com.proiect.camin.ui.chat;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.proiect.camin.databinding.ActivityChatBinding;
import com.proiect.camin.ui.chat.adapter.MessagesAdapter;

public class ChatActivity extends AppCompatActivity {

    private static final String TAG = "ChatActivity";
    private static final String EXTRA_ROOMMATE_ID = "roommate_id";
    private static final String EXTRA_ROOMMATE_NAME = "roommate_name";
    private static final String EXTRA_ROOM_ID = "room_id";

    private ActivityChatBinding binding;
    private ChatViewModel viewModel;
    private MessagesAdapter adapter;

    public static Intent newIntent(Context context, Long roommateId, String roommateName, Long roomId) {
        Intent intent = new Intent(context, ChatActivity.class);
        intent.putExtra(EXTRA_ROOMMATE_ID, roommateId);
        intent.putExtra(EXTRA_ROOMMATE_NAME, roommateName);
        intent.putExtra(EXTRA_ROOM_ID, roomId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupActionBar();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
        observeViewModel();
        
        loadInitialData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupActionBar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            String roommateName = getIntent().getStringExtra(EXTRA_ROOMMATE_NAME);
            getSupportActionBar().setTitle("💬 " + roommateName);
        }
    }

    private void setupRecyclerView() {
        adapter = new MessagesAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Start from bottom (latest messages)
        
        binding.recyclerViewMessages.setLayoutManager(layoutManager);
        binding.recyclerViewMessages.setAdapter(adapter);
        
        // Auto-scroll to bottom when new messages arrive
        adapter.registerAdapterDataObserver(new androidx.recyclerview.widget.RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                super.onItemRangeInserted(positionStart, itemCount);
                binding.recyclerViewMessages.scrollToPosition(adapter.getItemCount() - 1);
            }
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        
        Long roommateId = getIntent().getLongExtra(EXTRA_ROOMMATE_ID, -1L);
        Long roomId = getIntent().getLongExtra(EXTRA_ROOM_ID, -1L);
        
        if (roommateId != -1L && roomId != -1L) {
            viewModel.initialize(roommateId, roomId);
        } else {
            Toast.makeText(this, "Eroare la încărcarea chat-ului", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupClickListeners() {
        binding.buttonSend.setOnClickListener(v -> sendMessage());
        
        binding.editTextMessage.setOnEditorActionListener((textView, actionId, keyEvent) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
        
        // Hide keyboard when touching messages area
        binding.recyclerViewMessages.setOnTouchListener((v, event) -> {
            hideKeyboard();
            return false;
        });
    }

    private void observeViewModel() {
        viewModel.getMessages().observe(this, messages -> {
            if (messages != null) {
                adapter.submitList(messages);
                
                if (!messages.isEmpty()) {
                    binding.recyclerViewMessages.scrollToPosition(messages.size() - 1);
                }
            }
        });

        viewModel.getLoading().observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? android.view.View.VISIBLE : android.view.View.GONE);
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, "❌ " + error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getMessageSent().observe(this, sent -> {
            if (sent != null && sent) {
                binding.editTextMessage.setText("");
                hideKeyboard();
                
                // Reload messages to get the latest
                viewModel.loadMessages();
            }
        });
        
        // Auto-refresh messages periodically
        viewModel.getAutoRefresh().observe(this, shouldRefresh -> {
            if (shouldRefresh != null && shouldRefresh) {
                viewModel.loadMessages();
            }
        });
    }

    private void loadInitialData() {
        viewModel.loadMessages();
    }

    private void sendMessage() {
        String content = binding.editTextMessage.getText().toString().trim();
        if (content.isEmpty()) {
            binding.editTextMessage.setError("Scrie un mesaj");
            return;
        }

        if (content.length() > 1000) {
            binding.editTextMessage.setError("Mesajul este prea lung (max 1000 caractere)");
            return;
        }

        viewModel.sendMessage(content);
        binding.buttonSend.setEnabled(false); // Prevent double-sending
        
        // Re-enable send button after a short delay
        binding.buttonSend.postDelayed(() -> {
            if (binding != null) {
                binding.buttonSend.setEnabled(true);
            }
        }, 1000);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (getCurrentFocus() != null && imm != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Mark messages as read when leaving chat
        viewModel.markMessagesAsRead();
    }
}
