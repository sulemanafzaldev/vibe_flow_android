package com.bkuc.mykotlin

data class VibeVideo(
    val id: Int,
    val title: String,
    val creator: String,
    val handle: String,
    val platform: String,
    val views: String,
    val age: String,
    val duration: String,
    val category: String,
    val artworkRes: Int,
    val artworkCaption: String,
    val portrait: Boolean = false
)

object VideoCatalog {
    val categories = listOf("All", "Trending", "Popular", "Music", "Gaming", "Comedy", "Technology", "Sports")
    val savedIds = mutableSetOf(2, 4)

    val videos = listOf(
        VibeVideo(1, "10 Amazing Places You Need to Visit", "Travel World", "@travelworld", "YouTube", "2.4M views", "2 hours ago", "12:48", "Trending", R.drawable.bg_art_travel, "THE WORLD IS WAITING"),
        VibeVideo(2, "How AI Is Changing the Future of Mobile Apps", "Tech Daily", "@techdaily", "YouTube", "1.2M views", "3 days ago", "08:24", "Technology", R.drawable.bg_art_tech, "AI × MOBILE"),
        VibeVideo(3, "Golden Hour Sessions: Live From The Coast", "Mira Sound", "@mirasound", "Instagram", "842K views", "Yesterday", "03:16", "Music", R.drawable.bg_art_music, "LIVE FROM THE COAST", true),
        VibeVideo(4, "A quiet corner of the Mediterranean", "Maya Roams", "@mayaroams", "TikTok", "3.8M views", "5 hours ago", "00:42", "Popular", R.drawable.bg_art_coast, "FIND YOUR BLUE", true),
        VibeVideo(5, "One move, three different rhythms", "Noah Moves", "@noahmoves", "Instagram", "986K views", "8 hours ago", "00:31", "Trending", R.drawable.bg_art_dance, "MOVE WITH THE MUSIC", true),
        VibeVideo(6, "The pocket studio setup I actually use", "Mira Sound", "@mirasound", "TikTok", "654K views", "1 day ago", "00:56", "Music", R.drawable.bg_art_studio, "MAKE MUSIC ANYWHERE", true)
    )
}
