package com.example.localbusinesspromotionapp.data

import android.util.Log
import com.example.localbusinesspromotionapp.BuildConfig
import com.example.localbusinesspromotionapp.data.models.ChangePasswordRequest
import com.example.localbusinesspromotionapp.data.models.LoginRequest
import com.example.localbusinesspromotionapp.data.models.RegisterRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.Date
import java.util.Properties
import java.util.Random
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeMultipart

data class UserProfileData(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "customer",
    val emailVerified: Boolean = false,
    val hasSeenWelcome: Boolean = false
)

fun maskEmail(email: String): String {
    if (email.isBlank() || !email.contains("@")) return email
    val parts = email.split("@")
    val name = parts[0]
    val domain = parts[1]
    if (name.length <= 2) return "${name.first()}***@${domain}"
    return "${name.take(2)}***${name.last()}@${domain}"
}

class FirebaseAuthRepository {
    private val auth: FirebaseAuth = Firebase.auth
    private val db: FirebaseFirestore = Firebase.firestore
    private val TAG = "FirebaseAuthRepo"

    // Gmail SMTP credentials loaded securely via BuildConfig (local.properties / CI env)
    private val GMAIL_USER = "vangasamniranjanreddy@gmail.com"
    private val GMAIL_APP_PASSWORD = BuildConfig.GMAIL_APP_PASSWORD

    private fun hashOtp(code: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(code.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sendGmailSmtp(toEmail: String, otpCode: String) {
        val props = Properties().apply {
            put("mail.smtp.host", "smtp.gmail.com")
            put("mail.smtp.port", "587")
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true")
            put("mail.smtp.starttls.required", "true")
            put("mail.smtp.ssl.trust", "smtp.gmail.com")
            put("mail.smtp.connectiontimeout", "15000")
            put("mail.smtp.timeout", "15000")
        }

        val session = Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication {
                return PasswordAuthentication(GMAIL_USER, GMAIL_APP_PASSWORD)
            }
        })

        val htmlBody = """
            <div style="font-family: Arial, sans-serif; max-width: 520px; margin: 0 auto; padding: 24px; background: #f4f6f8;">
              <div style="background: #ffffff; padding: 36px; border-radius: 16px; border: 1px solid #e2e8f0;">
                <h2 style="color: #F0632E; margin: 0 0 8px 0; font-size: 22px;">⚡ LocalBoost</h2>
                <p style="color: #4a5568; font-size: 15px; margin-bottom: 24px;">Enter this code to verify your email address:</p>
                <div style="background: #12122B; color: #ffffff; font-size: 38px; font-weight: bold;
                            letter-spacing: 14px; text-align: center; padding: 22px 16px;
                            border-radius: 12px; margin-bottom: 24px;">$otpCode</div>
                <p style="color: #718096; font-size: 13px;">⏰ This code expires in <strong>10 minutes</strong>.</p>
                <p style="color: #a0aec0; font-size: 12px;">If you didn't request this code, please ignore this email — your account is safe.</p>
                <hr style="border: none; border-top: 1px solid #e2e8f0; margin: 24px 0 12px;" />
                <p style="color: #cbd5e0; font-size: 11px; text-align: center; margin: 0;">LocalBoost — Discover local deals near you</p>
              </div>
            </div>
        """.trimIndent()

        val message = MimeMessage(session).apply {
            setFrom(InternetAddress(GMAIL_USER, "LocalBoost"))
            setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail))
            subject = "Your LocalBoost verification code: $otpCode"

            val htmlPart = MimeBodyPart().apply { setContent(htmlBody, "text/html; charset=utf-8") }
            val textPart = MimeBodyPart().apply { setText("Your LocalBoost verification code is: $otpCode\n\nThis code expires in 10 minutes.") }
            val multipart = MimeMultipart("alternative").apply {
                addBodyPart(textPart)
                addBodyPart(htmlPart)
            }
            setContent(multipart)
        }

        Transport.send(message)
        Log.d(TAG, "Gmail SMTP: OTP email sent successfully to $toEmail")
    }

    private fun normalizeEmail(email: String): String {
        var e = email.trim()
        try {
            e = java.net.URLDecoder.decode(e, "UTF-8")
        } catch (_: Exception) {}
        return e.lowercase().trim()
    }

    suspend fun generateAndSendEmailOtp(email: String, uid: String = ""): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val normalizedEmail = normalizeEmail(email)
                val code = String.format("%06d", Random().nextInt(1000000))
                val hashed = hashOtp(code)
                val expiresAt = Date(System.currentTimeMillis() + 10 * 60 * 1000)

                val otpData = hashMapOf(
                    "email" to normalizedEmail,
                    "hashedOtp" to hashed,
                    "createdAt" to com.google.firebase.Timestamp.now(),
                    "expiresAt" to com.google.firebase.Timestamp(expiresAt),
                    "attempts" to 0,
                    "uid" to uid
                )

                db.collection("emailOtps").document(normalizedEmail).set(otpData).await()
                Log.d(TAG, "OTP generated and stored in Firestore for $normalizedEmail")

                // Send real email via Gmail SMTP
                sendGmailSmtp(normalizedEmail, code)

                Result.success(code)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate/send OTP: ${e.message}", e)
                Result.failure(e)
            }
        }

    suspend fun verifyEmailOtp(email: String, enteredCode: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                val normalizedEmail = normalizeEmail(email)
                val docRef = db.collection("emailOtps").document(normalizedEmail)
                val snapshot = docRef.get().await()

                if (!snapshot.exists()) {
                    return@withContext Result.failure(
                        Exception("No OTP requested for this email. Please request a new code.")
                    )
                }

                val attempts = snapshot.getLong("attempts") ?: 0L
                if (attempts >= 5L) {
                    return@withContext Result.failure(Exception("TOO_MANY_ATTEMPTS"))
                }

                val expiresAtTs = snapshot.getTimestamp("expiresAt")
                if (expiresAtTs != null && expiresAtTs.toDate().before(Date())) {
                    return@withContext Result.failure(Exception("EXPIRED"))
                }

                val cleanCode = enteredCode.trim()
                val storedHashed = snapshot.getString("hashedOtp") ?: ""
                val enteredHashed = hashOtp(cleanCode)

                Log.d(TAG, "OTP check for $normalizedEmail: storedHash=$storedHashed, enteredHash=$enteredHashed (code=$cleanCode)")

                if (storedHashed.equals(enteredHashed, ignoreCase = true)) {
                    val currentUid = auth.currentUser?.uid ?: snapshot.getString("uid") ?: ""
                    Log.d(TAG, "OTP verified for $normalizedEmail. Marking uid=$currentUid as verified.")

                    if (currentUid.isNotBlank()) {
                        val updateMap = hashMapOf<String, Any>("emailVerified" to true)
                        db.collection("users").document(currentUid)
                            .set(updateMap, SetOptions.merge()).await()
                        db.collection("businesses").document(currentUid)
                            .set(updateMap, SetOptions.merge()).await()
                    }

                    docRef.delete().await()
                    Result.success(true)
                } else {
                    docRef.update("attempts", FieldValue.increment(1)).await()
                    Log.w(TAG, "Incorrect OTP for $normalizedEmail. Attempts: ${attempts + 1}")
                    Result.failure(Exception("INCORRECT_CODE"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error verifying OTP: ${e.message}", e)
                Result.failure(e)
            }
        }

    suspend fun signIn(request: LoginRequest): Result<UserProfileData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Attempting sign-in for email: ${request.email}")
            val result = auth.signInWithEmailAndPassword(request.email, request.password).await()
            val user = result.user ?: throw Exception("Login failed: No UID returned")
            val uid = user.uid

            val businessDoc = db.collection("businesses").document(uid).get().await()
            val userDoc = db.collection("users").document(uid).get().await()

            val isVerified = userDoc.getBoolean("emailVerified") == true ||
                businessDoc.getBoolean("emailVerified") == true ||
                user.isEmailVerified

            val hasSeenWelcome = userDoc.getBoolean("hasSeenWelcome") == true ||
                businessDoc.getBoolean("hasSeenWelcome") == true

            val lastLoginData = hashMapOf(
                "email" to request.email,
                "emailVerified" to isVerified,
                "lastLoginAt" to com.google.firebase.Timestamp.now()
            )

            if (businessDoc.exists()) {
                db.collection("businesses").document(uid).set(lastLoginData, SetOptions.merge()).await()
                val name = businessDoc.getString("name") ?: "Business Owner"
                val phone = businessDoc.getString("phone") ?: ""
                Result.success(
                    UserProfileData(
                        uid = uid, name = name, email = request.email,
                        phone = phone, role = "business", emailVerified = isVerified,
                        hasSeenWelcome = hasSeenWelcome
                    )
                )
            } else if (userDoc.exists()) {
                db.collection("users").document(uid).set(lastLoginData, SetOptions.merge()).await()
                val name = userDoc.getString("name") ?: "Customer"
                val phone = userDoc.getString("phone") ?: ""
                val role = userDoc.getString("role") ?: "customer"
                Result.success(
                    UserProfileData(
                        uid = uid, name = name, email = request.email,
                        phone = phone, role = role, emailVerified = isVerified,
                        hasSeenWelcome = hasSeenWelcome
                    )
                )
            } else {
                val fallbackProfile = hashMapOf(
                    "uid" to uid,
                    "name" to request.email.substringBefore("@").replace(".", " "),
                    "email" to request.email,
                    "role" to "customer",
                    "emailVerified" to isVerified,
                    "hasSeenWelcome" to false,
                    "createdAt" to com.google.firebase.Timestamp.now(),
                    "lastLoginAt" to com.google.firebase.Timestamp.now()
                )
                db.collection("users").document(uid).set(fallbackProfile, SetOptions.merge()).await()
                Result.success(
                    UserProfileData(
                        uid = uid, name = request.email.substringBefore("@"),
                        email = request.email, phone = "", role = "customer", emailVerified = isVerified,
                        hasSeenWelcome = false
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sign-in failed for ${request.email}: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(
        idToken: String? = null,
        googleEmail: String,
        googleName: String = "",
        photoUrl: String = "",
        requestedRole: String = "customer"
    ): Result<UserProfileData> = withContext(Dispatchers.IO) {
        try {
            val normalizedEmail = normalizeEmail(googleEmail)
            val displayName = if (googleName.isNotBlank()) googleName else normalizedEmail.substringBefore("@")
            val isBusiness = requestedRole.contains("business", ignoreCase = true)
            val collection = if (isBusiness) "businesses" else "users"
            val role = if (isBusiness) "business_owner" else "customer"

            Log.d(TAG, "Attempting Google Auth for email: $normalizedEmail (role=$role)")

            var uid = ""
            if (!idToken.isNullOrBlank()) {
                try {
                    val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
                    val authResult = auth.signInWithCredential(credential).await()
                    uid = authResult.user?.uid ?: ""
                } catch (authErr: Exception) {
                    Log.w(TAG, "GoogleAuthProvider sign-in fallback: ${authErr.message}")
                }
            }

            if (uid.isBlank()) {
                uid = auth.currentUser?.uid ?: "google_${Math.abs(normalizedEmail.hashCode())}"
            }

            val userDoc = db.collection("users").document(uid).get().await()
            val bizDoc = db.collection("businesses").document(uid).get().await()

            val existingDoc = if (bizDoc.exists()) bizDoc else userDoc
            val finalRole = if (bizDoc.exists()) "business_owner" else if (userDoc.exists()) userDoc.getString("role") ?: role else role

            val profileData = hashMapOf<String, Any>(
                "uid" to uid,
                "name" to displayName,
                "firstName" to displayName.substringBefore(" "),
                "email" to normalizedEmail,
                "role" to finalRole,
                "emailVerified" to true,
                "lastLoginAt" to com.google.firebase.Timestamp.now(),
                "authProvider" to "google"
            )
            if (photoUrl.isNotBlank()) {
                profileData["photoUrl"] = photoUrl
            }

            val targetDocRef = if (bizDoc.exists()) db.collection("businesses").document(uid)
                               else if (userDoc.exists()) db.collection("users").document(uid)
                               else db.collection(collection).document(uid)

            targetDocRef.set(profileData, SetOptions.merge()).await()

            Log.d(TAG, "Google Auth successful for $normalizedEmail (uid=$uid)")

            Result.success(
                UserProfileData(
                    uid = uid,
                    name = displayName,
                    email = normalizedEmail,
                    phone = "",
                    role = finalRole,
                    emailVerified = true,
                    hasSeenWelcome = existingDoc.getBoolean("hasSeenWelcome") == true
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Google Auth error: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<UserProfileData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Attempting registration for email: ${request.email}")
            val result = auth.createUserWithEmailAndPassword(request.email, request.password).await()
            val user = result.user ?: throw Exception("Registration failed: No UID returned")
            val uid = user.uid

            val collection = if (request.isCustomer) "users" else "businesses"
            val role = if (request.isCustomer) "customer" else "business"

            val profileData = hashMapOf(
                "uid" to uid,
                "name" to request.fullName,
                "email" to request.email,
                "phone" to "",
                "role" to role,
                "emailVerified" to false,
                "hasSeenWelcome" to false,
                "createdAt" to com.google.firebase.Timestamp.now(),
                "lastLoginAt" to com.google.firebase.Timestamp.now()
            )

            db.collection(collection).document(uid).set(profileData, SetOptions.merge()).await()
            generateAndSendEmailOtp(request.email, uid)

            Result.success(
                UserProfileData(
                    uid = uid, name = request.fullName, email = request.email,
                    phone = "", role = role, emailVerified = false, hasSeenWelcome = false
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Registration failed for ${request.email}: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun markWelcomeSeen(uid: String, role: String = "customer"): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val collection = if (role == "business") "businesses" else "users"
            db.collection(collection).document(uid)
                .set(mapOf("hasSeenWelcome" to true), SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to mark welcome seen: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun changePassword(request: ChangePasswordRequest): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val user = auth.currentUser
            if (user != null) {
                user.updatePassword(request.newPassword).await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("No authenticated user found"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Change password failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()
            if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                return@withContext Result.failure(Exception("Please enter a valid email address."))
            }
            auth.sendPasswordResetEmail(cleanEmail).await()
            Log.d(TAG, "Password reset email sent to: $cleanEmail")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send password reset email to $email: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Performs a full backend account deletion:
     * 1. Re-authenticates user if password is provided
     * 2. Audit log entry in audit_logs
     * 3. Cleanup user saved items & redemptions
     * 4. Anonymizes written reviews (authorName -> Former User)
     * 5. If merchant: marks business status=inactive, claimed=false, ends campaigns
     * 6. Deletes Firestore profile doc & Auth user account
     */
    suspend fun deleteAccount(password: String = ""): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val user = auth.currentUser
                ?: return@withContext Result.failure(Exception("No user is currently signed in"))
            val uid = user.uid
            val userEmail = user.email ?: ""

            // Re-authenticate if password provided
            if (password.isNotBlank() && userEmail.isNotBlank()) {
                try {
                    val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(userEmail, password)
                    user.reauthenticate(credential).await()
                    Log.d(TAG, "Re-authenticated successfully for account deletion")
                } catch (reAuthErr: Exception) {
                    Log.w(TAG, "Re-authentication failed: ${reAuthErr.message}")
                    return@withContext Result.failure(Exception("Incorrect password. Re-authentication failed."))
                }
            }

            // 1. Audit Log Entry
            try {
                val auditEntry = hashMapOf(
                    "action" to "ACCOUNT_DELETED",
                    "uid" to uid,
                    "email" to userEmail,
                    "timestamp" to com.google.firebase.Timestamp.now()
                )
                db.collection("audit_logs").add(auditEntry).await()
            } catch (e: Exception) {
                Log.w(TAG, "Audit log write exception: ${e.message}")
            }

            // 2. Clean up redemptions tied to user
            try {
                val redemptions = db.collection("redemptions").whereEqualTo("userId", uid).get().await()
                for (doc in redemptions.documents) {
                    doc.reference.delete().await()
                }
            } catch (e: Exception) { Log.w(TAG, "Cleanup redemptions: ${e.message}") }

            // 3. Clean up saved items
            try {
                val saved = db.collection("saved_items").whereEqualTo("userId", uid).get().await()
                for (doc in saved.documents) {
                    doc.reference.delete().await()
                }
            } catch (e: Exception) { Log.w(TAG, "Cleanup saved items: ${e.message}") }

            // 4. Anonymize user reviews
            try {
                val reviews = db.collection("reviews").whereEqualTo("authorUid", uid).get().await()
                for (doc in reviews.documents) {
                    doc.reference.update(mapOf("authorName" to "Former User", "authorUid" to "")).await()
                }
            } catch (e: Exception) { Log.w(TAG, "Anonymize reviews: ${e.message}") }

            // 5. If merchant: mark business inactive & end active campaigns
            try {
                val bizDoc = db.collection("businesses").document(uid).get().await()
                if (bizDoc.exists()) {
                    bizDoc.reference.update(mapOf("status" to "inactive", "claimed" to false)).await()
                    val campaigns = db.collection("campaigns").whereEqualTo("businessId", uid).get().await()
                    for (cDoc in campaigns.documents) {
                        cDoc.reference.update("status", "ended").await()
                    }
                }
            } catch (e: Exception) { Log.w(TAG, "Update business status: ${e.message}") }

            // 6. Delete Firestore profile documents
            try { db.collection("users").document(uid).delete().await() } catch (_: Exception) {}
            try { db.collection("businesses").document(uid).delete().await() } catch (_: Exception) {}

            // 7. Delete Firebase Auth user account
            try {
                user.delete().await()
            } catch (authDeleteErr: Exception) {
                if (authDeleteErr is com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException ||
                    authDeleteErr.message?.contains("requires recent authentication", ignoreCase = true) == true) {
                    return@withContext Result.failure(Exception("REQUIRES_RECENT_LOGIN"))
                } else {
                    Log.w(TAG, "Auth user delete exception: ${authDeleteErr.message}")
                }
            }
            auth.signOut()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Delete account failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun logout() {
        auth.signOut()
    }
}
