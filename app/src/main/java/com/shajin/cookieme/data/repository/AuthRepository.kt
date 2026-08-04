package com.shajin.cookieme.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.shajin.cookieme.core.utils.Resource
import com.shajin.cookieme.core.utils.Nodes
import com.shajin.cookieme.data.model.GiftHistoryModel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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
        suspendCancellableCoroutine<Resource<FirebaseUser>> { continuation ->
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        val errorMessage = task.exception?.localizedMessage ?: "Registration failed"
                        continuation.resume(Resource.Error<FirebaseUser>(errorMessage))
                        return@addOnCompleteListener
                    }

                    val user = task.result?.user
                    if (user == null) {
                        continuation.resume(Resource.Error<FirebaseUser>("User is null"))
                        return@addOnCompleteListener
                    }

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
                        .addOnSuccessListener { 
                            continuation.resume(Resource.Success<FirebaseUser>(user)) 
                        }
                        .addOnFailureListener { e -> 
                            continuation.resume(Resource.Error<FirebaseUser>("Firestore Error: ${e.localizedMessage}")) 
                        }
                }
        }

    // 2. Google Sign In with Check for New User
    suspend fun signInWithGoogle(idToken: String): Resource<FirebaseUser> = 
        suspendCancellableCoroutine<Resource<FirebaseUser>> { continuation ->
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user == null) {
                        continuation.resume(Resource.Error<FirebaseUser>("User is null"))
                        return@addOnCompleteListener
                    }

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
                            continuation.resume(Resource.Success<FirebaseUser>(user))
                        }
                        .addOnFailureListener { e ->
                            continuation.resume(Resource.Error<FirebaseUser>("Firestore Error: ${e.localizedMessage}"))
                        }
                } else {
                    val errorMessage = task.exception?.localizedMessage ?: "Google Auth Failed"
                    continuation.resume(Resource.Error<FirebaseUser>(errorMessage))
                }
            }
        }

    // 3. Guest Login
    suspend fun loginAsGuest(): Resource<FirebaseUser> = 
        suspendCancellableCoroutine<Resource<FirebaseUser>> { continuation ->
            auth.signInAnonymously().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user == null) {
                        continuation.resume(Resource.Error<FirebaseUser>("Guest User is null"))
                        return@addOnCompleteListener
                    }

                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "email" to "Guest",
                        "coins" to 50,
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection(Nodes.USER).document(user.uid).set(userData)

                    continuation.resume(Resource.Success<FirebaseUser>(user))
                } else {
                    val errorMessage = task.exception?.localizedMessage ?: "Guest Login Failed"
                    continuation.resume(Resource.Error<FirebaseUser>(errorMessage))
                }
            }
        }

    // 4. Login User
    suspend fun loginUser(email: String, password: String): Resource<FirebaseUser> =
        suspendCancellableCoroutine<Resource<FirebaseUser>> { continuation ->
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = task.result?.user
                        if (user != null) {
                            continuation.resume(Resource.Success<FirebaseUser>(user))
                        } else {
                            continuation.resume(Resource.Error<FirebaseUser>("User not found"))
                        }
                    } else {
                        val errorMessage = task.exception?.localizedMessage ?: "Login failed"
                        continuation.resume(Resource.Error<FirebaseUser>(errorMessage))
                    }
                }
        }

    // 5. Fetch User Data (For Coins)
    fun getUserData(uid: String) = firestore.collection(Nodes.USER).document(uid)

    fun getGiftHistory(userId: String): Flow<Resource<List<GiftHistoryModel>>> = callbackFlow {
        val listener = firestore.collection(Nodes.GIFT_HISTORY)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.localizedMessage ?: "Error fetching history"))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toObject(GiftHistoryModel::class.java) }
                    ?.filter { it.senderUid == userId || it.recipientUid == userId } ?: emptyList()
                trySend(Resource.Success(list))
            }
        awaitClose { listener.remove() }
    }

    suspend fun giftCoins(recipientEmail: String, amount: Int): Resource<Unit> = suspendCancellableCoroutine { continuation ->
        val senderUid = auth.currentUser?.uid
        if (senderUid == null) {
            continuation.resume(Resource.Error("User not logged in"))
            return@suspendCancellableCoroutine
        }

        // 1. Find Recipient by Email
        firestore.collection(Nodes.USER)
            .whereEqualTo("email", recipientEmail)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    continuation.resume(Resource.Error("Recipient user not found"))
                    return@addOnSuccessListener
                }

                val recipientDoc = querySnapshot.documents[0]
                val recipientUid = recipientDoc.id

                if (recipientUid == senderUid) {
                    continuation.resume(Resource.Error("You cannot gift coins to yourself"))
                    return@addOnSuccessListener
                }

                // 2. Perform Transaction
                val senderRef = firestore.collection(Nodes.USER).document(senderUid)
                val recipientRef = firestore.collection(Nodes.USER).document(recipientUid)

                firestore.runTransaction { transaction ->
                    val senderDoc = transaction.get(senderRef)
                    val recipientDocTrans = transaction.get(recipientRef)

                    val senderCoins = senderDoc.getLong("coins") ?: 0
                    val recipientCoins = recipientDocTrans.getLong("coins") ?: 0

                    if (senderCoins < amount) {
                        throw Exception("Insufficient coins")
                    }

                    transaction.update(senderRef, "coins", senderCoins - amount)
                    transaction.update(recipientRef, "coins", recipientCoins + amount)

                    // LOG GIFT HISTORY
                    val giftHistoryRef = firestore.collection(Nodes.GIFT_HISTORY).document()
                    val giftLog = hashMapOf(
                        "id" to giftHistoryRef.id,
                        "senderUid" to senderUid,
                        "senderEmail" to (senderDoc.getString("email") ?: "Unknown"),
                        "recipientUid" to recipientUid,
                        "recipientEmail" to recipientEmail,
                        "amount" to amount,
                        "timestamp" to System.currentTimeMillis()
                    )
                    transaction.set(giftHistoryRef, giftLog)

                    null
                }.addOnSuccessListener {
                    continuation.resume(Resource.Success(Unit))
                }.addOnFailureListener { e ->
                    continuation.resume(Resource.Error(e.localizedMessage ?: "Transaction failed"))
                }
            }
            .addOnFailureListener { e ->
                continuation.resume(Resource.Error(e.localizedMessage ?: "Search failed"))
            }
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser
}