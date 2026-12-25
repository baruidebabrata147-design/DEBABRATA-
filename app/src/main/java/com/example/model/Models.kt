package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.ui.theme.GaladaFontFamily
import com.example.ui.theme.GulabRose
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.KalamFontFamily
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MonsoonTeal
import com.example.ui.theme.NotoSerifBengaliFontFamily
import com.example.ui.theme.NotoSerifDevanagariFontFamily
import com.example.ui.theme.RozhaOneFontFamily
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.WarmIvory
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val visibility: String = "PUBLIC",
    val displayName: String = "",
    val handle: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val postsCount: Long = 0L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val visibility: String = "PUBLIC",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorPhotoUrl: String = "",
    val mediaType: String = "BACKDROP",
    val mediaDataBase64: String = "",
    val localVideoPath: String = "",
    val backdropId: String = "monsoon",
    val videoDurationMs: Long = 0L,
    val poemText: String = "",
    val poemCredit: String = "",
    val caption: String = "",
    val language: String = "HI",
    val contentKind: String = "SHAYARI",
    val fontKey: String = "KALAM",
    val animationKey: String = "FADE_LINES",
    val textColorKey: String = "GOLD",
    val overlayStyleKey: String = "GLASS",
    val textAlignKey: String = "CENTER",
    val textPositionKey: String = "CENTER",
    val moodTag: String = "BARISH",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Comment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val visibility: String = "PUBLIC",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorPhotoUrl: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Follow(
    @DocumentId val id: String = "",
    val followerId: String = "",
    val targetUserId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LikedPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class MediaKind(val key: String) {
    PHOTO("PHOTO"),
    VIDEO("VIDEO"),
    BACKDROP("BACKDROP");

    companion object {
        fun fromKey(raw: String): MediaKind =
            entries.firstOrNull { it.key == raw } ?: BACKDROP
    }
}

enum class PoetLanguage(val key: String, val label: String) {
    HI("HI", "हिंदी"),
    BN("BN", "বাংলা"),
    BOTH("BOTH", "हिं / বাং");

    companion object {
        fun fromKey(raw: String): PoetLanguage =
            entries.firstOrNull { it.key == raw } ?: HI
    }
}

enum class ContentKind(val key: String, val label: String) {
    SHAYARI("SHAYARI", "शायरी / কবিতা"),
    LYRIC("LYRIC", "गाना / গান");

    companion object {
        fun fromKey(raw: String): ContentKind =
            entries.firstOrNull { it.key == raw } ?: SHAYARI
    }
}

enum class PoetFont(
    val key: String,
    val label: String,
    val sample: String,
    val fontFamily: FontFamily
) {
    KALAM("KALAM", "कलम (Ink)", "दिल की बात", KalamFontFamily),
    NOTO_SERIF_HI("NOTO_SERIF_HI", "काव्य (Hindi)", "नज़्म-ए-दिल", NotoSerifDevanagariFontFamily),
    ROZHA_ONE("ROZHA_ONE", "ग़ज़ल (Bold)", "इश्क़", RozhaOneFontFamily),
    NOTO_SERIF_BN("NOTO_SERIF_BN", "কাব্য (Bangla)", "মনের কথা", NotoSerifBengaliFontFamily),
    GALADA("GALADA", "সুর (Script)", "সুরের মায়া", GaladaFontFamily),
    HIND_SILIGURI("HIND_SILIGURI", "आधुनिक / আধুনিক", "सुंदर • সুন্দর", HindSiliguriFontFamily);

    companion object {
        fun fromKey(raw: String): PoetFont =
            entries.firstOrNull { it.key == raw } ?: KALAM
    }
}

enum class LyricAnimation(val key: String, val label: String, val subtitle: String) {
    FADE_LINES("FADE_LINES", "धीरे उभरें", "Fade Lines"),
    TYPEWRITER("TYPEWRITER", "स्याही लेखन", "Typewriter"),
    FLOAT_GLOW("FLOAT_GLOW", "चाँदनी लहर", "Float Glow"),
    WAVE_RISE("WAVE_RISE", "सुर तरंग", "Wave Rise"),
    CINEMATIC_ZOOM("CINEMATIC_ZOOM", "सिनेमा", "Ken Burns");

    companion object {
        fun fromKey(raw: String): LyricAnimation =
            entries.firstOrNull { it.key == raw } ?: FADE_LINES
    }
}

enum class TextColorPreset(val key: String, val label: String, val color: Color) {
    IVORY("IVORY", "Ivory", WarmIvory),
    GOLD("GOLD", "Gold", MarigoldGold),
    ROSE("ROSE", "Rose", GulabRose),
    TEAL("TEAL", "Teal", MonsoonTeal),
    LAVENDER("LAVENDER", "Lavender", SoftLavender);

    companion object {
        fun fromKey(raw: String): TextColorPreset =
            entries.firstOrNull { it.key == raw } ?: GOLD
    }
}

enum class OverlayStyle(val key: String, val label: String) {
    GLOW("GLOW", "Glow"),
    GLASS("GLASS", "Glass"),
    BORDER("BORDER", "Frame"),
    CINEMA("CINEMA", "Cinema");

    companion object {
        fun fromKey(raw: String): OverlayStyle =
            entries.firstOrNull { it.key == raw } ?: GLASS
    }
}

enum class TextAlignPreset(val key: String, val label: String, val align: TextAlign) {
    START("START", "Left", TextAlign.Start),
    CENTER("CENTER", "Center", TextAlign.Center),
    END("END", "Right", TextAlign.End);

    companion object {
        fun fromKey(raw: String): TextAlignPreset =
            entries.firstOrNull { it.key == raw } ?: CENTER
    }
}

enum class TextPositionPreset(val key: String, val label: String) {
    TOP("TOP", "Top"),
    CENTER("CENTER", "Center"),
    BOTTOM("BOTTOM", "Bottom");

    companion object {
        fun fromKey(raw: String): TextPositionPreset =
            entries.firstOrNull { it.key == raw } ?: CENTER
    }
}

data class BackdropPreset(
    val id: String,
    val label: String,
    val drawableRes: Int? = null,
    val gradientColors: List<Color> = emptyList()
)

object MehfilPresets {
    val backdrops: List<BackdropPreset> = listOf(
        BackdropPreset(
            id = "monsoon",
            label = "बारिश • বৃষ্টি",
            drawableRes = R.drawable.img_backdrop_monsoon
        ),
        BackdropPreset(
            id = "sunset",
            label = "घाट • গোধূলি",
            drawableRes = R.drawable.img_backdrop_sunset
        ),
        BackdropPreset(
            id = "moonlit",
            label = "चाँदनी • জ্যোৎস্না",
            drawableRes = R.drawable.img_backdrop_moonlit
        ),
        BackdropPreset(
            id = "plum",
            label = "शाम • সন্ধ্যা",
            gradientColors = listOf(Color(0xFF1A0F2E), Color(0xFF421C4C), Color(0xFF8B3B5A))
        ),
        BackdropPreset(
            id = "rose",
            label = "गुलाब • গোলাপ",
            gradientColors = listOf(Color(0xFF2C1024), Color(0xFF6B2240), Color(0xFFC05E68))
        ),
        BackdropPreset(
            id = "teal",
            label = "सागर • সাগর",
            gradientColors = listOf(Color(0xFF0A1E28), Color(0xFF14424E), Color(0xFF2C7B7A))
        )
    )

    fun backdropFor(id: String): BackdropPreset =
        backdrops.firstOrNull { it.id == id } ?: backdrops.first()

    val moods: List<Pair<String, String>> = listOf(
        "BARISH" to "बारिश • বৃষ্টি",
        "ISHQ" to "इश्क़ • প্রেম",
        "YAAD" to "याद • স্মৃতি",
        "ZINDAGI" to "ज़िंदगी • জীবন",
        "RAAT" to "रात • রাত্রি"
    )

    val quickReactions: List<String> = listOf(
        "वाह! ✨",
        "ख़ूबसूरत! 🌹",
        "দারুণ! ❤️",
        "অসাধারণ! 🎶"
    )
}

data class LyricTemplate(
    val language: PoetLanguage,
    val contentKind: ContentKind,
    val font: PoetFont,
    val animation: LyricAnimation,
    val moodTag: String,
    val text: String,
    val credit: String
)

object InspirationTemplates {
    val items: List<LyricTemplate> = listOf(
        LyricTemplate(
            language = PoetLanguage.HI,
            contentKind = ContentKind.SHAYARI,
            font = PoetFont.KALAM,
            animation = LyricAnimation.TYPEWRITER,
            moodTag = "BARISH",
            text = "तेरी यादों की बारिश में\nहर शाम भीग जाती है,\nख़ामोशी भी मेरे दिल की\nतेरा नाम गाती है।",
            credit = "मॉनसून शायरी"
        ),
        LyricTemplate(
            language = PoetLanguage.BN,
            contentKind = ContentKind.LYRIC,
            font = PoetFont.GALADA,
            animation = LyricAnimation.FADE_LINES,
            moodTag = "BARISH",
            text = "এই মেঘলা দিনে একলা\nঘরে থাকে না তো মন,\nকাছে যাব কবে পাব\nওগো তোমার নিমন্ত্রণ।",
            credit = "বাংলা গানের লাইন"
        ),
        LyricTemplate(
            language = PoetLanguage.HI,
            contentKind = ContentKind.SHAYARI,
            font = PoetFont.NOTO_SERIF_HI,
            animation = LyricAnimation.FLOAT_GLOW,
            moodTag = "RAAT",
            text = "चाँद भी ठहरकर सुनता है\nउन ख़ामोश लफ़्ज़ों को,\nजो हमने आँखों से कहे\nऔर लबों से छुपा लिए।",
            credit = "चाँदनी नज़्म"
        ),
        LyricTemplate(
            language = PoetLanguage.BN,
            contentKind = ContentKind.SHAYARI,
            font = PoetFont.NOTO_SERIF_BN,
            animation = LyricAnimation.WAVE_RISE,
            moodTag = "ISHQ",
            text = "তোমার চোখে আমার আকাশ,\nতোমার হাসিতে ভোর,\nভালোবাসার সুরে বাঁধা\nএই হৃদয়ের ডোর।",
            credit = "প্রেমের কবিতা"
        ),
        LyricTemplate(
            language = PoetLanguage.HI,
            contentKind = ContentKind.LYRIC,
            font = PoetFont.ROZHA_ONE,
            animation = LyricAnimation.CINEMATIC_ZOOM,
            moodTag = "ZINDAGI",
            text = "हवाओं में घुल जाए\nएक मीठा सा तराना,\nहर धड़कन को मिल जाए\nजीने का नया बहाना।",
            credit = "दिलकश तराना"
        )
    )
}
