package com.proiect.camin.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.proiect.camin.R;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.ui.dashboard.DashboardActivity;
import com.proiect.camin.ui.login.LoginActivity;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "MyFirebaseMsgService";
    private static final String CHANNEL_ID = "camin_notifications";

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        
        Log.d(TAG, "From: " + remoteMessage.getFrom());
        
        // Check if message contains data payload
        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
        }
        
        // Check if message contains notification payload
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
            
            String title = remoteMessage.getNotification().getTitle();
            String body = remoteMessage.getNotification().getBody();
            String deepLink = remoteMessage.getData().get("deepLink");
            
            sendNotification(title, body, deepLink);
        }
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "Refreshed token: " + token);
        
        // Send token to server
        sendTokenToServer(token);
    }

    private void sendTokenToServer(String token) {
        // Save token locally first
        TokenStore tokenStore = TokenStore.getInstance(this);
        tokenStore.saveFcmToken(token);
        
        // TODO: Send token to backend when user is logged in
        // This should be handled when user logs in or when token changes
        Log.d(TAG, "Token saved locally: " + token);
    }

    private void sendNotification(String title, String body, String deepLink) {
        createNotificationChannel();
        
        Intent intent;
        
        // Check if user is logged in
        TokenStore tokenStore = TokenStore.getInstance(this);
        if (tokenStore.getAccessToken() != null) {
            // User is logged in, handle deep link or go to dashboard
            if (deepLink != null && !deepLink.isEmpty()) {
                intent = createDeepLinkIntent(deepLink);
            } else {
                intent = new Intent(this, DashboardActivity.class);
            }
        } else {
            // User is not logged in, go to login
            intent = new Intent(this, LoginActivity.class);
        }
        
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, 
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification) // You'll need to add this icon
                        .setContentTitle(title != null ? title : getString(R.string.app_name))
                        .setContentText(body)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        notificationManager.notify(0, notificationBuilder.build());
    }

    private Intent createDeepLinkIntent(String deepLink) {
        try {
            Uri uri = Uri.parse(deepLink);
            String scheme = uri.getScheme();
            String path = uri.getPath();
            
            if (!"camin".equals(scheme)) {
                // Invalid scheme, fallback to dashboard
                return new Intent(this, DashboardActivity.class);
            }
            
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setData(uri);
            
            // Add specific handling for different deep link paths
            if (path != null) {
                if (path.startsWith("/tickets/")) {
                    // Handle ticket deep link
                    String ticketId = path.substring("/tickets/".length());
                    intent.putExtra("deeplink_type", "ticket");
                    intent.putExtra("ticket_id", ticketId);
                } else if (path.startsWith("/events/")) {
                    // Handle event deep link
                    String eventId = path.substring("/events/".length());
                    intent.putExtra("deeplink_type", "event");
                    intent.putExtra("event_id", eventId);
                } else if (path.startsWith("/announcements/")) {
                    // Handle announcement deep link
                    String announcementId = path.substring("/announcements/".length());
                    intent.putExtra("deeplink_type", "announcement");
                    intent.putExtra("announcement_id", announcementId);
                } else if (path.startsWith("/forum/threads/")) {
                    // Handle forum thread deep link
                    String threadId = path.substring("/forum/threads/".length());
                    intent.putExtra("deeplink_type", "forum_thread");
                    intent.putExtra("thread_id", threadId);
                }
            }
            
            return intent;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing deep link: " + deepLink, e);
            return new Intent(this, DashboardActivity.class);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.notification_channel_name);
            String description = getString(R.string.notification_channel_description);
            int importance = NotificationManager.IMPORTANCE_HIGH;
            
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
