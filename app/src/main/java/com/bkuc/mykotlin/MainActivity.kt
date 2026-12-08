package com.bkuc.mykotlin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import com.bkuc.mykotlin.databinding.ActivityMainBinding
import com.bkuc.mykotlin.databinding.BottomSheetSupportBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var mainRoot: View
    private lateinit var mainToolbar: View
    private var selectedNavigationId = R.id.nav_home
    private var immersiveMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = getColor(R.color.vibe_background)
        window.navigationBarColor = getColor(R.color.vibe_background)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mainRoot = binding.mainRoot
        mainToolbar = binding.mainToolbar
        ViewCompat.setOnApplyWindowInsetsListener(mainRoot) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            if (immersiveMode) view.setPadding(0, 0, 0, 0)
            else view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        bottomNavigation = binding.bottomNavigation
        selectedNavigationId = savedInstanceState?.getInt(STATE_SELECTED_TAB) ?: R.id.nav_home
        bottomNavigation.selectedItemId = selectedNavigationId
        showFragment(selectedNavigationId)
        bottomNavigation.setOnItemSelectedListener { item ->
            selectedNavigationId = item.itemId
            showFragment(item.itemId)
            true
        }
        bottomNavigation.setOnItemReselectedListener { }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (selectedNavigationId == R.id.nav_tiktok) {
                    bottomNavigation.selectedItemId = R.id.nav_home
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        binding.actionSearch.setOnClickListener {
            Toast.makeText(this, "Search is coming next", Toast.LENGTH_SHORT).show()
        }
        binding.actionNotifications.setOnClickListener {
            Toast.makeText(this, "You're all caught up", Toast.LENGTH_SHORT).show()
        }
        binding.actionSupport.setOnClickListener { showSupportSheet() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_SELECTED_TAB, selectedNavigationId)
        super.onSaveInstanceState(outState)
    }

    private fun showFragment(itemId: Int) {
        immersiveMode = itemId == R.id.nav_tiktok
        mainToolbar.visibility = if (immersiveMode) View.GONE else View.VISIBLE
        bottomNavigation.visibility = if (immersiveMode) View.GONE else View.VISIBLE
        val insetsController = WindowInsetsControllerCompat(window, mainRoot)
        if (immersiveMode) {
            mainRoot.setPadding(0, 0, 0, 0)
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
            ViewCompat.requestApplyInsets(mainRoot)
        }
        val tag = when (itemId) {
            R.id.nav_tiktok -> TikTokFragment.TAG
            R.id.nav_instagram -> InstagramFragment.TAG
            R.id.nav_youtube -> YouTubeFragment.TAG
            else -> HomeFragment.TAG
        }
        val transaction = supportFragmentManager.beginTransaction().setReorderingAllowed(true)
        supportFragmentManager.fragments.forEach { transaction.hide(it) }
        val existing = supportFragmentManager.findFragmentByTag(tag)
        if (existing != null) {
            transaction.show(existing)
        } else {
            transaction.add(R.id.fragment_container, createFragment(itemId), tag)
        }
        transaction.commit()
    }

    private fun createFragment(itemId: Int): Fragment = when (itemId) {
        R.id.nav_tiktok -> TikTokFragment()
        R.id.nav_instagram -> InstagramFragment()
        R.id.nav_youtube -> YouTubeFragment()
        else -> HomeFragment()
    }

    private fun showSupportSheet() {
        val dialog = BottomSheetDialog(this)
        val sheetBinding = BottomSheetSupportBinding.inflate(layoutInflater)
        sheetBinding.supportSend.setOnClickListener {
            val question = sheetBinding.supportQuestion.text.toString()
            val reply = when {
                question.contains("save", true) -> "Tap the three-dot button on a video, then choose Save video."
                question.contains("find", true) || question.contains("search", true) -> "Search is planned for the next screen update."
                else -> "VibeFlow AI support is a UI demo for now; connect an AI service to enable live answers."
            }
            Toast.makeText(this, reply, Toast.LENGTH_LONG).show()
            dialog.dismiss()
        }
        dialog.setContentView(sheetBinding.root)
        dialog.show()
    }

    companion object {
        private const val STATE_SELECTED_TAB = "selected_bottom_tab"
    }
}
