package com.academia.oscarapp.ui

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.academia.oscarapp.R

open class BaseActivity : AppCompatActivity() {

    protected fun setupToolbarAndInsets(
        showBackButton: Boolean = false,
        title: String? = null
    ) {
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        if (title != null) {
            supportActionBar?.title = title
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(showBackButton)

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        val rootView: View = findViewById(R.id.rootLayout)
        val toolbarContainer: View = findViewById(R.id.toolbarContainer)

        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, windowInsets ->
            val systemBars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime())
            val bottomInset = maxOf(systemBars.bottom, ime.bottom)

            toolbarContainer.setPadding(
                toolbarContainer.paddingLeft,
                systemBars.top,
                toolbarContainer.paddingRight,
                toolbarContainer.paddingBottom
            )

            view.setPadding(
                systemBars.left,
                0,
                systemBars.right,
                bottomInset
            )

            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(rootView)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
