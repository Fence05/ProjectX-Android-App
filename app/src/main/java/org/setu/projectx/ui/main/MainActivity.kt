package org.setu.projectx.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import org.setu.projectx.AppData
import org.setu.projectx.R
import org.setu.projectx.authentication.LoginActivity
import org.setu.projectx.ui.favorites.FavoritesActivity
import org.setu.projectx.ui.map.MapListActivity
import org.setu.projectx.ui.list.StoreListActivity
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        Timber.plant(Timber.DebugTree())
        AppData.initialize(this)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) {
            v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val storesButton =
            findViewById<Button>(R.id.storesButton)

        val favoritesButton =
            findViewById<Button>(R.id.favoritesButton)

        val mapListButton =
            findViewById<Button>(R.id.mapListButton)

        val logoutButton =
            findViewById<Button>(R.id.logoutButton)

        storesButton.setOnClickListener {
            startActivity(
                Intent(this, StoreListActivity::class.java)
            )
        }

        favoritesButton.setOnClickListener {
            startActivity(
                Intent(this, FavoritesActivity::class.java)
            )
        }

        mapListButton.setOnClickListener {
            startActivity(
                Intent(this, MapListActivity::class.java)
            )
        }

        logoutButton.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }



        val themeToggleButton = findViewById<Button>(R.id.themeToggleButton)
        themeToggleButton.setOnClickListener {
            if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }
    }
}