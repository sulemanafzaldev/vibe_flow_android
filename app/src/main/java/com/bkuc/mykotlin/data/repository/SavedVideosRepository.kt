package com.bkuc.mykotlin.data.repository

object SavedVideosRepository {
    private val savedIds = mutableSetOf(2L, 4L)

    @Synchronized
    fun isSaved(videoId: Long): Boolean = videoId in savedIds

    @Synchronized
    fun toggle(videoId: Long): Boolean {
        if (!savedIds.add(videoId)) savedIds.remove(videoId)
        return videoId in savedIds
    }
}
