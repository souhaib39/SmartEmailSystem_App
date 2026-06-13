package com.souhaib.smartmail.domain.auth

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.souhaib.smartmail.domain.repository.MailRepository
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope 
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class GoogleAuthClient(
    private val context: Context,
    private val webClientClientId: String,
    private val repository: MailRepository
) {
    private val auth = Firebase.auth
    
    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestServerAuthCode(webClientClientId, true) 
            .requestIdToken(webClientClientId)
            .requestEmail()
            // ✅ السحر هنا: نطلب من جوجل منحنا صلاحية قراءة رسائل الـ Gmail للمستخدم
            .requestScopes(Scope("https://www.googleapis.com/auth/gmail.readonly"))
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    // 1. تجهيز الـ IntentSender الخاص بشاشة اختيار حسابات جوجل
    fun signIn(): IntentSender? {
        val signInIntent: Intent = googleSignInClient.signInIntent
        return android.app.PendingIntent.getActivity(
            context, 
            0, 
            signInIntent, 
            android.app.PendingIntent.FLAG_MUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        ).intentSender
    }

    // 2. استقبال النتيجة، التوثيق مع Firebase، وتمرير الـ Code إلى الـ Backend
    suspend fun signInWithIntent(intent: Intent): String? {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(intent)
            val account = task.getResult(ApiException::class.java) 
            
            val googleIdToken = account?.idToken
            val serverAuthCode = account?.serverAuthCode 

            if (googleIdToken != null) {
                val googleCredentials = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = auth.signInWithCredential(googleCredentials).await()
                val user = authResult.user

                if (user != null && !serverAuthCode.isNullOrEmpty()) {
                    repository.sendCodeToBackend(serverAuthCode = serverAuthCode, uid = user.uid)
                }
                user?.uid
            } else {
                android.util.Log.e("GOOGLE_AUTH_CLIENT", "ID Token missing!")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("FATAL_AUTH_ERROR", "ERROR DETECTED: ${e.message}", e)
            e.printStackTrace()
            null
        }
    }

    fun getSignedInUser(): UserData? {
        val user = auth.currentUser
        return if (user != null) {
            UserData(
                userId = user.uid,
                username = user.displayName,
                profilePictureUrl = user.photoUrl?.toString()
            )
        } else null
    }
}

data class UserData(
    val userId: String,
    val username: String?,
    val profilePictureUrl: String?
)
