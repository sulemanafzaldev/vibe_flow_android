package com.bkuc.mykotlin.data.model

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
    val artworkKey: String,
    val artworkCaption: String,
    val portrait: Boolean = false,
    val playbackUrl: String? = null
)
