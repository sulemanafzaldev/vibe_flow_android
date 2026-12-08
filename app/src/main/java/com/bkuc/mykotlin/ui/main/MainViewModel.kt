package com.bkuc.mykotlin.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bkuc.mykotlin.data.repository.SupportRepository

enum class MainTab { HOME, TIKTOK, INSTAGRAM, YOUTUBE }

class MainViewModel : ViewModel() {
    private val supportRepository = SupportRepository()
    private val _selectedTab = MutableLiveData(MainTab.HOME)
    val selectedTab: LiveData<MainTab> = _selectedTab

    private val _supportReply = MutableLiveData<String?>()
    val supportReply: LiveData<String?> = _supportReply

    fun selectTab(tab: MainTab) {
        if (_selectedTab.value != tab) _selectedTab.value = tab
    }

    fun askSupport(question: String) {
        _supportReply.value = supportRepository.answer(question)
    }

    fun clearSupportReply() {
        _supportReply.value = null
    }
}
