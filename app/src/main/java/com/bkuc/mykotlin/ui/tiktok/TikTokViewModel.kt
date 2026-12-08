package com.bkuc.mykotlin.ui.tiktok

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bkuc.mykotlin.data.model.ShortVideo
import com.bkuc.mykotlin.data.model.TikTokUiState
import com.bkuc.mykotlin.data.repository.SavedVideosRepository
import com.bkuc.mykotlin.data.repository.ShortsRepository
import java.util.concurrent.Executors

class TikTokViewModel : ViewModel() {
    private val repository = ShortsRepository()
    private val requestExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _uiState = MutableLiveData(TikTokUiState())
    val uiState: LiveData<TikTokUiState> = _uiState

    private var nextPage = 1
    private var requestInProgress = false

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        val current = _uiState.value ?: TikTokUiState()
        if (requestInProgress || !current.hasNext) return

        requestInProgress = true
        _uiState.value = current.copy(
            isInitialLoading = current.videos.isEmpty(),
            isLoadingMore = current.videos.isNotEmpty(),
            error = null
        )
        val pageToLoad = nextPage
        requestExecutor.execute {
            try {
                val page = repository.fetchShorts(pageToLoad)
                mainHandler.post {
                    val latest = _uiState.value ?: TikTokUiState()
                    val knownIds = latest.videos.mapTo(mutableSetOf()) { it.id }
                    val newVideos = page.videos
                        .filter { knownIds.add(it.id) }
                        .map { it.copy(isSaved = SavedVideosRepository.isSaved(it.id)) }
                    _uiState.value = latest.copy(
                        videos = latest.videos + newVideos,
                        isInitialLoading = false,
                        isLoadingMore = false,
                        error = null,
                        hasNext = page.hasNext
                    )
                    nextPage = page.currentPage + 1
                    requestInProgress = false
                }
            } catch (error: Exception) {
                mainHandler.post {
                    val latest = _uiState.value ?: TikTokUiState()
                    _uiState.value = latest.copy(
                        isInitialLoading = false,
                        isLoadingMore = false,
                        error = error.message ?: "Could not load shorts. Check your connection and retry."
                    )
                    requestInProgress = false
                }
            }
        }
    }

    fun retry() {
        if (_uiState.value?.error != null) loadNextPage()
    }

    fun toggleLike(videoId: Long) = updateVideo(videoId) { video ->
        val liked = !video.isLiked
        video.copy(isLiked = liked, likesCount = (video.likesCount + if (liked) 1 else -1).coerceAtLeast(0))
    }

    fun toggleSaved(videoId: Long) {
        val saved = SavedVideosRepository.toggle(videoId)
        updateVideo(videoId) { it.copy(isSaved = saved) }
    }

    fun toggleFollow(videoId: Long) = updateVideo(videoId) { it.copy(isFollowing = !it.isFollowing) }

    private fun updateVideo(videoId: Long, update: (ShortVideo) -> ShortVideo) {
        val current = _uiState.value ?: return
        _uiState.value = current.copy(videos = current.videos.map { if (it.id == videoId) update(it) else it })
    }

    override fun onCleared() {
        requestExecutor.shutdownNow()
        super.onCleared()
    }
}
