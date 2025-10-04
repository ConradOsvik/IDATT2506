package dev.conrados.idatt2506.oving2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RandomNumberActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val rawUpper = intent?.getIntExtra(EXTRA_UPPER_LIMIT, DEFAULT_UPPER_LIMIT) ?: DEFAULT_UPPER_LIMIT
            val upper = if (rawUpper < 0) 0 else rawUpper
            val value = (0..upper).random()

            // Toast.makeText(this, "Tilfeldig tall: $value (0..$upper)", Toast.LENGTH_SHORT).show()

            val resultIntent = Intent().putExtra(EXTRA_RANDOM_VALUE, value)
            setResult(RESULT_OK, resultIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Feil under generering av tilfeldig tall", e)
            setResult(RESULT_CANCELED)
        } finally {
            finish()
        }
    }

    companion object {
        const val EXTRA_UPPER_LIMIT = "upper_limit"
        const val EXTRA_RANDOM_VALUE = "random_value"
        const val DEFAULT_UPPER_LIMIT = 100
        const val ACTION_RANDOM_NUMBER = "dev.conrados.idatt2506.oving2.action.RANDOM_NUMBER"
        private const val TAG = "RandomNumberActivity"
    }
}
