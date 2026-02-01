package com.shajin.cookieme.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.core.utils.Nodes
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun registerUser(
        email: String,
        password: String,
    ): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        continuation.resume(Resource.Error(task.exception?.localizedMessage ?: "Registration failed"))
                        return@addOnCompleteListener
                    }

                    val user = task.result?.user ?: return@addOnCompleteListener continuation.resume(Resource.Error("User is null"))

                    // NEW USER DATA WITH 50 COINS
                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "email" to email,
                        "coins" to 50, // Initial Bonus
                        "createdAt" to System.currentTimeMillis()
                    )

                    firestore.collection(Nodes.USER)
                        .document(user.uid)
                        .set(userData)
                        .addOnSuccessListener { continuation.resume(Resource.Success(user)) }
                        .addOnFailureListener { e -> continuation.resume(Resource.Error("Firestore Error: ${e.localizedMessage}")) }
                }
        }

    // 2. Google Sign In with Check for New User
    suspend fun signInWithGoogle(idToken: String): Resource<FirebaseUser> = suspendCancellableCoroutine { continuation ->
        val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = task.result?.user!!

                // Check if user already exists in Firestore to avoid overwriting coins
                firestore.collection(Nodes.USER).document(user.uid).get()
                    .addOnSuccessListener { document ->
                        if (!document.exists()) {
                            // New Google User -> Give 50 Coins
                            val userData = hashMapOf(
                                "uid" to user.uid,
                                "email" to user.email,
                                "coins" to 50,
                                "createdAt" to System.currentTimeMillis()
                            )
                            firestore.collection(Nodes.USER).document(user.uid).set(userData)
                        }
                        continuation.resume(Resource.Success(user))
                    }
            } else {
                continuation.resume(Resource.Error(task.exception?.localizedMessage ?: "Google Auth Failed"))
            }
        }
    }

    // 3. Guest Login (Usually No Coins saved to DB, but we can set up a local value)
    // AuthRepository.kt er loginAsGuest update korun
    suspend fun loginAsGuest(): Resource<FirebaseUser> = suspendCancellableCoroutine { continuation ->
        auth.signInAnonymously().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = task.result?.user!!

                // Guest er jonno Firestore-e data save kora jate 50 coin pay
                val userData = hashMapOf(
                    "uid" to user.uid,
                    "email" to "Guest",
                    "coins" to 50,
                    "createdAt" to System.currentTimeMillis()
                )
                firestore.collection(Nodes.USER).document(user.uid).set(userData)

                continuation.resume(Resource.Success(user))
            } else {
                continuation.resume(Resource.Error(task.exception?.localizedMessage ?: "Guest Login Failed"))
            }
        }
    }

    // 4. Login User
    suspend fun loginUser(email: String, password: String): Resource<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        continuation.resume(Resource.Success(task.result?.user!!))
                    } else {
                        continuation.resume(Resource.Error(task.exception?.localizedMessage ?: "Login failed"))
                    }
                }
        }

    // 5. Fetch User Data (For Coins)
    fun getUserData(uid: String) = firestore.collection(Nodes.USER).document(uid)

    fun getCurrentUser(): FirebaseUser? = auth.currentUser
}