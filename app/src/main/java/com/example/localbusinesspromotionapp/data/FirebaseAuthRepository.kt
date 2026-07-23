package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.ChangePasswordRequest
import com.example.localbusinesspromotionapp.data.models.LoginRequest
import com.example.localbusinesspromotionapp.data.models.RegisterRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirebaseAuthRepository {
    private val auth: FirebaseAuth = Firebase.auth
    private val db: FirebaseFirestore = Firebase.firestore

    suspend fun signIn(request: LoginRequest): Result<String> = withContext(Dispatchers.IO) {
        try {
            val result = auth.signInWithEmailAndPassword(request.email, request.password).await()
            val uid = result.user?.uid ?: throw Exception("Login failed: No UID")
            
            // Check if user is a business owner or customer
            val businessDoc = db.collection("businesses").document(uid).get().await()
            if (businessDoc.exists()) {
                Result.success("business")
            } else {
                val userDoc = db.collection("users").document(uid).get().await()
                if (userDoc.exists()) {
                    Result.success("customer")
                } else {
                    Result.success("customer") // Fallback
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val result = auth.createUserWithEmailAndPassword(request.email, request.password).await()
            val uid = result.user?.uid ?: throw Exception("Registration failed: No UID")
            
            val collection = if (request.isCustomer) "users" else "businesses"
            val profileData = hashMapOf(
                "name" to request.fullName,
                "email" to request.email,
                "role" to if (request.isCustomer) "consumer" else "business_owner"
            )
            
            db.collection(collection).document(uid).set(profileData).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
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
            Result.failure(e)
        }
    }
    
    fun logout() {
        auth.signOut()
    }
}
