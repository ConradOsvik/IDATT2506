package dev.conrados.idatt2506.oving2

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.util.Log

class ArithmeticActivity : AppCompatActivity() {

    private val REQ_RANDOM_FIRST = 200
    private val REQ_RANDOM_SECOND = 201

    private var lastUpperLimit: Int = RandomNumberActivity.DEFAULT_UPPER_LIMIT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_arithmetic)
        if (savedInstanceState != null) {
            lastUpperLimit = savedInstanceState.getInt(KEY_LAST_UPPER, lastUpperLimit)
        }
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar?>(R.id.toolbarArithmetic)
        toolbar?.let { setSupportActionBar(it) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_LAST_UPPER, lastUpperLimit)
    }

    fun onClickAdd(v: View?) = checkAnswer { a, b -> a + b }
    fun onClickMultiply(v: View?) = checkAnswer { a, b -> a * b }

    private fun checkAnswer(operation: (Int, Int) -> Int) {
        val n1 = findViewById<TextView>(R.id.tvNumber1).text.toString().toIntOrNull() ?: 0
        val n2 = findViewById<TextView>(R.id.tvNumber2).text.toString().toIntOrNull() ?: 0
        val answerEt = findViewById<EditText>(R.id.etAnswer)
        val answer = answerEt.text.toString().toIntOrNull()
        val expected = operation(n1, n2)
        if (answer == expected) {
            Toast.makeText(this, getString(R.string.riktig), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, getString(R.string.feil_riktig_svar_er) + " " + expected, Toast.LENGTH_SHORT).show()
        }
        refreshNumbers()
    }

    private fun refreshNumbers() {
        val upperEt = findViewById<EditText>(R.id.etUpperLimitArithmetic)
        lastUpperLimit = upperEt.text.toString().toIntOrNull() ?: 10
        startRandomActivity(REQ_RANDOM_FIRST)
    }

    private fun startRandomActivity(requestCode: Int) {
        val intent = Intent(this, RandomNumberActivity::class.java)
        intent.putExtra(RandomNumberActivity.EXTRA_UPPER_LIMIT, lastUpperLimit)
        try {
            startActivityForResult(intent, requestCode)
        } catch (e: Exception) {
            Log.e(TAG, "Failed starting RandomNumberActivity", e)
            Toast.makeText(this, "Feil ved start: ${e.javaClass.simpleName}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data == null) {
            Log.w(TAG, "Result not OK or data null: request=$requestCode result=$resultCode")
            return
        }
        val value = data.getIntExtra(RandomNumberActivity.EXTRA_RANDOM_VALUE, -1)
        if (value < 0) {
            Log.w(TAG, "Got invalid random value -1 for request $requestCode")
            return
        }
        when (requestCode) {
            REQ_RANDOM_FIRST -> {
                findViewById<TextView>(R.id.tvNumber1).text = value.toString()
                startRandomActivity(REQ_RANDOM_SECOND)
            }
            REQ_RANDOM_SECOND -> {
                findViewById<TextView>(R.id.tvNumber2).text = value.toString()
            }
        }
    }

    companion object {
        private const val KEY_LAST_UPPER = "key_last_upper"
        private const val TAG = "ArithmeticActivity"
    }
}
