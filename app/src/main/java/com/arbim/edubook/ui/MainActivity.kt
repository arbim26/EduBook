package com.arbim.edubook.ui

import android.graphics.Color
import android.os.Bundle
import android.view.animation.AccelerateInterpolator
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.arbim.edubook.R
import com.arbim.edubook.databinding.ActivityMainBinding
import com.arbim.edubook.ui.explore.ExploreFragment
import com.arbim.edubook.ui.saved.SavedBooksFragment
import com.arbim.edubook.ui.viewmodel.BookViewModel
import com.arbim.edubook.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: BookViewModel by viewModels { ViewModelFactory(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen() // harus sebelum super.onCreate()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animasi keluar: fade out + scale down
        splashScreen.setOnExitAnimationListener { provider ->
            runCatching { provider.iconView }.getOrNull()?.animate()
                ?.scaleX(0.4f)?.scaleY(0.4f)?.setDuration(400L)?.start()
            provider.view.animate()
                .alpha(0f)
                .setDuration(450L)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction { provider.remove() }
                .start()
        }

        // Android 15 edge-to-edge: jangan tertutup status bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.updatePadding(left = bars.left, right = bars.right)
            binding.toolbar.updatePadding(top = bars.top)
            insets
        }

        setupNavigation(savedInstanceState == null)
        observeBadge()
    }

    private fun setupNavigation(firstLaunch: Boolean) {
        if (firstLaunch) {
            val explore = ExploreFragment()
            val saved = SavedBooksFragment()
            supportFragmentManager.commit {
                add(R.id.fragmentContainer, explore, TAG_EXPLORE)
                add(R.id.fragmentContainer, saved, TAG_SAVED)
                hide(saved)
            }
            supportFragmentManager.executePendingTransactions()
        }
        binding.bottomNav.setOnItemSelectedListener { item ->
            val explore = supportFragmentManager.findFragmentByTag(TAG_EXPLORE)!!
            val saved = supportFragmentManager.findFragmentByTag(TAG_SAVED)!!
            val showSaved = item.itemId == R.id.nav_saved
            supportFragmentManager.commit {
                show(if (showSaved) saved else explore)
                hide(if (showSaved) explore else saved)
            }
            true
        }
    }

    private fun observeBadge() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.savedBooks.collect { books ->
                    if (books.isEmpty()) binding.bottomNav.removeBadge(R.id.nav_saved)
                    else binding.bottomNav.getOrCreateBadge(R.id.nav_saved).number = books.size
                }
            }
        }
    }

    private companion object {
        const val TAG_EXPLORE = "explore"
        const val TAG_SAVED = "saved"
    }
}
