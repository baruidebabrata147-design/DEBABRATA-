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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.components.PostCard
import com.example.ui.state.FeedFilter
import com.example.ui.state.UiState
import com.example.ui.theme.BorderPlum
import com.example.ui.theme.DuskPlum
import com.example.ui.theme.GaladaFontFamily
import com.example.ui.theme.GulabRose
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.KalamFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MutedSand
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.VelvetPlum
import com.example.ui.theme.WarmIvory

@Composable
fun FeedScreen(
    postsState: UiState<List<Post>>,
    filteredPosts: List<Post>,
    selectedFilter: FeedFilter,
    likedPostIds: Set<String>,
    followingIds: Set<String>,
    currentUserId: String,
    onFilterSelected: (FeedFilter) -> Unit,
    onLikeClick: (Post) -> Unit,
    onCommentClick: (Post) -> Unit,
    onFollowClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onDeleteClick: (Post) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Editorial Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Mehfil",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = WarmIvory
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "शायरी",
                        fontFamily = KalamFontFamily,
                        fontSize = 12.sp,
                        color = MarigoldGold
                    )
                    Text(text = "•", color = MutedSand, fontSize = 10.sp)
                    Text(
                        text = "কবিতা ও গান",
                        fontFamily = GaladaFontFamily,
                        fontSize = 13.sp,
                        color = GulabRose
                    )
                }
            }

            Surface(
                color = RoyalPlum,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(MarigoldGold, GulabRose)),
                        RoundedCornerShape(999.dp)
                    )
                    .clickable(onClick = onCreateClick)
                    .testTag("feed_compose_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "New post",
                        tint = MarigoldGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "नई शायरी",
                        fontFamily = HindSiliguriFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = WarmIvory
                    )
                }
            }
        }

        // Scrollable Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeedFilter.entries.forEach { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { onFilterSelected(filter) },
                    label = {
                        Text(
                            text = filter.label,
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = VelvetPlum,
                        labelColor = MutedSand,
                        selectedContainerColor = MarigoldGold,
                        selectedLabelColor = Color(0xFF231604)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = BorderPlum,
                        selectedBorderColor = MarigoldGold
                    ),
                    modifier = Modifier.testTag("feed_filter_${filter.name.lowercase()}")
                )
            }
        }

        when (postsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MarigoldGold)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = postsState.message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            is UiState.Success -> {
                if (filteredPosts.isEmpty()) {
                    EmptyFeedState(
                        isFiltered = selectedFilter != FeedFilter.ALL,
                        onCreateClick = onCreateClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 620.dp)
                            .weight(1f),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        items(filteredPosts, key = { it.id }) { post ->
                            PostCard(
                                post = post,
                                currentUserId = currentUserId,
                                liked = post.id in likedPostIds,
                                followingAuthor = post.authorId in followingIds,
                                onLikeClick = { onLikeClick(post) },
                                onCommentClick = { onCommentClick(post) },
                                onFollowClick = { onFollowClick(post.authorId) },
                                onAuthorClick = { onAuthorClick(post.authorId) },
                                onDeleteClick = { onDeleteClick(post) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFeedState(
    isFiltered: Boolean,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Surface(
            color = VelvetPlum,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .border(1.dp, BorderPlum, RoundedCornerShape(26.dp))
                .padding(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(DuskPlum, MarigoldGold.copy(alpha = 0.25f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MarigoldGold,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isFiltered) "इस श्रेणी में अभी कोई पोस्ट नहीं" else "महफ़िल आपका इंतज़ार कर रही है",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmIvory,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "अपनी पहली फोटो या वीडियो पर हिंदी या बंगाली शायरी और गाने की लाइनें सुंदर एनिमेशन के साथ सजाएँ।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onCreateClick,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MarigoldGold,
                        contentColor = Color(0xFF231604)
                    ),
                    modifier = Modifier.testTag("empty_create_post_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "पहली पोस्ट बनाएँ",
                        fontFamily = HindSiliguriFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
