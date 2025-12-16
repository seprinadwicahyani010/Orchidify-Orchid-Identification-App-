package com.example.orchidify

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.orchidify.databinding.ActivityMainBinding
import com.example.orchidify.ui.AboutActivity
import com.example.orchidify.ui.FlowersFragment
import com.example.orchidify.ui.HomeFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.apply {
            statusBarColor = getColor(R.color.primary_color)
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HomeFragment())
                .commit()
        }
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            title = getString(R.string.app_name)
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        binding.bottomBar.onItemSelected = { position ->
            val fragment = when (position) {
                0 -> HomeFragment()
                1 -> FlowersFragment()
                else -> HomeFragment()
            }

            supportFragmentManager.beginTransaction()
                .setCustomAnimations(
                    me.ibrahimsn.lib.R.animator.nav_default_pop_enter_anim,
                    me.ibrahimsn.lib.R.animator.nav_default_pop_exit_anim
                )
                .replace(R.id.fragmentContainer, fragment)
                .commit()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.top_app_bar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                val intent = Intent(this, AboutActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
