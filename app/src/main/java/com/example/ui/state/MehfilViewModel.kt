package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MehfilRepository
import com.example.model.Comment
import com.example.model.Post
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class FeedFilter(val label: String) {
    ALL("सब / সব"),
    FOLLOWING("फ़ॉलोइंग"),
    HI("हिंदी"),
    BN("বাংলা"),
    VIDEO("वीडियो")
}

enum class AppTab(val label: String) {
    FEED("महफ़िल"),
    EXPLORE("खोजें"),
    CREATE("रचें"),
    PROFILE("प्रोफ़ाइल")
}

@OptIn(ExperimentalCoroutinesApi::class)
class MehfilViewModel(
    private val repository: MehfilRepository,
    val currentUserId: String,
    private val firebaseUser: FirebaseUser
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.FEED)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _feedFilter = MutableStateFlow(FeedFilter.ALL)
    val feedFilter: StateFlow<FeedFilter> = _feedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMood = MutableStateFlow<String?>(null)
    val selectedMood: StateFlow<String?> = _selectedMood.asStateFlow()

    private val _activeCommentPost = MutableStateFlow<Post?>(null)
    val activeCommentPost: StateFlow<Post?> = _activeCommentPost.asStateFlow()

    private val _viewingUserId = MutableStateFlow<String?>(null)
    val viewingUserId: StateFlow<String?> = _viewingUserId.asStateFlow()

    private val _detailPost = MutableStateFlow<Post?>(null)
    val detailPost: StateFlow<Post?> = _detailPost.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    val postsState: StateFlow<UiState<List<Post>>> = repository.observePosts(currentUserId)
        .map<List<Post>, UiState<List<Post>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing posts", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load posts"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val usersState: StateFlow<UiState<List<UserProfile>>> = repository.observeUsers(currentUserId)
        .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing users", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load creators"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val likedPostIds: StateFlow<Set<String>> = repository.observeLikedPostIds(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing liked posts", firestoreError ?: error)
            emit(emptySet())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val followingIds: StateFlow<Set<String>> = repository.observeFollowingIds(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing following", firestoreError ?: error)
            emit(emptySet())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val currentUserProfile: StateFlow<UserProfile?> = usersState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.firstOrNull { it.userId == currentUserId || it.id == currentUserId }
                else -> null
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val filteredFeedPosts: StateFlow<List<Post>> = combine(
        postsState,
        feedFilter,
        followingIds
    ) { state, filter, following ->
        val posts = (state as? UiState.Success)?.data ?: return@combine emptyList()
        when (filter) {
            FeedFilter.ALL -> posts
            FeedFilter.FOLLOWING -> posts.filter { it.authorId in following || it.authorId == currentUserId }
            FeedFilter.HI -> posts.filter { it.language == "HI" || it.language == "BOTH" }
            FeedFilter.BN -> posts.filter { it.language == "BN" || it.language == "BOTH" }
            FeedFilter.VIDEO -> posts.filter { it.mediaType == "VIDEO" }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val commentsState: StateFlow<UiState<List<Comment>>> = activeCommentPost
        .flatMapLatest { post ->
            if (post == null) {
                flowOf<UiState<List<Comment>>>(UiState.Success(emptyList()))
            } else {
                repository.observeComments(currentUserId, post.id)
                    .map<List<Comment>, UiState<List<Comment>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing comments", rootError)
                        emit(UiState.Error(rootError.message ?: "Unable to load comments"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(emptyList())
        )

    init {
        viewModelScope.launch {
            val res = repository.ensureUserProfile(firebaseUser)
            res.onFailure {
                _messages.tryEmit("प्रोफ़ाइल सिंक नहीं हो सकी: ${it.localizedMessage ?: ""}")
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _viewingUserId.value = null
        _detailPost.value = null
        _selectedTab.value = tab
    }

    fun setFeedFilter(filter: FeedFilter) {
        _feedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleMoodFilter(mood: String) {
        _selectedMood.value = if (_selectedMood.value == mood) null else mood
    }

    fun openComments(post: Post) {
        _activeCommentPost.value = post
    }

    fun closeComments() {
        _activeCommentPost.value = null
    }

    fun openUserProfile(userId: String) {
        _detailPost.value = null
        _viewingUserId.value = userId
    }

    fun closeUserProfile() {
        _viewingUserId.value = null
    }

    fun openPostDetail(post: Post) {
        _detailPost.value = post
    }

    fun closePostDetail() {
        _detailPost.value = null
    }

    fun toggleLike(post: Post) {
        val currentlyLiked = post.id in likedPostIds.value
        viewModelScope.launch {
            repository.toggleLike(post.id, currentlyLiked)
                .onFailure {
                    _messages.tryEmit("लाइक अपडेट नहीं हो सका")
                }
        }
    }

    fun toggleFollow(targetUserId: String) {
        if (targetUserId == currentUserId) return
        val currentlyFollowing = targetUserId in followingIds.value
        viewModelScope.launch {
            repository.toggleFollow(targetUserId, currentlyFollowing)
                .onFailure {
                    _messages.tryEmit("फ़ॉलो अपडेट नहीं हो सका")
                }
        }
    }

    fun addComment(post: Post, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val profile = currentUserProfile.value ?: repository.ensureUserProfile(firebaseUser).getOrNull()
            if (profile == null) {
                _messages.tryEmit("कमेंट जोड़ने में समस्या आई")
                return@launch
            }
            repository.addComment(post.id, profile, clean)
                .onFailure {
                    _messages.tryEmit("कमेंट पोस्ट नहीं हो सका")
                }
        }
    }

    fun deleteComment(postId: String, comment: Comment) {
        viewModelScope.launch {
            repository.deleteComment(postId, comment)
                .onFailure {
                    _messages.tryEmit("कमेंट हटाया नहीं जा सका")
                }
        }
    }

    fun updateProfile(displayName: String, handle: String, bio: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateProfile(displayName, handle, bio)
                .onSuccess {
                    _messages.tryEmit("प्रोफ़ाइल अपडेट हो गई ✨")
                    onDone()
                }
                .onFailure {
                    _messages.tryEmit(it.localizedMessage ?: "प्रोफ़ाइल सेव नहीं हो सकी")
                }
        }
    }

    fun publishPost(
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
        moodTag: String,
        onPublished: () -> Unit
    ) {
        if (_isPublishing.value) return
        _isPublishing.value = true
        viewModelScope.launch {
            try {
                val profile = currentUserProfile.value
                    ?: repository.ensureUserProfile(firebaseUser).getOrNull()
                if (profile == null) {
                    _messages.tryEmit("प्रोफ़ाइल तैयार नहीं हुई, कृपया दोबारा प्रयास करें")
                    return@launch
                }
                repository.createPost(
                    profile = profile,
                    mediaType = mediaType,
                    mediaDataBase64 = mediaDataBase64,
                    localVideoPath = localVideoPath,
                    backdropId = backdropId,
                    videoDurationMs = videoDurationMs,
                    poemText = poemText,
                    poemCredit = poemCredit,
                    caption = caption,
                    language = language,
                    contentKind = contentKind,
                    fontKey = fontKey,
                    animationKey = animationKey,
                    textColorKey = textColorKey,
                    overlayStyleKey = overlayStyleKey,
                    textAlignKey = textAlignKey,
                    textPositionKey = textPositionKey,
                    moodTag = moodTag
                ).onSuccess {
                    _messages.tryEmit("आपकी पोस्ट महफ़िल में सज गई! ✨")
                    _feedFilter.value = FeedFilter.ALL
                    _selectedTab.value = AppTab.FEED
                    onPublished()
                }.onFailure {
                    _messages.tryEmit(it.localizedMessage ?: "पोस्ट पब्लिश नहीं हो सकी")
                }
            } finally {
                _isPublishing.value = false
            }
        }
    }

    fun deletePost(post: Post) {
        viewModelScope.launch {
            repository.deletePost(post)
                .onSuccess {
                    if (_detailPost.value?.id == post.id) _detailPost.value = null
                    _messages.tryEmit("पोस्ट हटा दी गई")
                }
                .onFailure {
                    _messages.tryEmit("पोस्ट हटाई नहीं जा सकी")
                }
        }
    }

    private companion object {
        const val TAG = "MehfilVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
