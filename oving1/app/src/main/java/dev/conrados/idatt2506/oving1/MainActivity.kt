package dev.conrados.idatt2506.oving1

import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar

class MainActivity : AppCompatActivity() {
    companion object {
        private const val TAG = "IDATT2506"
        private const val FIRST_NAME = "Conrad"
        private const val LAST_NAME = "Osvik"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar: MaterialToolbar = findViewById(R.id.topAppBar)
        setSupportActionBar(toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        menu.add(FIRST_NAME)
        menu.add(LAST_NAME)
        Log.d(TAG, "Meny laget (options menu created)")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val title = item.title?.toString() ?: return super.onOptionsItemSelected(item)
        when (title) {
            FIRST_NAME -> {
                Log.w(TAG, "$FIRST_NAME ble trykket")
                return true
            }
            LAST_NAME -> {
                Log.e(TAG, "$LAST_NAME ble trykket")
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}