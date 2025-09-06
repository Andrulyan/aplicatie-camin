package com.proiect.camin.utils;

import android.content.Context;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.proiect.camin.services.ConnectivityService;

public class MessageSendingHelper {
    
    public interface RetryCallback {
        void onRetry();
    }
    
    public static void showSendingError(Context context, String error, RetryCallback retryCallback) {
        ConnectivityService connectivity = new ConnectivityService(context);
        
        String title;
        String message;
        boolean showRetry = true;
        
        if (!connectivity.isConnected()) {
            title = "Fără conexiune la internet";
            message = "Verifică conexiunea la internet și încearcă din nou.";
        } else if (!connectivity.isBackendAvailable()) {
            title = "Server indisponibil";
            message = "Serverul nu răspunde momentan. Te rugăm să încerci din nou în câteva minute.";
        } else if (error != null && error.contains("timeout")) {
            title = "Conexiune lentă";
            message = "Conexiunea este lentă. Vrei să încerci din nou?";
        } else if (error != null && error.contains("500")) {
            title = "Eroare de server";
            message = "A apărut o problemă pe server. Echipa tehnică a fost notificată.";
            showRetry = false;
        } else {
            title = "Nu s-a putut trimite mesajul";
            message = "A apărut o problemă neașteptată. Te rugăm să încerci din nou.\n\nDetalii: " + 
                     (error != null ? error : "Eroare necunoscută");
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null);
            
        if (showRetry && retryCallback != null) {
            builder.setNegativeButton("Încearcă din nou", (dialog, which) -> retryCallback.onRetry());
        }
        
        builder.show();
    }
    
    public static void showQuickToast(Context context, String error) {
        ConnectivityService connectivity = new ConnectivityService(context);
        
        String message;
        if (!connectivity.isConnected()) {
            message = "❌ Fără internet - verifică conexiunea";
        } else if (!connectivity.isBackendAvailable()) {
            message = "❌ Server indisponibil - încearcă mai târziu";
        } else {
            message = "❌ Nu s-a putut trimite - încearcă din nou";
        }
        
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
}
