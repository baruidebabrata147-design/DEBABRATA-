package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MehfilPresets
import com.example.model.Post
import com.example.model.UserProfile
import com.example.ui.components.AnimatedLyricCanvas
import com.example.ui.components.ProfileAvatar
import com.example.ui.state.UiState
import com.example.ui.theme.BorderPlum
import com.example.ui.theme.DuskPlum
import com.example.ui.theme.GulabRose
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MutedSand
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.VelvetPlum
import com.example.ui.theme.WarmIvory

@Composable
fun ExploreScreen(
    postsState: UiState<List<Post>>,
    usersState: UiState<List<UserProfile>>,
    searchQuery: String,
    selectedMood: String?,
    followingIds: Set<String>,
    currentUserId: String,
    onSearchChange: (String) -> Unit,
    onMoodToggle: (String) -> Unit,
    onFollowClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onPostClick: (Post) -> Unit,
    modifier: Modifier = Modifier
) {
    val allPosts = (postsState as? UiState.Success)?.data ?: emptyList()
    val allUsers = (usersState as? UiState.Success)?.data ?: emptyList()

    val filteredUsers = remember(allUsers, searchQuery, currentUserId) {
        val q = searchQuery.trim().lowercase()
        allUsers
            .filter { it.userId != currentUserId && it.id != currentUserId }
            .filter {
                q.isEmpty() ||
                    it.displayName.lowercase().contains(q) ||
                    it.handle.lowercase().contains(q) ||
                    it.bio.lowercase().contains(q)
            }
    }

    val filteredPosts = remember(allPosts, searchQuery, selectedMood) {
        val q = searchQuery.trim().lowercase()
        allPosts.filter { post ->
            val moodOk = selectedMood == null || post.moodTag == selectedMood
            val queryOk = q.isEmpty() ||
                post.poemText.lowercase().contains(q) ||
                post.poemCredit.lowercase().contains(q) ||
                post.caption.lowercase().contains(q) ||
                post.authorName.lowercase().contains(q) ||
                post.authorHandle.lowercase().contains(q)
            moodOk && queryOk
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text(
                    text = "खोजें • খুঁজুন",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "शायरी, गाना या कवि खोजें...",
                            color = MutedSand,
                            fontFamily = HindSiliguriFontFamily
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MarigoldGold)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = MutedSand)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(999.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MarigoldGold,
                        unfocusedBorderColor = BorderPlum,
                        focusedContainerColor = RoyalPlum,
                        unfocusedContainerColor = VelvetPlum,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                        cursorColor = MarigoldGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MehfilPresets.moods.forEach { (key, label) ->
                        val selected = selectedMood == key
                        FilterChip(
                            selected = selected,
                            onClick = { onMoodToggle(key) },
                            label = {
                                Text(
                                    text = label,
                                    fontFamily = HindSiliguriFontFamily,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = VelvetPlum,
                                labelColor = MutedSand,
                                selectedContainerColor = GulabRose,
                                selectedLabelColor = Color(0xFF2B0913)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = BorderPlum,
                                selectedBorderColor = GulabRose
                            ),
                            modifier = Modifier.testTag("mood_chip_${key.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filteredUsers.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "रचनाकार • স্রষ্টারা",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredUsers, key = { it.id.ifBlank { it.userId } }) { user ->
                            val uid = user.userId.ifBlank { user.id }
                            CreatorCard(
                                user = user,
                                isFollowing = uid in followingIds,
                                onFollowClick = { onFollowClick(uid) },
                                onCardClick = { onAuthorClick(uid) }
                            )
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "महफ़िल की झलकियाँ (${filteredPosts.size})",
                style = MaterialTheme.typography.titleMedium,
                color = WarmIvory,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (filteredPosts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "इस खोज से मेल खाती कोई पोस्ट नहीं मिली",
                        color = MutedSand,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(filteredPosts, key = { it.id }) { post ->
                ExplorePostTile(
                    post = post,
                    onClick = { onPostClick(post) }
                )
            }
        }
    }
}

@Composable
private fun CreatorCard(
    user: UserProfile,
    isFollowing: Boolean,
    onFollowClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Surface(
        color = VelvetPlum,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(146.dp)
            .border(1.dp, BorderPlum, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileAvatar(
                displayName = user.displayName,
                photoUrl = user.photoUrl,
                size = 52.dp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = user.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = WarmIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "@${user.handle}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSand,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onFollowClick,
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowing) DuskPlum else MarigoldGold,
                    contentColor = if (isFollowing) WarmIvory else Color(0xFF231604)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isFollowing) "फ़ॉलोइंग" else "फ़ॉलो",
                    fontFamily = HindSiliguriFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ExplorePostTile(
    post: Post,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, BorderPlum.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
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
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = GulabRose,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "${post.likesCount}",
                color = WarmIvory,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
