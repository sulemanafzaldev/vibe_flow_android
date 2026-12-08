package com.bkuc.mykotlin.data.repository

import com.bkuc.mykotlin.data.model.VibeVideo

object VideoRepository {
    private val homeCategoryList = listOf("All", "Trending", "Popular", "Music", "Gaming", "Comedy", "Technology", "Sports")
    private val youtubeCategoryList = listOf("All", "Trending", "Technology", "Music")
    private val videos = listOf(
        VibeVideo(1, "10 Amazing Places You Need to Visit", "Travel World", "@travelworld", "YouTube", "2.4M views", "2 hours ago", "12:48", "Trending", "travel", "THE WORLD IS WAITING"),
        VibeVideo(2, "How AI Is Changing the Future of Mobile Apps", "Tech Daily", "@techdaily", "YouTube", "1.2M views", "3 days ago", "08:24", "Technology", "tech", "AI × MOBILE"),
        VibeVideo(3, "Golden Hour Sessions: Live From The Coast", "Mira Sound", "@mirasound", "Instagram", "842K views", "Yesterday", "03:16", "Music", "music", "LIVE FROM THE COAST", true),
        VibeVideo(4, "A quiet corner of the Mediterranean", "Maya Roams", "@mayaroams", "TikTok", "3.8M views", "5 hours ago", "00:42", "Popular", "coast", "FIND YOUR BLUE", true),
        VibeVideo(5, "One move, three different rhythms", "Noah Moves", "@noahmoves", "Instagram", "986K views", "8 hours ago", "00:31", "Trending", "dance", "MOVE WITH THE MUSIC", true),
        VibeVideo(6, "The pocket studio setup I actually use", "Mira Sound", "@mirasound", "TikTok", "654K views", "1 day ago", "00:56", "Music", "studio", "MAKE MUSIC ANYWHERE", true)
    )

    fun homeCategories(): List<String> = homeCategoryList

    fun youtubeCategories(): List<String> = youtubeCategoryList

    fun homeVideos(category: String): List<VibeVideo> = if (category == "All") {
        videos.take(5)
    } else {
        videos.filter { it.category.equals(category, ignoreCase = true) }
    }

    fun instagramVideos(): List<VibeVideo> =
        videos.filter { it.platform == "Instagram" || it.portrait }

    fun youtubeVideos(category: String): List<VibeVideo> = videos
        .filter { it.platform == "YouTube" }
        .filter { category == "All" || it.category.equals(category, ignoreCase = true) }
}
