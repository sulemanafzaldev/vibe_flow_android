package com.bkuc.mykotlin.ui.youtube

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.bkuc.mykotlin.data.model.VibeVideo
import com.bkuc.mykotlin.data.repository.VideoRepository
import com.bkuc.mykotlin.ui.common.VideoActionsViewModel

data class YouTubeUiState(
    val categories: List<String>,
    val selectedCategory: String,
    val videos: List<VibeVideo>
)

class YouTubeViewModel : VideoActionsViewModel() {
    private val repository = VideoRepository
    private var selectedCategory = "All"
    private val _uiState = MutableLiveData(createState())
    val uiState: LiveData<YouTubeUiState> = _uiState

    fun selectCategory(category: String) {
        if (category !in repository.youtubeCategories() || category == selectedCategory) return
        selectedCategory = category
        _uiState.value = createState()
    }

    private fun createState() = YouTubeUiState(
        categories = repository.youtubeCategories(),
        selectedCategory = selectedCategory,
        videos = repository.youtubeVideos(selectedCategory)
    )
}
