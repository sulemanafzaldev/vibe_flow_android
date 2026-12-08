package com.bkuc.mykotlin.ui.instagram

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.bkuc.mykotlin.data.model.VibeVideo
import com.bkuc.mykotlin.data.repository.VideoRepository
import com.bkuc.mykotlin.ui.common.VideoActionsViewModel

class InstagramViewModel : VideoActionsViewModel() {
    private val _videos = MutableLiveData(VideoRepository.instagramVideos())
    val videos: LiveData<List<VibeVideo>> = _videos
}
