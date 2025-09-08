package com.proiect.camin;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.proiect.camin.BuildConfig;
import com.google.gson.Gson;

import com.proiect.camin.services.ApiService;
import com.proiect.camin.services.RetrofitClient;
import com.proiect.camin.services.ConnectivityService;
import com.proiect.camin.utils.Constants;
import com.proiect.camin.utils.NetworkUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import okhttp3.ResponseBody;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private TextView tvStatus;
    private TextView tvRoomsList;
    private ApiService apiService;
    private ConnectivityService connectivityService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            // Initialize views
            tvStatus = findViewById(R.id.tvStatus);
            tvRoomsList = findViewById(R.id.tvRoomsList);

            if (tvStatus == null || tvRoomsList == null) {
                Log.e(TAG, "Views not found!");
                return;
            }

            // Initialize ConnectivityService
            connectivityService = new ConnectivityService(this);

            // Add test authentication button
            findViewById(R.id.btnTestAuth).setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(this, com.proiect.camin.ui.login.LoginActivity.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error starting LoginActivity", e);
                    Toast.makeText(this, "Eroare la deschiderea ecranului de login: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

            // Display initial debugging information
            tvStatus.setText(getString(R.string.app_starting));
            String debugInfo = getString(R.string.debug_info) + "\n\n" +
                getString(R.string.debug_android_version, android.os.Build.VERSION.RELEASE) + "\n" +
                getString(R.string.debug_sdk_level, android.os.Build.VERSION.SDK_INT) + "\n" +
                getString(R.string.debug_backend_url, Constants.getBaseUrl()) + "\n" +
                getString(R.string.debug_package, getPackageName()) + "\n" +
                getString(R.string.debug_build_type, BuildConfig.DEBUG ? "DEBUG" : "RELEASE") + "\n" +
                getString(R.string.debug_device, android.os.Build.MANUFACTURER, android.os.Build.MODEL) + "\n" +
                getString(R.string.debug_hardware, android.os.Build.HARDWARE) + "\n" +
                getString(R.string.debug_product, android.os.Build.PRODUCT) + "\n\n" +
                getString(R.string.initializing_retrofit);
            tvRoomsList.setText(debugInfo);

            // Initialize Retrofit safely
            initializeRetrofit();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            if (tvStatus != null) {
                tvStatus.setText("Eroare la inițializarea aplicației: " + e.getMessage());
            }
            if (tvRoomsList != null) {
                tvRoomsList.setText("Stack trace: " + Log.getStackTraceString(e));
            }
        }
    }

    private void initializeRetrofit() {
        try {
            // Initialize Retrofit
            apiService = RetrofitClient.getInstance().getApiService();
            tvRoomsList.setText(tvRoomsList.getText() + "\n" + getString(R.string.retrofit_success));

            // Afișează informații despre Retrofit
            tvRoomsList.setText(tvRoomsList.getText() + "\n🔍 Retrofit Info:\n" +
                "• Base URL: " + RetrofitClient.getInstance().getRetrofit().baseUrl() + "\n" +
                "• API Service: " + (apiService != null ? "OK" : "NULL") + "\n" +
                "• Gson Converter: Activ\n" +
                "• Logging Interceptor: Activ\n" +
                "• Timeout: 30 secunde\n" +
                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL);

            // Test network connectivity using ConnectivityService
            checkNetworkConnectivity();
        } catch (Exception e) {
            String errorMsg = getString(R.string.error_retrofit_init) + "\n\n" +
                "Error: " + e.getMessage() + "\n" +
                "Type: " + e.getClass().getSimpleName() + "\n\n" +
                "Check:\n" +
                "• Dependencies in build.gradle\n" +
                "• Internet permissions in AndroidManifest.xml\n" +
                "• Backend URL\n\n" +
                "Stack Trace:\n" + Log.getStackTraceString(e) + "\n\n" +
                getString(R.string.debug_device, android.os.Build.MANUFACTURER, android.os.Build.MODEL);
            tvRoomsList.setText(errorMsg);

            Log.e(TAG, "Failed to initialize Retrofit", e);
        }
    }

    /**
     * Check internet connection using ConnectivityService
     */
    private void checkNetworkConnectivity() {
        try {
            if (connectivityService.isConnected()) {
                String connectionType = NetworkUtils.getConnectionType(this);
                tvStatus.setText(getString(R.string.connection_internet, connectionType));

                // Display debugging information
                String debugMsg = getString(R.string.debug_info) + "\n\n" +
                    "Connection: " + connectionType + "\n" +
                    getString(R.string.debug_backend_url, Constants.getBaseUrl()) + "\n" +
                    "Test endpoint: " + Constants.getBaseUrl() + "api/test\n" +
                    "Rooms endpoint: " + Constants.getBaseUrl() + "api/v1/rooms\n" +
                    "Auth endpoint: " + Constants.getBaseUrl() + "api/v1/auth/login\n" +
                    "Network Info:\n" +
                    "  - WiFi: " + (NetworkUtils.isWifiConnected(this) ? "YES" : "NO") + "\n" +
                    "  - Mobile: " + (NetworkUtils.isMobileConnected(this) ? "YES" : "NO") + "\n" +
                    "  - Available: " + (connectivityService.isConnected() ? "YES" : "NO") + "\n" +
                    "  - Backend Available: " + (connectivityService.isBackendAvailable() ? "YES" : "NO") + "\n" +
                    "Device Info:\n" +
                    "  - Model: " + android.os.Build.MODEL + "\n" +
                    "  - Manufacturer: " + android.os.Build.MANUFACTURER + "\n" +
                    "  - Android: " + android.os.Build.VERSION.RELEASE + "\n" +
                    "  - Hardware: " + android.os.Build.HARDWARE + "\n" +
                    "  - Product: " + android.os.Build.PRODUCT + "\n\n" +
                    getString(R.string.testing_backend);
                tvRoomsList.setText(debugMsg);

                // If we have connection, test the backend
                testBackendConnection();
            } else {
                tvStatus.setText(getString(R.string.error_no_internet));
                tvRoomsList.setText("🔴 EROARE: Nu ai conexiune la internet!\n\n" +
                    "Pentru a testa aplicația:\n" +
                    "• Verifică că ai WiFi sau date mobile\n" +
                    "• Asigură-te că backend-ul rulează\n" +
                    "• Reîncearcă după ce ai conexiune\n\n" +
                    "🔍 DEBUG:\n" +
                    "• ConnectivityService.isConnected(): " + connectivityService.isConnected() + "\n" +
                    "• ConnectivityService.isBackendAvailable(): " + connectivityService.isBackendAvailable() + "\n" +
                    "• NetworkUtils.isWifiConnected(): " + NetworkUtils.isWifiConnected(this) + "\n" +
                    "• NetworkUtils.isMobileConnected(): " + NetworkUtils.isMobileConnected(this) + "\n" +
                    "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                    "• Hardware: " + android.os.Build.HARDWARE + "\n" +
                    "• Product: " + android.os.Build.PRODUCT);

                Toast.makeText(this, getString(R.string.error_no_internet), Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking network connectivity", e);
            tvStatus.setText("Eroare la verificarea conexiunii");
            tvRoomsList.setText("Eroare: " + e.getMessage() + "\n\nStack trace: " + Log.getStackTraceString(e));
        }
    }

    /**
     * Test backend connection
     */
    private void testBackendConnection() {
        tvStatus.setText(getString(R.string.testing_backend));

        tvRoomsList.setText("🔄 Se testează conexiunea la backend...\n\n" +
            "Endpoint testat: " + Constants.getBaseUrl() + "api/test\n" +
            "Status: Se verifică...\n\n" +
            "🔍 DEBUG INFO:\n" +
            "• URL complet: " + Constants.getBaseUrl() + "api/test\n" +
            "• Metoda: GET\n" +
            "• Headers: Accept: application/json\n" +
            "• Timeout: 30 secunde\n" +
            "• API Service: " + (apiService != null ? "OK" : "NULL") + "\n" +
            "• Call object: Se creează...\n" +
            "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
            "• Hardware: " + android.os.Build.HARDWARE + "\n" +
            "• Product: " + android.os.Build.PRODUCT);

        try {
            // Test real la backend
            Call<ResponseBody> call = apiService.testBackend();
            tvRoomsList.setText(tvRoomsList.getText() + "\n✅ Call object creat cu succes!");

            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        if (response.body() != null) {
                            try {
                                String responseText = response.body().string();
                                tvStatus.setText("✅ Backend: " + responseText);
                                Log.d(TAG, "Backend test successful: " + responseText);

                                // Afișează detalii despre răspuns
                                tvRoomsList.setText("✅ BACKEND FUNCȚIONEAZĂ!\n\n" +
                                    "Răspuns: " + responseText + "\n" +
                                    "Cod: " + response.code() + "\n" +
                                    "Headers: " + response.headers() + "\n" +
                                    "URL: " + call.request().url() + "\n\n" +
                                    "🔍 DEBUG:\n" +
                                    "• Content-Type: " + response.headers().get("Content-Type") + "\n" +
                                    "• Content-Length: " + response.headers().get("Content-Length") + "\n" +
                                    "• Server: " + response.headers().get("Server") + "\n" +
                                    "• Date: " + response.headers().get("Date") + "\n" +
                                    "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                                    "• Hardware: " + android.os.Build.HARDWARE + "\n\n" +
                                    "🔄 Se încarcă camerele...");

                                // Dacă backend-ul funcționează, să încărcăm camerele
                                loadRooms();
                            } catch (Exception e) {
                                tvStatus.setText("❌ Backend: Eroare la citirea răspunsului");
                                tvRoomsList.setText("🔴 EROARE la citirea răspunsului backend!\n\n" +
                                    "Eroare: " + e.getMessage() + "\n" +
                                    "Tip: " + e.getClass().getSimpleName() + "\n\n" +
                                    "🔍 DEBUG:\n" +
                                    "• Stack trace: " + Log.getStackTraceString(e) + "\n" +
                                    "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL);
                                Log.e(TAG, "Error reading response body", e);
                            }
                        } else {
                            tvStatus.setText("❌ Backend: Răspuns gol");
                            tvRoomsList.setText("🔴 EROARE: Backend-ul răspunde dar nu returnează date!\n\n" +
                                "Cod răspuns: " + response.code() + "\n" +
                                "Headers: " + response.headers() + "\n" +
                                "URL: " + call.request().url() + "\n\n" +
                                "💡 Verifică:\n" +
                                "• Endpoint-ul returnează conținut?\n" +
                                "• Problema cu serializarea?\n\n" +
                                "🔍 DEBUG:\n" +
                                "• Content-Type: " + response.headers().get("Content-Type") + "\n" +
                                "• Content-Length: " + response.headers().get("Content-Length") + "\n" +
                                "• Server: " + response.headers().get("Server") + "\n" +
                                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                                "• Hardware: " + android.os.Build.HARDWARE + "\n" +
                                "• Product: " + android.os.Build.PRODUCT);

                            Log.e(TAG, "Backend test: response body is null, code: " + response.code());
                        }
                    } else {
                        // Încercăm să citim răspunsul de eroare
                        try {
                            String errorBody = response.errorBody() != null ?
                                response.errorBody().string() : "Nu s-a putut citi body-ul";

                            tvStatus.setText("❌ Backend: Eroare " + response.code());
                            tvRoomsList.setText("🔴 EROARE la testarea backend-ului!\n\n" +
                                "Cod răspuns: " + response.code() + "\n" +
                                "Endpoint: " + Constants.getBaseUrl() + "api/test\n" +
                                "URL complet: " + call.request().url() + "\n" +
                                "Răspuns primit:\n" + errorBody + "\n\n" +
                                "💡 Verifică:\n" +
                                "• Backend-ul rulează pe PC?\n" +
                                "• Portul 8080 este deschis?\n" +
                                "• Firewall-ul permite conexiuni?\n" +
                                "• Endpoint-ul /api/test există?\n\n" +
                                "🔍 DEBUG:\n" +
                                "• Headers primite: " + response.headers() + "\n" +
                                "• Content-Type: " + response.headers().get("Content-Type") + "\n" +
                                "• Content-Length: " + response.headers().get("Content-Length") + "\n" +
                                "• Server: " + response.headers().get("Server") + "\n" +
                                "• Date: " + response.headers().get("Date") + "\n" +
                                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                                "• Hardware: " + android.os.Build.HARDWARE);

                            Log.e(TAG, "Backend test failed: " + response.code() + ", body: " + errorBody);
                        } catch (Exception e) {
                            tvStatus.setText("❌ Backend: Eroare " + response.code());
                            tvRoomsList.setText("🔴 EROARE la testarea backend-ului!\n\n" +
                                "Cod răspuns: " + response.code() + "\n" +
                                "Endpoint: " + Constants.getBaseUrl() + "api/test\n\n" +
                                "Nu s-a putut citi răspunsul: " + e.getMessage() + "\n\n" +
                                "🔍 DEBUG:\n" +
                                "• Tip eroare: " + e.getClass().getSimpleName() + "\n" +
                                "• Stack trace: " + Log.getStackTraceString(e) + "\n" +
                                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                                "• Hardware: " + android.os.Build.HARDWARE);

                            Log.e(TAG, "Backend test failed: " + response.code() + ", couldn't read error body", e);
                        }
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    String errorMessage = t.getMessage();
                    if (errorMessage == null) {
                        errorMessage = "Eroare necunoscută";
                    }

                    tvStatus.setText("❌ Backend: Eroare de conexiune");
                    tvRoomsList.setText("🔴 EROARE de conexiune la backend!\n\n" +
                        "Endpoint: " + Constants.getBaseUrl() + "api/test\n" +
                        "Eroare: " + errorMessage + "\n" +
                        "URL: " + call.request().url() + "\n\n" +
                        "💡 Verifică:\n" +
                        "• PC-ul și telefonul sunt în aceeași rețea WiFi?\n" +
                        "• IP-ul PC-ului este corect?\n" +
                        "• Backend-ul rulează pe PC?\n\n" +
                        "🔍 Detalii tehnice:\n" +
                        "• Tip eroare: " + t.getClass().getSimpleName() + "\n" +
                        "• Mesaj complet: " + errorMessage + "\n" +
                        "• Stack trace: " + Log.getStackTraceString(t) + "\n" +
                        "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                        "• Hardware: " + android.os.Build.HARDWARE + "\n\n" +
                        "🎯 Să verificăm IP-ul PC-ului!");

                    Log.e(TAG, "Backend test failed", t);
                    Toast.makeText(MainActivity.this,
                        "Eroare la conectarea la backend: " + errorMessage,
                        Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            tvRoomsList.setText("❌ EROARE la crearea call-ului!\n\n" +
                "Eroare: " + e.getMessage() + "\n" +
                "Tip: " + e.getClass().getSimpleName() + "\n\n" +
                "🔍 Stack Trace:\n" + Log.getStackTraceString(e) + "\n\n" +
                "Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                "Hardware: " + android.os.Build.HARDWARE);

            Log.e(TAG, "Failed to create call", e);
        }
    }

    /**
     * Load rooms list from backend
     */
    private void loadRooms() {
        tvRoomsList.setText("🔄 Se încarcă camerele din backend...\n\n" +
            "Endpoint: " + Constants.getBaseUrl() + "api/v1/rooms\n" +
            "Metoda: GET\n" +
            "Tip răspuns așteptat: List<Room>\n\n" +
            "🔍 DEBUG:\n" +
            "• Se folosește GsonConverterFactory\n" +
            "• Timeout: 30 secunde\n" +
            "• Logging interceptor activat\n" +
            "• API Service: " + (apiService != null ? "OK" : "NULL") + "\n" +
            "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
            "• Hardware: " + android.os.Build.HARDWARE + "\n" +
            "• Product: " + android.os.Build.PRODUCT);

        try {
            Call<java.util.List<com.proiect.camin.model.Room>> call = apiService.getAllRooms();
            tvRoomsList.setText(tvRoomsList.getText() + "\n✅ Call object creat cu succes!");

            call.enqueue(new Callback<java.util.List<com.proiect.camin.model.Room>>() {
                @Override
                public void onResponse(Call<java.util.List<com.proiect.camin.model.Room>> call,
                                     Response<java.util.List<com.proiect.camin.model.Room>> response) {
                    if (response.isSuccessful()) {
                        if (response.body() != null) {
                            java.util.List<com.proiect.camin.model.Room> rooms = response.body();
                            displayRooms(rooms);
                            Log.d(TAG, "Loaded " + rooms.size() + " rooms successfully");
                        } else {
                            tvRoomsList.setText("❌ Răspunsul este gol (null)\n\n" +
                                "Cod răspuns: " + response.code() + "\n" +
                                "Headers: " + response.headers() + "\n" +
                                "URL: " + call.request().url() + "\n\n" +
                                "💡 Posibile cauze:\n" +
                                "• Backend-ul nu returnează date\n" +
                                "• Problema cu serializarea JSON\n" +
                                "• Endpoint-ul nu returnează lista corectă\n\n" +
                                "🔍 DEBUG:\n" +
                                "• Content-Type: " + response.headers().get("Content-Type") + "\n" +
                                "• Content-Length: " + response.headers().get("Content-Length") + "\n" +
                                "• Server: " + response.headers().get("Server") + "\n" +
                                "• Date: " + response.headers().get("Date") + "\n" +
                                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                                "• Hardware: " + android.os.Build.HARDWARE + "\n" +
                                "• Product: " + android.os.Build.PRODUCT);
                            Log.e(TAG, "Response body is null, code: " + response.code());
                        }
                    } else {
                        // Încercăm să citim răspunsul ca string pentru a vedea ce primește
                        try {
                            String errorBody = response.errorBody() != null ?
                                response.errorBody().string() : "Nu s-a putut citi body-ul";

                            // Încearcă să parsezi răspunsul ca JSON pentru debugging
                            String jsonDebug = "Nu este JSON valid";
                            try {
                                // Verifică dacă răspunsul poate fi parsat ca JSON
                                new Gson().fromJson(errorBody, Object.class);
                                jsonDebug = "JSON valid ✓";
                            } catch (Exception jsonEx) {
                                jsonDebug = "❌ Răspunsul nu este JSON valid - " + jsonEx.getMessage();
                                Log.e(TAG, "JSON parsing error", jsonEx);
                            }

                            tvRoomsList.setText("❌ Eroare la încărcarea camerelor!\n\n" +
                                "Cod răspuns: " + response.code() + "\n" +
                                "Endpoint: " + Constants.getBaseUrl() + "api/v1/rooms\n" +
                                "URL complet: " + call.request().url() + "\n" +
                                "Răspuns primit:\n" + errorBody + "\n\n" +
                                "💡 Verifică:\n" +
                                "• Backend-ul rulează?\n" +
                                "• Endpoint-ul /api/v1/rooms există?\n" +
                                "• Returnează JSON valid?\n\n" +
                                "🔍 DEBUG:\n" +
                                "• JSON Status: " + jsonDebug + "\n" +
                                "• Headers primite: " + response.headers() + "\n" +
                                "• Content-Type: " + response.headers().get("Content-Type") + "\n" +
                                "• Content-Length: " + response.headers().get("Content-Length") + "\n" +
                                "• Server: " + response.headers().get("Server") + "\n" +
                                "• Date: " + response.headers().get("Date") + "\n" +
                                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                                "• Hardware: " + android.os.Build.HARDWARE + "\n" +
                                "• Product: " + android.os.Build.PRODUCT);

                            Log.e(TAG, "Failed to load rooms: " + response.code() + ", body: " + errorBody);
                        } catch (Exception e) {
                            tvRoomsList.setText("❌ Eroare la încărcarea camerelor: " + response.code() + "\n\n" +
                                "Nu s-a putut citi răspunsul de eroare: " + e.getMessage() + "\n\n" +
                                "🔍 DEBUG:\n" +
                                "• URL: " + call.request().url() + "\n" +
                                "• Headers: " + response.headers() + "\n" +
                                "• Tip eroare: " + e.getClass().getSimpleName() + "\n" +
                                "• Stack trace: " + Log.getStackTraceString(e) + "\n" +
                                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                                "• Hardware: " + android.os.Build.HARDWARE + "\n" +
                                "• Product: " + android.os.Build.PRODUCT);
                            Log.e(TAG, "Failed to read error body", e);
                        }
                    }
                }

                @Override
                public void onFailure(Call<java.util.List<com.proiect.camin.model.Room>> call, Throwable t) {
                    String errorMessage = t.getMessage();
                    if (errorMessage == null) {
                        errorMessage = "Eroare necunoscută";
                    }

                    // Verifică dacă este o eroare de parsare JSON
                    boolean isJsonError = t.getMessage() != null &&
                        (t.getMessage().contains("JsonReader") ||
                         t.getMessage().contains("JsonSyntax") ||
                         t.getMessage().contains("Malformed") ||
                         t.getMessage().contains("JSON"));

                    String errorType = isJsonError ? "EROARE DE PARSARE JSON" : "Eroare de conexiune";
                    String solutionText = isJsonError ?
                        "• Verifică dacă backend-ul returnează JSON valid\n" +
                        "• Verifică dacă modelele din Android corespund cu cele din backend\n" +
                        "• Verifică dacă toate tipurile de date sunt compatibile (BigDecimal, LocalDateTime, etc.)" :
                        "• Conexiunea la internet\n" +
                        "• IP-ul backend-ului\n" +
                        "• Backend-ul rulează";

                    tvRoomsList.setText("❌ " + errorType + " la încărcarea camerelor\n\n" +
                        "Eroare: " + errorMessage + "\n" +
                        "URL: " + call.request().url() + "\n\n" +
                        "💡 Verifică:\n" +
                        solutionText + "\n\n" +
                        "🔍 Detalii tehnice:\n" +
                        "• Endpoint: " + Constants.getBaseUrl() + "api/v1/rooms\n" +
                        "• Tip eroare: " + t.getClass().getSimpleName() + "\n" +
                        "• Mesaj complet: " + errorMessage + "\n" +
                        "• Stack trace: " + Log.getStackTraceString(t) + "\n" +
                        "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                        "• Hardware: " + android.os.Build.HARDWARE + "\n" +
                        "• Product: " + android.os.Build.PRODUCT);

                    Log.e(TAG, "Failed to load rooms", t);
                    Toast.makeText(MainActivity.this,
                        "Eroare la încărcarea camerelor: " + errorMessage,
                        Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            tvRoomsList.setText("❌ EROARE la crearea call-ului pentru camere!\n\n" +
                "Eroare: " + e.getMessage() + "\n" +
                "Tip: " + e.getClass().getSimpleName() + "\n\n" +
                "🔍 Stack Trace:\n" + Log.getStackTraceString(e) + "\n\n" +
                "Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                "Hardware: " + android.os.Build.HARDWARE + "\n" +
                "Product: " + android.os.Build.PRODUCT);

            Log.e(TAG, "Failed to create call for rooms", e);
        }
    }

    /**
     * Display rooms list
     */
    private void displayRooms(java.util.List<com.proiect.camin.model.Room> rooms) {
        if (rooms == null) {
            tvRoomsList.setText("❌ EROARE: Lista de camere este null!\n\n" +
                "💡 Posibile cauze:\n" +
                "• Backend-ul nu returnează date\n" +
                "• Problema cu deserializarea JSON\n" +
                "• Endpoint-ul returnează format greșit\n\n" +
                "🔍 DEBUG:\n" +
                "• Tip obiect primit: null\n" +
                "• Verifică logcat pentru erori Gson\n" +
                "• Verifică dacă backend-ul returnează JSON valid\n" +
                "• Device: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\n" +
                "• Hardware: " + android.os.Build.HARDWARE + "\n" +
                "• Product: " + android.os.Build.PRODUCT);
            return;
        }

        if (rooms.isEmpty()) {
            tvRoomsList.setText("📋 NU EXISTĂ CAMERE ÎN BAZA DE DATE\n\n" +
                "💡 Pentru a adăuga camere:\n" +
                "• Folosește Postman\n" +
                "• POST " + Constants.getBaseUrl() + "api/v1/rooms\n" +
                "• Sau adaugă direct din backend\n\n" +
                "🎯 URMĂTORUL PAS:\n" +
                "Să implementăm ecranul de adăugare camere!");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("📋 CAMERE DISPONIBILE (").append(rooms.size()).append("):\n\n");

        for (int i = 0; i < rooms.size(); i++) {
            com.proiect.camin.model.Room room = rooms.get(i);
            sb.append("🏠 Camera ").append(i + 1).append(":\n");

            if (room.getRoomNumber() != null) {
                sb.append("   • Număr: ").append(room.getRoomNumber()).append("\n");
            } else {
                sb.append("   • Număr: NULL\n");
            }

            if (room.getBuilding() != null) {
                sb.append("   • Clădirea: ").append(room.getBuilding()).append("\n");
            } else {
                sb.append("   • Clădirea: NULL\n");
            }

            if (room.getFloor() != null) {
                sb.append("   • Etajul: ").append(room.getFloor()).append("\n");
            } else {
                sb.append("   • Etajul: NULL\n");
            }

            if (room.getCapacity() != null) {
                sb.append("   • Capacitate: ").append(room.getFormattedCapacity()).append("\n");
            } else {
                sb.append("   • Capacitate: NULL\n");
            }

            if (room.getRoomType() != null) {
                sb.append("   • Tip: ").append(room.getRoomType()).append("\n");
            } else {
                sb.append("   • Tip: NULL\n");
            }

            if (room.getIsAvailable() != null) {
                sb.append("   • Disponibilă: ").append(room.getIsAvailable() ? "✅" : "❌").append("\n");
            } else {
                sb.append("   • Disponibilă: NULL\n");
            }

            if (room.getMonthlyRent() != null) {
                sb.append("   • Preț: ").append(room.getFormattedRent()).append("\n");
            } else {
                sb.append("   • Preț: NULL\n");
            }

            if (room.getDescription() != null && !room.getDescription().isEmpty()) {
                sb.append("   • Descriere: ").append(room.getDescription()).append("\n");
            } else {
                sb.append("   • Descriere: NULL sau gol\n");
            }

            sb.append("\n");
        }

        sb.append("🎉 SUCCES: S-au încărcat ").append(rooms.size()).append(" camere din backend!\n\n");
        sb.append("🔍 DEBUG INFO:\n");
        sb.append("• Tip obiect primit: ").append(rooms.getClass().getSimpleName()).append("\n");
        sb.append("• Primul obiect: ").append(rooms.get(0).getClass().getSimpleName()).append("\n");
        sb.append("• Toate câmpurile au fost verificate pentru null\n");
        sb.append("• JSON deserializat cu succes de Gson\n");
        sb.append("• Device: ").append(android.os.Build.MANUFACTURER).append(" ").append(android.os.Build.MODEL).append("\n");
        sb.append("• Hardware: ").append(android.os.Build.HARDWARE).append("\n");
        sb.append("• Product: ").append(android.os.Build.PRODUCT);

        tvRoomsList.setText(sb.toString());
    }
}