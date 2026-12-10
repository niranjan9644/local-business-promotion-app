package com.example.localbusinesspromotionapp.data

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task

/**
 * Official Google Play Services Native Sign-In Manager
 */
object GoogleAuthManager {
    private const val TAG = "GoogleAuthManager"

    fun getGoogleSignInIntent(context: Context): Intent {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()

        val client = GoogleSignIn.getClient(context, gso)
        // Sign out previous session so Google account picker always pops up cleanly
        client.signOut()
        return client.signInIntent
    }

    fun parseSignInResult(data: Intent?): Result<GoogleSignInResult> {
        return try {
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            val email = account.email ?: throw Exception("No email associated with Google Account")
            val displayName = account.displayName ?: email.substringBefore("@")
            val photoUrl = account.photoUrl?.toString() ?: ""
            val idToken = account.idToken

            Log.d(TAG, "Google Native Sign-In success: email=$email, name=$displayName")

            Result.success(
                GoogleSignInResult(
                    idToken = idToken,
                    email = email,
                    displayName = displayName,
                    photoUrl = photoUrl
                )
            )
        } catch (e: ApiException) {
            Log.e(TAG, "Google Sign-In failed code ${e.statusCode}: ${e.message}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In exception: ${e.message}", e)
            Result.failure(e)
        }
    }
}

data class GoogleSignInResult(
    val idToken: String?,
    val email: String,
    val displayName: String,
    val photoUrl: String
)
