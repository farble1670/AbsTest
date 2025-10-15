package com.example.abstest

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.system.measureTimeMillis

class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    val textView = findViewById<TextView>(R.id.textView)

    lifecycleScope.launch {
      val warmUpIterations = 100_000
      textView.text = "Warming up...\n($warmUpIterations iterations)"

      val lastWarmUpValue = withContext(Dispatchers.Default) {
        absLoop(warmUpIterations)
      }
      Log.d("AbsTest", "Warm-up complete. Last value: $lastWarmUpValue")

      val measurementIterations = 100_000_000
      textView.text = "Calculating...\n($measurementIterations iterations)"

      val totalTimeMillis = measureTimeMillis {
        withContext(Dispatchers.Default) {
          absLoop(measurementIterations)
        }
      }

      val timeNanos = (totalTimeMillis * 1_000_000.0) / measurementIterations
      textView.text =
          "Time per call: %.3f ns\n($measurementIterations iterations)".format(timeNanos)
    }
  }

  private fun absLoop(iterations: Int): Double {
    var value = 0.0
    var i = 0
    while (i < iterations) {
      value = abs(-value + 0.1)
      i++
    }
    return value
  }
}
