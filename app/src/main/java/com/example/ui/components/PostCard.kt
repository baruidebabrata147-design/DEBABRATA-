package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LyricAnimation
import com.example.model.PoetFont
import com.example.model.PoetLanguage
import com.example.model.Post
import com.example.ui.theme.BorderPlum
import com.example.ui.theme.DuskPlum
import com.example.ui.theme.GulabRose
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MonsoonTeal
import com.example.ui.theme.MutedSand
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.VelvetPlum
import com.example.ui.theme.WarmIvory

@Composable
fun PostCard(
    post: Post,
    currentUserId: String,
    liked: Boolean,
    followingAuthor: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onFollowClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var replayCount by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val heartScale by animateFloatAsState(
        targetValue = if (liked) 1.18f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "heart_scale"
    )

    val isOwnPost = post.authorId == currentUserId
    val languageLabel = PoetLanguage.fromKey(post.language).label
    val animLabel = LyricAnimation.fromKey(post.animationKey).label
    val fontLabel = PoetFont.fromKey(post.fontKey).label

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderPlum.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = VelvetPlum,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Author Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onAuthorClick)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileAvatar(
                        displayName = post.authorName,
                        photoUrl = post.authorPhotoUrl,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = post.authorName.ifBlank { "Kavi" },
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "@${post.authorHandle} • ${formatRelativeTime(post.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSand,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isOwnPost) {
                    Button(
                        onClick = onFollowClick,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (followingAuthor) DuskPlum else MarigoldGold,
                            contentColor = if (followingAuthor) WarmIvory else MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("follow_button_${post.authorId}")
                    ) {
                        Text(
                            text = if (followingAuthor) "फ़ॉलोइंग" else "फ़ॉलो",
                            fontFamily = HindSiliguriFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_post_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete post",
                            tint = MutedSand,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Poetry / Video Media Canvas
            AnimatedLyricCanvas(
                mediaType = post.mediaType,
                mediaDataBase64 = post.mediaDataBase64,
                localVideoPath = post.localVideoPath,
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
                replayTrigger = replayCount,
                isPlaying = playing,
                onTogglePlay = { playing = !playing },
                onDoubleTapLike = { if (!liked) onLikeClick() },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 4.6f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Metadata Badges (Language + Font + Animation)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetaPill(label = languageLabel, accent = MonsoonTeal)
                MetaPill(label = fontLabel.substringBefore(" ("), accent = MarigoldGold)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(RoyalPlum)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = GulabRose,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = animLabel,
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 11.sp,
                        color = WarmIvory
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Action Bar (Like, Comment, Replay Animation, Share)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onLikeClick,
                        modifier = Modifier.testTag("like_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (liked) "Unlike post" else "Like post",
                            tint = if (liked) GulabRose else WarmIvory,
                            modifier = Modifier
                                .size(24.dp)
                                .scale(heartScale)
                        )
                    }
                    Text(
                        text = "${post.likesCount}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (liked) GulabRose else WarmIvory
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onCommentClick,
                        modifier = Modifier.testTag("comment_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = WarmIvory,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "${post.commentsCount}",
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmIvory
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            playing = true
                            replayCount += 1
                        },
                        modifier = Modifier.testTag("replay_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = "Replay lyric animation",
                            tint = MarigoldGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val shareText = buildString {
                            append(post.poemText)
                            if (post.poemCredit.isNotBlank()) append("\n— ${post.poemCredit}")
                            append("\n\nShared via Mehfil (@${post.authorHandle})")
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "शायरी शेयर करें"))
                    },
                    modifier = Modifier.testTag("share_button_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share post",
                        tint = MutedSand,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // Optional Caption
            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmIvory.copy(alpha = 0.88f),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = RoyalPlum,
            title = { Text("पोस्ट हटाएँ?", color = WarmIvory) },
            text = { Text("क्या आप इस पोस्ट को हमेशा के लिए हटाना चाहते हैं?", color = MutedSand) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteClick()
                    },
                    modifier = Modifier.testTag("confirm_delete_post_button")
                ) {
                    Text("हटाएँ", color = GulabRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("रद्द करें", color = WarmIvory)
                }
            }
        )
    }
}

@Composable
private fun MetaPill(label: String, accent: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.22f), MarigoldDeep.copy(alpha = 0.14f))
                )
            )
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontFamily = HindSiliguriFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = accent
        )
    }
}
