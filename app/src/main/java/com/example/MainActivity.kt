package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.MehfilRepository
import com.example.ui.components.CommentsSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.PostDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.state.AppTab
import com.example.ui.state.MehfilViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.DuskPlum
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MehfilTheme
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MutedSand
import com.example.ui.theme.VelvetPlum
import com.example.ui.theme.WarmIvory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MehfilTheme {
                MehfilRoot()
            }
        }
    }
}

@Composable
private fun MehfilRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            MehfilAuthenticatedShell(firebaseUser = user)
        }
    }
}

@Composable
private fun MehfilAuthenticatedShell(firebaseUser: FirebaseUser) {
    val uid = firebaseUser.uid
    val vm: MehfilViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MehfilViewModel(MehfilRepository(db), uid, firebaseUser)
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val feedFilter by vm.feedFilter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedMood by vm.selectedMood.collectAsStateWithLifecycle()
    val postsState by vm.postsState.collectAsStateWithLifecycle()
    val usersState by vm.usersState.collectAsStateWithLifecycle()
    val filteredPosts by vm.filteredFeedPosts.collectAsStateWithLifecycle()
    val likedPostIds by vm.likedPostIds.collectAsStateWithLifecycle()
    val followingIds by vm.followingIds.collectAsStateWithLifecycle()
    val currentUserProfile by vm.currentUserProfile.collectAsStateWithLifecycle()
    val activeCommentPost by vm.activeCommentPost.collectAsStateWithLifecycle()
    val commentsState by vm.commentsState.collectAsStateWithLifecycle()
    val viewingUserId by vm.viewingUserId.collectAsStateWithLifecycle()
    val detailPost by vm.detailPost.collectAsStateWithLifecycle()
    val isPublishing by vm.isPublishing.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val allPosts = (postsState as? UiState.Success)?.data ?: emptyList()
    val allUsers = (usersState as? UiState.Success)?.data ?: emptyList()

    // Keep detail post live with latest like/comment counters
    val liveDetailPost = detailPost?.let { dp ->
        allPosts.firstOrNull { it.id == dp.id } ?: dp
    }
    // Keep comment sheet post live with latest commentsCount
    val liveCommentPost = activeCommentPost?.let { cp ->
        allPosts.firstOrNull { it.id == cp.id } ?: cp
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A1026), MidnightPlum, Color(0xFF0E0815))
                )
            )
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && liveDetailPost == null && viewingUserId == null) {
                    NavigationBar(
                        containerColor = VelvetPlum.copy(alpha = 0.96f),
                        contentColor = WarmIvory
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { TabIcon(tab, selected) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontFamily = HindSiliguriFontFamily
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF231604),
                                    selectedTextColor = MarigoldGold,
                                    indicatorColor = MarigoldGold,
                                    unselectedIconColor = MutedSand,
                                    unselectedTextColor = MutedSand
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = VelvetPlum.copy(alpha = 0.92f),
                        contentColor = WarmIvory
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab && liveDetailPost == null && viewingUserId == null
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { TabIcon(tab, selected) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontFamily = HindSiliguriFontFamily
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color(0xFF231604),
                                    selectedTextColor = MarigoldGold,
                                    indicatorColor = MarigoldGold,
                                    unselectedIconColor = MutedSand,
                                    unselectedTextColor = MutedSand
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when {
                        liveDetailPost != null -> {
                            PostDetailScreen(
                                post = liveDetailPost,
                                currentUserId = uid,
                                liked = liveDetailPost.id in likedPostIds,
                                followingAuthor = liveDetailPost.authorId in followingIds,
                                onBack = { vm.closePostDetail() },
                                onLikeClick = { vm.toggleLike(liveDetailPost) },
                                onCommentClick = { vm.openComments(liveDetailPost) },
                                onFollowClick = { vm.toggleFollow(liveDetailPost.authorId) },
                                onAuthorClick = { vm.openUserProfile(liveDetailPost.authorId) },
                                onDeleteClick = { vm.deletePost(liveDetailPost) }
                            )
                        }

                        viewingUserId != null -> {
                            val viewedProfile = allUsers.firstOrNull {
                                it.userId == viewingUserId || it.id == viewingUserId
                            }
                            val viewedPosts = allPosts.filter { it.authorId == viewingUserId }
                            ProfileScreen(
                                profile = viewedProfile,
                                posts = viewedPosts,
                                currentUserId = uid,
                                isFollowing = viewingUserId in followingIds,
                                showBackButton = true,
                                onBack = { vm.closeUserProfile() },
                                onFollowClick = { viewingUserId?.let { vm.toggleFollow(it) } },
                                onSaveProfile = { name, handle, bio, done ->
                                    vm.updateProfile(name, handle, bio, done)
                                },
                                onSignOutClick = {
                                    signOutUser(credentialManager, scope)
                                },
                                onPostClick = { vm.openPostDetail(it) }
                            )
                        }

                        else -> {
                            when (selectedTab) {
                                AppTab.FEED -> FeedScreen(
                                    postsState = postsState,
                                    filteredPosts = filteredPosts,
                                    selectedFilter = feedFilter,
                                    likedPostIds = likedPostIds,
                                    followingIds = followingIds,
                                    currentUserId = uid,
                                    onFilterSelected = { vm.setFeedFilter(it) },
                                    onLikeClick = { vm.toggleLike(it) },
                                    onCommentClick = { vm.openComments(it) },
                                    onFollowClick = { vm.toggleFollow(it) },
                                    onAuthorClick = { vm.openUserProfile(it) },
                                    onDeleteClick = { vm.deletePost(it) },
                                    onCreateClick = { vm.selectTab(AppTab.CREATE) }
                                )

                                AppTab.EXPLORE -> ExploreScreen(
                                    postsState = postsState,
                                    usersState = usersState,
                                    searchQuery = searchQuery,
                                    selectedMood = selectedMood,
                                    followingIds = followingIds,
                                    currentUserId = uid,
                                    onSearchChange = { vm.setSearchQuery(it) },
                                    onMoodToggle = { vm.toggleMoodFilter(it) },
                                    onFollowClick = { vm.toggleFollow(it) },
                                    onAuthorClick = { vm.openUserProfile(it) },
                                    onPostClick = { vm.openPostDetail(it) }
                                )

                                AppTab.CREATE -> CreatePostScreen(
                                    isPublishing = isPublishing,
                                    onPublish = { mediaType, mediaDataBase64, localVideoPath, backdropId,
                                                  videoDurationMs, poemText, poemCredit, caption,
                                                  language, contentKind, fontKey, animationKey,
                                                  textColorKey, overlayStyleKey, textAlignKey,
                                                  textPositionKey, moodTag, onReset ->
                                        vm.publishPost(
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
                                            moodTag = moodTag,
                                            onPublished = onReset
                                        )
                                    }
                                )

                                AppTab.PROFILE -> {
                                    val ownPosts = allPosts.filter { it.authorId == uid }
                                    ProfileScreen(
                                        profile = currentUserProfile,
                                        posts = ownPosts,
                                        currentUserId = uid,
                                        isFollowing = false,
                                        showBackButton = false,
                                        onBack = {},
                                        onFollowClick = {},
                                        onSaveProfile = { name, handle, bio, done ->
                                            vm.updateProfile(name, handle, bio, done)
                                        },
                                        onSignOutClick = {
                                            signOutUser(credentialManager, scope)
                                        },
                                        onPostClick = { vm.openPostDetail(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (liveCommentPost != null) {
        CommentsSheet(
            post = liveCommentPost,
            commentsState = commentsState,
            currentUserId = uid,
            onDismiss = { vm.closeComments() },
            onSendComment = { text -> vm.addComment(liveCommentPost, text) },
            onDeleteComment = { comment -> vm.deleteComment(liveCommentPost.id, comment) },
            onAuthorClick = { authorId -> vm.openUserProfile(authorId) }
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.FEED -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
        AppTab.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
        AppTab.CREATE -> if (selected) Icons.Filled.AddCircle else Icons.Outlined.AddCircleOutline
        AppTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }
    Icon(imageVector = icon, contentDescription = tab.label)
}
