package com.bkuc.mykotlin.ui.main

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bkuc.mykotlin.R
import com.bkuc.mykotlin.databinding.ActivityMainBinding
import com.bkuc.mykotlin.databinding.BottomSheetSupportBinding
import com.bkuc.mykotlin.ui.home.HomeFragment
import com.bkuc.mykotlin.ui.instagram.InstagramFragment
import com.bkuc.mykotlin.ui.tiktok.TikTokFragment
import com.bkuc.mykotlin.ui.youtube.YouTubeFragment
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private var immersiveMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = getColor(R.color.vibe_background)
        window.navigationBarColor = getColor(R.color.vibe_background)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            if (immersiveMode) view.setPadding(0, 0, 0, 0)
            else view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        viewModel.selectTab(tabForNavigationId(savedInstanceState?.getInt(STATE_SELECTED_TAB) ?: R.id.nav_home))
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            viewModel.selectTab(tabForNavigationId(item.itemId))
            true
        }
        binding.bottomNavigation.setOnItemReselectedListener { }
        viewModel.selectedTab.observe(this) { tab ->
            val navigationId = navigationIdForTab(tab)
            if (binding.bottomNavigation.selectedItemId != navigationId) {
                binding.bottomNavigation.selectedItemId = navigationId
            }
            showTab(tab)
        }
        viewModel.supportReply.observe(this) { reply ->
            if (reply != null) {
                Toast.makeText(this, reply, Toast.LENGTH_LONG).show()
                viewModel.clearSupportReply()
            }
        }

        binding.actionSearch.setOnClickListener {
            viewModel.askSupport("search")
        }
        binding.actionNotifications.setOnClickListener {
            Toast.makeText(this, "You're all caught up", Toast.LENGTH_SHORT).show()
        }
        binding.actionSupport.setOnClickListener { showSupportSheet() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (viewModel.selectedTab.value == MainTab.TIKTOK) {
                    viewModel.selectTab(MainTab.HOME)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_SELECTED_TAB, navigationIdForTab(viewModel.selectedTab.value ?: MainTab.HOME))
        super.onSaveInstanceState(outState)
    }

    private fun showTab(tab: MainTab) {
        immersiveMode = tab == MainTab.TIKTOK
        binding.mainToolbar.visibility = if (immersiveMode) View.GONE else View.VISIBLE
        binding.bottomNavigation.visibility = if (immersiveMode) View.GONE else View.VISIBLE
        val insetsController = WindowInsetsControllerCompat(window, binding.mainRoot)
        if (immersiveMode) {
            binding.mainRoot.setPadding(0, 0, 0, 0)
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
            ViewCompat.requestApplyInsets(binding.mainRoot)
        }

        val tag = when (tab) {
            MainTab.HOME -> HomeFragment.TAG
            MainTab.TIKTOK -> TikTokFragment.TAG
            MainTab.INSTAGRAM -> InstagramFragment.TAG
            MainTab.YOUTUBE -> YouTubeFragment.TAG
        }
        val transaction = supportFragmentManager.beginTransaction().setReorderingAllowed(true)
        supportFragmentManager.fragments.forEach { transaction.hide(it) }
        val existing = supportFragmentManager.findFragmentByTag(tag)
        if (existing != null) {
            transaction.show(existing)
        } else {
            val newFragment = when (tab) {
                MainTab.HOME -> HomeFragment()
                MainTab.TIKTOK -> TikTokFragment()
                MainTab.INSTAGRAM -> InstagramFragment()
                MainTab.YOUTUBE -> YouTubeFragment()
            }
            transaction.add(R.id.fragment_container, newFragment, tag)
        }
        transaction.commit()
    }

    private fun tabForNavigationId(id: Int): MainTab = when (id) {
        R.id.nav_tiktok -> MainTab.TIKTOK
        R.id.nav_instagram -> MainTab.INSTAGRAM
        R.id.nav_youtube -> MainTab.YOUTUBE
        else -> MainTab.HOME
    }

    private fun navigationIdForTab(tab: MainTab): Int = when (tab) {
        MainTab.HOME -> R.id.nav_home
        MainTab.TIKTOK -> R.id.nav_tiktok
        MainTab.INSTAGRAM -> R.id.nav_instagram
        MainTab.YOUTUBE -> R.id.nav_youtube
    }

    private fun showSupportSheet() {
        val dialog = BottomSheetDialog(this)
        val sheetBinding = BottomSheetSupportBinding.inflate(layoutInflater)
        sheetBinding.supportSend.setOnClickListener {
            viewModel.askSupport(sheetBinding.supportQuestion.text.toString())
            dialog.dismiss()
        }
        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    companion object {
        private const val STATE_SELECTED_TAB = "selected_bottom_tab"
    }
}
