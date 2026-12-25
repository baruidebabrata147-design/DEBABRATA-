package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaProcessor
import com.example.model.ContentKind
import com.example.model.InspirationTemplates
import com.example.model.LyricAnimation
import com.example.model.MediaKind
import com.example.model.MehfilPresets
import com.example.model.OverlayStyle
import com.example.model.PoetFont
import com.example.model.PoetLanguage
import com.example.model.TextAlignPreset
import com.example.model.TextColorPreset
import com.example.model.TextPositionPreset
import com.example.ui.components.AnimatedLyricCanvas
import com.example.ui.theme.BorderPlum
import com.example.ui.theme.DuskPlum
import com.example.ui.theme.GulabRose
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MonsoonTeal
import com.example.ui.theme.MutedSand
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.VelvetPlum
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.launch

@Composable
fun CreatePostScreen(
    isPublishing: Boolean,
    onPublish: (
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
        onReset: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mediaKind by remember { mutableStateOf(MediaKind.BACKDROP) }
    var mediaBase64 by remember { mutableStateOf("") }
    var localVideoPath by remember { mutableStateOf("") }
    var videoDurationMs by remember { mutableLongStateOf(0L) }
    var selectedBackdropId by remember { mutableStateOf("monsoon") }
    var isProcessingMedia by remember { mutableStateOf(false) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    var poemText by remember { mutableStateOf(InspirationTemplates.items.first().text) }
    var poemCredit by remember { mutableStateOf(InspirationTemplates.items.first().credit) }
    var caption by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(PoetLanguage.HI) }
    var contentKind by remember { mutableStateOf(ContentKind.SHAYARI) }
    var selectedFont by remember { mutableStateOf(PoetFont.KALAM) }
    var selectedAnimation by remember { mutableStateOf(LyricAnimation.TYPEWRITER) }
    var selectedColor by remember { mutableStateOf(TextColorPreset.GOLD) }
    var selectedOverlay by remember { mutableStateOf(OverlayStyle.GLASS) }
    var selectedAlign by remember { mutableStateOf(TextAlignPreset.CENTER) }
    var selectedPosition by remember { mutableStateOf(TextPositionPreset.CENTER) }
    var selectedMood by remember { mutableStateOf("BARISH") }
    var replayTrigger by remember { mutableIntStateOf(0) }

    // Zero-permission Android Photo Picker (Photos)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingMedia = true
            mediaError = null
            scope.launch {
                MediaProcessor.compressPhotoToBase64(context, uri)
                    .onSuccess { encoded ->
                        mediaKind = MediaKind.PHOTO
                        mediaBase64 = encoded
                        localVideoPath = ""
                        videoDurationMs = 0L
                        replayTrigger += 1
                    }
                    .onFailure {
                        mediaError = it.localizedMessage ?: "फ़ोटो लोड नहीं हो सकी"
                    }
                isProcessingMedia = false
            }
        }
    }

    // Zero-permission Android Photo Picker (Videos)
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingMedia = true
            mediaError = null
            scope.launch {
                MediaProcessor.processPickedVideo(context, uri)
                    .onSuccess { video ->
                        mediaKind = MediaKind.VIDEO
                        mediaBase64 = video.posterBase64
                        localVideoPath = video.localPath
                        videoDurationMs = video.durationMs
                        replayTrigger += 1
                    }
                    .onFailure {
                        mediaError = it.localizedMessage ?: "वीडियो लोड नहीं हो सका"
                    }
                isProcessingMedia = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "रचें • লিখুন",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = WarmIvory
                    )
                    Text(
                        text = "फोटो, वीडियो या बैकड्रॉप पर अपनी भावनाएँ सजाएँ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand
                    )
                }

                IconButton(
                    onClick = { replayTrigger += 1 },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(RoyalPlum)
                        .testTag("composer_replay_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = "Replay animation",
                        tint = MarigoldGold
                    )
                }
            }

            // Live Interactive Animated Preview Canvas
            Box(modifier = Modifier.fillMaxWidth()) {
                AnimatedLyricCanvas(
                    mediaType = mediaKind.key,
                    mediaDataBase64 = mediaBase64,
                    localVideoPath = localVideoPath,
                    backdropId = selectedBackdropId,
                    videoDurationMs = videoDurationMs,
                    poemText = poemText,
                    poemCredit = poemCredit,
                    contentKind = contentKind.key,
                    fontKey = selectedFont.key,
                    animationKey = selectedAnimation.key,
                    textColorKey = selectedColor.key,
                    overlayStyleKey = selectedOverlay.key,
                    textAlignKey = selectedAlign.key,
                    textPositionKey = selectedPosition.key,
                    replayTrigger = replayTrigger,
                    isPlaying = true,
                    onTogglePlay = { replayTrigger += 1 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 4.2f)
                )
                if (isProcessingMedia) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xAA110B18)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MarigoldGold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "मीडिया तैयार हो रहा है...",
                                color = WarmIvory,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            if (mediaError != null) {
                Text(
                    text = mediaError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Media Picker Buttons (Zero-permission Photo Picker)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pick_photo_button")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, null, tint = MarigoldGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("फ़ोटो चुनें", color = WarmIvory, fontFamily = HindSiliguriFontFamily)
                }

                OutlinedButton(
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pick_video_button")
                ) {
                    Icon(Icons.Filled.Videocam, null, tint = MonsoonTeal, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("वीडियो चुनें", color = WarmIvory, fontFamily = HindSiliguriFontFamily)
                }
            }

            // Built-in Atmospheric Backdrops
            SectionLabel("पसंदीदा बैकड्रॉप • ব্যাকড্রপ")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MehfilPresets.backdrops.forEach { preset ->
                    val isSelected = mediaKind == MediaKind.BACKDROP && selectedBackdropId == preset.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(74.dp)
                            .clickable {
                                mediaKind = MediaKind.BACKDROP
                                selectedBackdropId = preset.id
                                mediaBase64 = ""
                                localVideoPath = ""
                                videoDurationMs = 0L
                                replayTrigger += 1
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MarigoldGold else BorderPlum,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            if (preset.drawableRes != null) {
                                val preview = if (LocalInspectionMode.current) {
                                    painterResource(preset.drawableRes)
                                } else null
                                AsyncImage(
                                    model = preset.drawableRes,
                                    contentDescription = preset.label,
                                    placeholder = preview,
                                    error = preview,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(preset.gradientColors))
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(MarigoldGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Check, null, tint = Color(0xFF231604), modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.label,
                            fontFamily = HindSiliguriFontFamily,
                            fontSize = 10.sp,
                            color = if (isSelected) MarigoldGold else MutedSand,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Language & Type Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PoetLanguage.entries.forEach { lang ->
                    val selected = language == lang
                    FilterChip(
                        selected = selected,
                        onClick = { language = lang },
                        label = { Text(lang.label, fontFamily = HindSiliguriFontFamily, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = VelvetPlum,
                            labelColor = MutedSand,
                            selectedContainerColor = MarigoldGold,
                            selectedLabelColor = Color(0xFF231604)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderPlum,
                            selectedBorderColor = MarigoldGold
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentKind.entries.forEach { kind ->
                    val selected = contentKind == kind
                    FilterChip(
                        selected = selected,
                        onClick = { contentKind = kind },
                        label = { Text(kind.label, fontFamily = HindSiliguriFontFamily, fontSize = 12.sp) },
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
                        )
                    )
                }
            }

            // Inspiration Templates
            SectionLabel("त्वरित शायरी / গান टेम्पलेट")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InspirationTemplates.items.forEachIndexed { index, template ->
                    Surface(
                        color = RoyalPlum,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .width(190.dp)
                            .border(1.dp, BorderPlum, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                poemText = template.text
                                poemCredit = template.credit
                                language = template.language
                                contentKind = template.contentKind
                                selectedFont = template.font
                                selectedAnimation = template.animation
                                selectedMood = template.moodTag
                                replayTrigger += 1
                            }
                            .testTag("template_chip_$index")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = template.text.lines().firstOrNull().orEmpty(),
                                fontFamily = template.font.fontFamily,
                                fontSize = 13.sp,
                                color = WarmIvory,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${template.language.label} • ${template.credit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MarigoldGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Lyrics / Shayari Input
            OutlinedTextField(
                value = poemText,
                onValueChange = { if (it.length <= 600) poemText = it },
                label = { Text("शायरी या गाने की लाइनें লিখুন", fontFamily = HindSiliguriFontFamily) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MarigoldGold,
                    unfocusedBorderColor = BorderPlum,
                    focusedContainerColor = VelvetPlum,
                    unfocusedContainerColor = VelvetPlum,
                    focusedTextColor = WarmIvory,
                    unfocusedTextColor = WarmIvory,
                    focusedLabelColor = MarigoldGold,
                    unfocusedLabelColor = MutedSand,
                    cursorColor = MarigoldGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poem_text_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = poemCredit,
                    onValueChange = { if (it.length <= 100) poemCredit = it },
                    label = { Text("शायर / गीत नाम", fontFamily = HindSiliguriFontFamily) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MarigoldGold,
                        unfocusedBorderColor = BorderPlum,
                        focusedContainerColor = VelvetPlum,
                        unfocusedContainerColor = VelvetPlum,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                        focusedLabelColor = MarigoldGold,
                        unfocusedLabelColor = MutedSand
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = caption,
                    onValueChange = { if (it.length <= 300) caption = it },
                    label = { Text("कैप्शन (वैकल्पिक)", fontFamily = HindSiliguriFontFamily) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MarigoldGold,
                        unfocusedBorderColor = BorderPlum,
                        focusedContainerColor = VelvetPlum,
                        unfocusedContainerColor = VelvetPlum,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                        focusedLabelColor = MarigoldGold,
                        unfocusedLabelColor = MutedSand
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // Font Picker (each chip previews its own bundled Hindi/Bengali font!)
            SectionLabel("फॉन्ट शैली • ফন্ট")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PoetFont.entries.forEach { font ->
                    val selected = selectedFont == font
                    Surface(
                        color = if (selected) MarigoldGold else RoyalPlum,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (selected) MarigoldGold else BorderPlum,
                                RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedFont = font
                                replayTrigger += 1
                            }
                            .testTag("font_chip_${font.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = font.sample,
                                fontFamily = font.fontFamily,
                                fontSize = 15.sp,
                                color = if (selected) Color(0xFF231604) else WarmIvory
                            )
                            Text(
                                text = font.label,
                                fontFamily = HindSiliguriFontFamily,
                                fontSize = 10.sp,
                                color = if (selected) Color(0xFF3E2608) else MutedSand
                            )
                        }
                    }
                }
            }

            // Animation Picker
            SectionLabel("एनिमेशन इफ़ेक्ट • অ্যানিমেশন")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LyricAnimation.entries.forEach { anim ->
                    val selected = selectedAnimation == anim
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedAnimation = anim
                            replayTrigger += 1
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (selected) Color(0xFF231604) else MarigoldGold,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Column {
                                Text(anim.label, fontFamily = HindSiliguriFontFamily, fontSize = 12.sp)
                                Text(anim.subtitle, fontSize = 9.sp)
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = VelvetPlum,
                            labelColor = WarmIvory,
                            selectedContainerColor = MarigoldGold,
                            selectedLabelColor = Color(0xFF231604)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderPlum,
                            selectedBorderColor = MarigoldGold
                        ),
                        modifier = Modifier.testTag("anim_chip_${anim.name.lowercase()}")
                    )
                }
            }

            // Text Color Swatches + Alignment + Position
            SectionLabel("रंग, शैली और स्थिति")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextColorPreset.entries.forEach { preset ->
                        val selected = selectedColor == preset
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(preset.color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) WarmIvory else Color(0x55FFFFFF),
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = preset },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, null, tint = Color(0xFF1A1025), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextAlignPreset.entries.forEach { align ->
                        val icon = when (align) {
                            TextAlignPreset.START -> Icons.AutoMirrored.Filled.FormatAlignLeft
                            TextAlignPreset.CENTER -> Icons.Filled.FormatAlignCenter
                            TextAlignPreset.END -> Icons.AutoMirrored.Filled.FormatAlignRight
                        }
                        IconButton(
                            onClick = { selectedAlign = align },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selectedAlign == align) DuskPlum else Color.Transparent)
                        ) {
                            Icon(
                                icon,
                                contentDescription = align.label,
                                tint = if (selectedAlign == align) MarigoldGold else MutedSand,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Overlay Card Style & Position Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverlayStyle.entries.forEach { style ->
                    val selected = selectedOverlay == style
                    FilterChip(
                        selected = selected,
                        onClick = { selectedOverlay = style },
                        label = { Text(style.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = VelvetPlum,
                            labelColor = MutedSand,
                            selectedContainerColor = MonsoonTeal,
                            selectedLabelColor = Color(0xFF062523)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderPlum,
                            selectedBorderColor = MonsoonTeal
                        )
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                TextPositionPreset.entries.forEach { pos ->
                    val selected = selectedPosition == pos
                    FilterChip(
                        selected = selected,
                        onClick = { selectedPosition = pos },
                        label = { Text(pos.label, fontSize = 12.sp) },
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
                        )
                    )
                }
            }

            // Mood Tag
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
                        onClick = { selectedMood = key },
                        label = { Text(label, fontFamily = HindSiliguriFontFamily, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = VelvetPlum,
                            labelColor = MutedSand,
                            selectedContainerColor = DuskPlum,
                            selectedLabelColor = MarigoldGold
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderPlum,
                            selectedBorderColor = MarigoldGold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Publish CTA
            Button(
                onClick = {
                    onPublish(
                        mediaKind.key,
                        mediaBase64,
                        localVideoPath,
                        selectedBackdropId,
                        videoDurationMs,
                        poemText,
                        poemCredit,
                        caption,
                        language.key,
                        contentKind.key,
                        selectedFont.key,
                        selectedAnimation.key,
                        selectedColor.key,
                        selectedOverlay.key,
                        selectedAlign.key,
                        selectedPosition.key,
                        selectedMood
                    ) {
                        mediaBase64 = ""
                        localVideoPath = ""
                        videoDurationMs = 0L
                        mediaKind = MediaKind.BACKDROP
                        caption = ""
                    }
                },
                enabled = !isPublishing && !isProcessingMedia && poemText.isNotBlank(),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MarigoldGold,
                    contentColor = Color(0xFF231604)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_post_button")
            ) {
                if (isPublishing) {
                    CircularProgressIndicator(
                        color = Color(0xFF231604),
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = "महफ़िल में पोस्ट करें ✨",
                        fontFamily = HindSiliguriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MarigoldGold,
        fontFamily = HindSiliguriFontFamily
    )
}
