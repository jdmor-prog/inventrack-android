package com.inventrack.utils

object Constants {
    // Change this based on your environment:
    // - Emulator: "http://10.0.2.2:8000/"
    // - Physical device: "http://YOUR_PC_IP:8000/" (e.g., "http://192.168.1.100:8000/")
    // - Production: "https://your-backend.onrender.com/"
    const val BASE_URL = "https://inventrack-backend-5ue5.onrender.com"
    
    // SharedPreferences
    const val PREFS_NAME = "inventrack_prefs"
    const val KEY_TOKEN = "jwt_token"
    const val KEY_USER_ROLE = "user_role"
}
