package com.souhaib.smartmail.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// تعريف الـ DataStore كـ Extension لـ Context خارج الكلاس لضمان وجود نسخة واحدة فقط Singleton
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_mail_prefs")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        // مفتاح حفظ الـ JWT الصادر من سيرفر Spring Boot الخاص بك
        private val JWT_TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    // 1. تدفق بيانات (Flow) لقراءة التوكن في أي وقت بشكل تزامني آمن
    val jwtToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[JWT_TOKEN_KEY]
    }

    // 2. دالة حفظ التوكن فور استلامه من السيرفر بنجاح
    suspend fun saveJwtToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[JWT_TOKEN_KEY] = token
        }
    }

    // 3. دالة مسح التوكن عند تسجيل الخروج
    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
