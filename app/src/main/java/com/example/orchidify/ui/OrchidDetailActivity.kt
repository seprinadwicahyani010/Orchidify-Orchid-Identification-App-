package com.example.orchidify.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.orchidify.R
import com.example.orchidify.data.Orchid
import com.example.orchidify.databinding.ActivityOrchidDetailBinding
import com.google.android.material.snackbar.Snackbar

class OrchidDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrchidDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrchidDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        setupToolbar()
        loadOrchidData()
    }

    private fun setupStatusBar() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary_color)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
        }
    }

    private fun setupToolbar() {
        binding.toolbar.apply {
            setNavigationOnClickListener { onBackPressed() }
        }
    }

    private fun loadOrchidData() {
        val orchid = when {
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU -> {
                intent.getParcelableExtra("ORCHID_DATA", Orchid::class.java)
            }
            else -> {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("ORCHID_DATA")
            }
        }

        orchid?.let { displayOrchidDetails(it) } ?: showError()
    }

    private fun displayOrchidDetails(orchid: Orchid) {
        binding.apply {
            try {
                ivOrchidDetail.setImageResource(orchid.imageUrl)
            } catch (e: Exception) {
            }

            tvOrchidName.text = orchid.name
            tvOrchidDescription.text = orchid.description
            tvOrchidcharacter.text = orchid.karakteristik
        }
    }

    private fun showError() {
        Snackbar.make(
            binding.root,
            getString(R.string.error_loading_orchid),
            Snackbar.LENGTH_LONG
        ).show()
        finish()
    }

    companion object {
        const val EXTRA_ORCHID_DATA = "ORCHID_DATA"
    }
}