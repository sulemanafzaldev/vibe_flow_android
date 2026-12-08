package com.bkuc.mykotlin.data.model

data class ShortVideo(
    val id: Long,
    val videoId: String,
    val title: String,
    val description: String,
    val thumbnail: String,
    val publishedAt: String,
    val sourceUrl: String,
    val watchUrl: String,
    val sourceName: String,
    val sourceImageUrl: String,
    val country: String,
    val commentsCount: Long,
    val likesCount: Long,
    val isLiked: Boolean,
    val isSaved: Boolean = false,
    val isFollowing: Boolean = false
)

data class ShortsPage(
    val videos: List<ShortVideo>,
    val currentPage: Int,
    val hasNext: Boolean
)

data class TikTokUiState(
    val videos: List<ShortVideo> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val hasNext: Boolean = true
)
