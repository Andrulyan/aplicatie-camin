package com.proiect.camin.utils;

public class Constants {
    
    // API Configuration - IMPORTANT: Verifică IP-ul PC-ului!
    // Pentru a găsi IP-ul PC-ului:
    // Windows: ipconfig în Command Prompt
    // Mac/Linux: ifconfig în Terminal
    // Asigură-te că PC-ul și telefonul sunt în aceeași rețea WiFi
    
    // Folosește 10.0.2.2 pentru emulator sau IP-ul real al PC-ului pentru dispozitiv fizic
    public static final String BASE_URL = "http://192.168.205.211:8080/";  // Pentru dispozitiv fizic
    // public static final String BASE_URL = "http://10.0.2.2:8080/";  // Pentru emulator
    
    public static final String API_VERSION = "api/v1/";
    
    // Debug: Afișează URL-ul complet pentru debugging
    public static final String DEBUG_FULL_URL = BASE_URL + API_VERSION;
    
    // Shared Preferences
    public static final String PREF_NAME = "CaminAppPrefs";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String PREF_USER_TOKEN = "user_token";
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";
    
    // Room Types
    public static final String ROOM_TYPE_SINGLE = "SINGLE";
    public static final String ROOM_TYPE_DOUBLE = "DOUBLE";
    public static final String ROOM_TYPE_TRIPLE = "TRIPLE";
    public static final String ROOM_TYPE_QUAD = "QUAD";
    
    // User Roles
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STAFF = "STAFF";
    
    // Request Codes
    public static final int REQUEST_CODE_LOGIN = 1001;
    public static final int REQUEST_CODE_REGISTER = 1002;
    public static final int REQUEST_CODE_ROOM_DETAILS = 1003;
    
    // Bundle Keys
    public static final String BUNDLE_ROOM_ID = "room_id";
    public static final String BUNDLE_ROOM_DATA = "room_data";
    public static final String BUNDLE_USER_DATA = "user_data";
    
    // Error Messages
    public static final String ERROR_NETWORK = "Eroare de conexiune. Verifică internetul.";
    public static final String ERROR_SERVER = "Eroare de server. Încearcă din nou.";
    public static final String ERROR_UNKNOWN = "Eroare necunoscută. Încearcă din nou.";
    
    // Success Messages
    public static final String SUCCESS_LOGIN = "Autentificare reușită!";
    public static final String SUCCESS_REGISTER = "Înregistrare reușită!";
    public static final String SUCCESS_ROOM_CREATED = "Cameră creată cu succes!";
}
