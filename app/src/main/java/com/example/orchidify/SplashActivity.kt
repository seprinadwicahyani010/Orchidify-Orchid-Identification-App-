package com.example.orchidify

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.example.orchidify.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        startSmoothProgress()
    }

    private fun startSmoothProgress() {
        val progressAnimator = ObjectAnimator.ofInt(
            binding.splashProgress,
            "progress",
            0, 100
        ).apply {
            duration = 1500
            interpolator = DecelerateInterpolator()
        }

        progressAnimator.start()
        handler.postDelayed({
            startMainActivity()
        }, 1500)
    }

    private fun startMainActivity() {
        Intent(this, MainActivity::class.java).also {
            startActivity(it)
            finish()
        }
    }
}