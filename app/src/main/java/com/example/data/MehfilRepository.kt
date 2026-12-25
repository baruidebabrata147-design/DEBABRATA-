package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Comment
import com.example.model.Follow
import com.example.model.LikedPost
import com.example.model.Post
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.io.File

class MehfilRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")
    }

    private fun handleStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    suspend fun ensureUserProfile(firebaseUser: FirebaseUser): Result<UserProfile> {
        val uid = firebaseUser.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) return Result.success(existing)
            }
            val rawName = firebaseUser.displayName?.trim().orEmpty()
                .ifBlank { "Kavi" }
                .take(60)
            val handleBase = rawName.lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "kavi" }
                .take(26)
            val handle = "${handleBase}_${uid.take(4).lowercase()}".take(36)
            val photoUrl = firebaseUser.photoUrl?.toString().orEmpty().take(500)

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "visibility" to "PUBLIC",
                "displayName" to rawName,
                "handle" to handle,
                "bio" to "हिंदी और बंगाली शायरी व সুরের সফর ✨",
                "postsCount" to 0L,
                "followersCount" to 0L,
                "followingCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (photoUrl.isNotBlank()) {
                payload["photoUrl"] = photoUrl
            }
            docRef.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    visibility = "PUBLIC",
                    displayName = rawName,
                    handle = handle,
                    bio = "हिंदी और बंगाली शायरी व সুরের সফর ✨",
                    photoUrl = photoUrl
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUsers(currentUserId: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.followersCount }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observePosts(currentUserId: String): Flow<List<Post>> = flow {
        val path = "posts"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Post::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeLikedPostIds(currentUserId: String): Flow<Set<String>> = flow {
        val path = "users/$currentUserId/likedPosts"
        emitAll(
            db.collection("users")
                .document(currentUserId)
                .collection("likedPosts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LikedPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).mapTo(mutableSetOf()) { it.postId.ifBlank { it.id } }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeFollowingIds(currentUserId: String): Flow<Set<String>> = flow {
        val path = "follows"
        emitAll(
            db.collection(path)
                .whereEqualTo("followerId", currentUserId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Follow::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).mapTo(mutableSetOf()) { it.targetUserId }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    fun observeComments(currentUserId: String, postId: String): Flow<List<Comment>> = flow {
        val path = "posts/$postId/comments"
        emitAll(
            db.collection("posts")
                .document(postId)
                .collection("comments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Comment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    suspend fun updateProfile(displayName: String, handle: String, bio: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            val cleanHandle = handle.trim().lowercase()
                .replace(Regex("[^a-z0-9_]+"), "")
                .take(36)
            val cleanBio = bio.trim().take(220)
            require(cleanName.isNotEmpty()) { "नाम खाली नहीं हो सकता" }
            require(cleanHandle.isNotEmpty()) { "हैंडल खाली नहीं हो सकता" }

            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "handle" to cleanHandle,
                    "bio" to cleanBio,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createPost(
        profile: UserProfile,
        mediaType: String,
        mediaDataBase64: String,
        localVideoPath: String,
        backdropId: String,
        videoDurationMs: Long,
        poemText: String,
        poemCredit: String,
        caption: String,
        language: String,
        contentKind: String,
        fontKey: String,
        animationKey: String,
        textColorKey: String,
        overlayStyleKey: String,
        textAlignKey: String,
        textPositionKey: String,
        moodTag: String
    ): Result<String> {
        var docPath = "posts"
        return try {
            val uid = requireUserId()
            val trimmedPoem = poemText.trim().take(600)
            require(trimmedPoem.isNotEmpty()) { "कृपया शायरी या गाने की लाइन लिखें" }

            val postRef = db.collection("posts").document()
            docPath = postRef.path
            val userRef = db.collection("users").document(uid)

            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "visibility" to "PUBLIC",
                "authorName" to profile.displayName.ifBlank { "Kavi" }.take(60),
                "authorHandle" to profile.handle.ifBlank { "kavi" }.take(36),
                "authorPhotoUrl" to profile.photoUrl.takeIf { it.isNotBlank() }?.take(500),
                "mediaType" to mediaType,
                "mediaDataBase64" to mediaDataBase64.takeIf { it.isNotBlank() }?.take(295_000),
                "localVideoPath" to localVideoPath.takeIf { it.isNotBlank() }?.take(300),
                "backdropId" to backdropId.takeIf { it.isNotBlank() }?.take(40),
                "videoDurationMs" to videoDurationMs.coerceIn(0L, 600_000L),
                "poemText" to trimmedPoem,
                "poemCredit" to poemCredit.trim().takeIf { it.isNotBlank() }?.take(100),
                "caption" to caption.trim().takeIf { it.isNotBlank() }?.take(300),
                "language" to language,
                "contentKind" to contentKind,
                "fontKey" to fontKey,
                "animationKey" to animationKey,
                "textColorKey" to textColorKey,
                "overlayStyleKey" to overlayStyleKey,
                "textAlignKey" to textAlignKey,
                "textPositionKey" to textPositionKey,
                "moodTag" to moodTag.takeIf { it.isNotBlank() }?.take(40),
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val batch = db.batch()
            batch.set(postRef, payload)
            batch.update(
                userRef,
                mapOf(
                    "postsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(postRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePost(post: Post): Result<Unit> {
        var docPath = "posts/${post.id}"
        return try {
            val uid = requireUserId()
            check(post.authorId == uid) { "You can only delete your own post." }
            require(post.id.isNotBlank()) { "Post ID is required." }

            val postRef = db.collection("posts").document(post.id)
            docPath = postRef.path
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val currentPostsCount = userSnap.getLong("postsCount") ?: 0L

            val batch = db.batch()
            batch.delete(postRef)
            if (currentPostsCount > 0L) {
                batch.update(
                    userRef,
                    mapOf(
                        "postsCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            if (post.localVideoPath.isNotBlank()) {
                try {
                    val file = File(post.localVideoPath)
                    if (file.exists()) file.delete()
                } catch (_: Exception) {
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String, currentlyLiked: Boolean): Result<Unit> {
        var docPath = "posts/$postId"
        return try {
            val uid = requireUserId()
            require(postId.isNotBlank()) { "Post ID cannot be blank." }
            val postRef = db.collection("posts").document(postId)
            val likeRef = db.collection("users").document(uid).collection("likedPosts").document(postId)
            docPath = postRef.path

            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likeRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "postId" to postId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(targetUserId: String, currentlyFollowing: Boolean): Result<Unit> {
        var docPath = "follows"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank() && targetUserId != uid) {
                "Invalid follow target."
            }
            val followId = "${uid}_${targetUserId}"
            val followRef = db.collection("follows").document(followId)
            val targetUserRef = db.collection("users").document(targetUserId)
            val selfUserRef = db.collection("users").document(uid)
            docPath = followRef.path

            val batch = db.batch()
            if (currentlyFollowing) {
                batch.delete(followRef)
                batch.update(
                    targetUserRef,
                    mapOf(
                        "followersCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    selfUserRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    followRef,
                    mapOf(
                        "followerId" to uid,
                        "targetUserId" to targetUserId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    targetUserRef,
                    mapOf(
                        "followersCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    selfUserRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addComment(postId: String, profile: UserProfile, text: String): Result<Unit> {
        var docPath = "posts/$postId/comments"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(400)
            require(postId.isNotBlank()) { "Post ID cannot be blank." }
            require(cleanText.isNotEmpty()) { "कमेंट लिखें" }

            val postRef = db.collection("posts").document(postId)
            val commentRef = postRef.collection("comments").document()
            docPath = commentRef.path

            val payload = mutableMapOf<String, Any?>(
                "postId" to postId,
                "visibility" to "PUBLIC",
                "authorId" to uid,
                "authorName" to profile.displayName.ifBlank { "Kavi" }.take(60),
                "authorHandle" to profile.handle.ifBlank { "kavi" }.take(36),
                "authorPhotoUrl" to profile.photoUrl.takeIf { it.isNotBlank() }?.take(500),
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val batch = db.batch()
            batch.set(commentRef, payload)
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(postId: String, comment: Comment): Result<Unit> {
        var docPath = "posts/$postId/comments/${comment.id}"
        return try {
            val uid = requireUserId()
            check(comment.authorId == uid) { "You can only delete your own comment." }
            require(postId.isNotBlank() && comment.id.isNotBlank())

            val postRef = db.collection("posts").document(postId)
            val commentRef = postRef.collection("comments").document(comment.id)
            docPath = commentRef.path

            val batch = db.batch()
            batch.delete(commentRef)
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
