package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Post
import com.example.model.UserProfile
import com.example.ui.components.AnimatedLyricCanvas
import com.example.ui.components.PostCard
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.BorderPlum
import com.example.ui.theme.DuskPlum
import com.example.ui.theme.GulabRose
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MutedSand
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.VelvetPlum
import com.example.ui.theme.WarmIvory

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    posts: List<Post>,
    currentUserId: String,
    isFollowing: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onFollowClick: () -> Unit,
    onSaveProfile: (String, String, String, () -> Unit) -> Unit,
    onSignOutClick: () -> Unit,
    onPostClick: (Post) -> Unit,
    modifier: Modifier = Modifier
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val isOwnProfile = profile?.userId == currentUserId || profile?.id == currentUserId || !showBackButton
    var showEditDialog by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 155.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (showBackButton) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = WarmIvory
                            )
                        }
                    } else {
                        Text(
                            text = "प्रोफ़ाइल",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = WarmIvory
                        )
                    }

                    if (isOwnProfile) {
                        IconButton(
                            onClick = onSignOutClick,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out",
                                tint = MutedSand
                            )
                        }
                    }
                }

                Surface(
                    color = VelvetPlum,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(MarigoldGold.copy(alpha = 0.45f), BorderPlum)
                            ),
                            RoundedCornerShape(26.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ProfileAvatar(
                            displayName = profile?.displayName ?: "Kavi",
                            photoUrl = profile?.photoUrl ?: "",
                            size = 82.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = profile?.displayName ?: "Kavi",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = WarmIvory
                        )
                        Text(
                            text = "@${profile?.handle ?: "kavi"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MarigoldGold
                        )
                        if (!profile?.bio.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = profile?.bio.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmIvory.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatBlock("पोस्ट", "${posts.size}")
                            StatBlock("फ़ॉलोअर्स", "${profile?.followersCount ?: 0}")
                            StatBlock("फ़ॉलोइंग", "${profile?.followingCount ?: 0}")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isOwnProfile) {
                            OutlinedButton(
                                onClick = { showEditDialog = true },
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Filled.Edit, null, tint = MarigoldGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("प्रोफ़ाइल संपादित करें", color = WarmIvory, fontFamily = HindSiliguriFontFamily)
                            }
                        } else {
                            Button(
                                onClick = onFollowClick,
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFollowing) DuskPlum else MarigoldGold,
                                    contentColor = if (isFollowing) WarmIvory else Color(0xFF231604)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_follow_button")
                            ) {
                                Text(
                                    text = if (isFollowing) "फ़ॉलोइंग" else "फ़ॉलो करें",
                                    fontFamily = HindSiliguriFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "रचनाएँ • রচনা (${posts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    modifier = Modifier.align(Alignment.Start)
                )
            }
        }

        if (posts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "अभी तक कोई पोस्ट नहीं है",
                        color = MutedSand,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(posts, key = { it.id }) { post ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BorderPlum.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .clickable { onPostClick(post) }
                ) {
                    AnimatedLyricCanvas(
                        mediaType = post.mediaType,
                        mediaDataBase64 = post.mediaDataBase64,
                        localVideoPath = "",
                        backdropId = post.backdropId,
                        videoDurationMs = post.videoDurationMs,
                        poemText = post.poemText,
                        poemCredit = post.poemCredit,
                        contentKind = post.contentKind,
                        fontKey = post.fontKey,
                        animationKey = post.animationKey,
                        textColorKey = post.textColorKey,
                        overlayStyleKey = post.overlayStyleKey,
                        textAlignKey = post.textAlignKey,
                        textPositionKey = post.textPositionKey,
                        isPlaying = false,
                        compactMode = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xAA140C1E))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = GulabRose,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${post.likesCount}",
                            color = WarmIvory,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog && profile != null) {
        var name by remember { mutableStateOf(profile.displayName) }
        var handle by remember { mutableStateOf(profile.handle) }
        var bio by remember { mutableStateOf(profile.bio) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = RoyalPlum,
            title = { Text("प्रोफ़ाइल संपादित करें", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 60) name = it },
                        label = { Text("नाम") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MarigoldGold,
                            unfocusedBorderColor = BorderPlum,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        )
                    )
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { if (it.length <= 36) handle = it },
                        label = { Text("हैंडल (@)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MarigoldGold,
                            unfocusedBorderColor = BorderPlum,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        )
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 220) bio = it },
                        label = { Text("बायो") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MarigoldGold,
                            unfocusedBorderColor = BorderPlum,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveProfile(name, handle, bio) { showEditDialog = false }
                    },
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text("सेव करें", color = MarigoldGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("रद्द करें", color = WarmIvory)
                }
            }
        )
    }
}

@Composable
fun PostDetailScreen(
    post: Post,
    currentUserId: String,
    liked: Boolean,
    followingAuthor: Boolean,
    onBack: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onFollowClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightPlum)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("post_detail_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = WarmIvory)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "पोस्ट",
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = WarmIvory
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        PostCard(
            post = post,
            currentUserId = currentUserId,
            liked = liked,
            followingAuthor = followingAuthor,
            onLikeClick = onLikeClick,
            onCommentClick = onCommentClick,
            onFollowClick = onFollowClick,
            onAuthorClick = onAuthorClick,
            onDeleteClick = onDeleteClick,
            modifier = Modifier.widthIn(max = 620.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatBlock(label: String, count: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = WarmIvory
        )
        Text(
            text = label,
            fontFamily = HindSiliguriFontFamily,
            fontSize = 12.sp,
            color = MutedSand
        )
    }
}
