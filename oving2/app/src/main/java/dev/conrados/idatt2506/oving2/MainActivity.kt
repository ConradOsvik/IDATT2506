package dev.conrados.idatt2506.oving2

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class MainActivity : AppCompatActivity() {
    private val REQ_RANDOM_MAIN = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<Toolbar?>(R.id.toolbar)?.let { setSupportActionBar(it) }
    }

    fun onClickGetRandom(v: View?) {
        val upperInput = findViewById<EditText>(R.id.etUpperLimitMain)
        val upper = upperInput.text.toString().toIntOrNull() ?: RandomNumberActivity.DEFAULT_UPPER_LIMIT
        val intent = Intent(this, RandomNumberActivity::class.java)
        intent.putExtra(RandomNumberActivity.EXTRA_UPPER_LIMIT, upper)
        try {
            startActivityForResult(intent, REQ_RANDOM_MAIN)
        } catch (e: Exception) {
            Toast.makeText(this, "Kunne ikke starte RandomNumberActivity: ${e.javaClass.simpleName}", Toast.LENGTH_SHORT).show()
        }
    }

    fun onClickOpenArithmetic(v: View?) {
        startActivity(Intent(this, ArithmeticActivity::class.java))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data == null) return
        if (requestCode == REQ_RANDOM_MAIN) {
            val value = data.getIntExtra(RandomNumberActivity.EXTRA_RANDOM_VALUE, -1)
            val tv = findViewById<TextView>(R.id.tvResult)
            if (value >= 0) {
                tv.text = getString(R.string.random_result_formatted, value)
            }
        }
    }
}