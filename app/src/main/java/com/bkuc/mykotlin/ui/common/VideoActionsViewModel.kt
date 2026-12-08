package com.bkuc.mykotlin.ui.common

import androidx.lifecycle.ViewModel
import com.bkuc.mykotlin.data.repository.SavedVideosRepository

abstract class VideoActionsViewModel : ViewModel() {
    fun isSaved(videoId: Int): Boolean = SavedVideosRepository.isSaved(videoId.toLong())

    fun toggleSaved(videoId: Int): Boolean = SavedVideosRepository.toggle(videoId.toLong())
}
