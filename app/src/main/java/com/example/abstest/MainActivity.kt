package com.example.abstest

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ScrollView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sqrt
import kotlin.system.measureTimeMillis

class MainActivity : AppCompatActivity() {

  enum class AbsImplementation(val displayName: String) {
    KOTLIN_MATH("kotlin.math.abs"),
    JAVA_MATH("Math.abs"),
    DOUBLE_BITS("Double.fromBits"),
    SQRT("sqrt(d*d)"),
    IF_ELSE("if (d < 0) -d else d")
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    val textView = findViewById<TextView>(R.id.textView)
    val scrollView = findViewById<ScrollView>(R.id.scrollView)
    textView.text = "Preparing benchmarks..."

    lifecycleScope.launch {
      textView.text = ""
      val results = mutableListOf<String>()
      val warmUpIterations = 100_000
      val measurementIterations = 100_000_000

      for (implementation in AbsImplementation.values()) {
        val name = implementation.displayName
        // Update UI for warm-up
        withContext(Dispatchers.Main) {
          textView.append("Warming up: $name...\n")
          scrollView.post { scrollView.fullScroll(View.FOCUS_DOWN) }
        }

        // Run warm-up
        val lastWarmUpValue = withContext(Dispatchers.Default) {
          runCalculationLoop(warmUpIterations, implementation)
        }
        Log.d("AbsTest", "Warm-up for $name complete. Last value: $lastWarmUpValue")

        // Update UI for measurement
        withContext(Dispatchers.Main) {
          textView.append("Calculating: $name...\n")
          scrollView.post { scrollView.fullScroll(View.FOCUS_DOWN) }
        }

        // Run measurement
        var lastValue = 0.0
        val totalTimeMillis = measureTimeMillis {
          lastValue = withContext(Dispatchers.Default) {
            runCalculationLoop(measurementIterations, implementation)
          }
        }
        Log.d("AbsTest", "Calculation for $name complete. Last value: $lastValue")

        val timeNanos = (totalTimeMillis * 1_000_000.0) / measurementIterations
        results.add("$name: %.3f ns".format(timeNanos))
        
        withContext(Dispatchers.Main) {
            textView.append("Result: %.4f ns\n\n".format(timeNanos))
            scrollView.post { scrollView.fullScroll(View.FOCUS_DOWN) }
        }
      }

      // Display final results
      withContext(Dispatchers.Main) {
        textView.append("\n--- Benchmark Complete ---\n")
        textView.append(results.joinToString("\n"))
        scrollView.post { scrollView.fullScroll(View.FOCUS_DOWN) }
      }
    }
  }

  @Suppress("NOTHING_TO_INLINE")
  private inline fun runCalculationLoop(iterations: Int, implementation: AbsImplementation): Double {
    var value = 0.0
    var i = 0
    while (i < iterations) {
      val d = -value + 0.1
      value = when (implementation) {
        AbsImplementation.KOTLIN_MATH -> kotlin.math.abs(d)
        AbsImplementation.JAVA_MATH -> Math.abs(d)
        AbsImplementation.DOUBLE_BITS -> Double.fromBits(d.toRawBits() and 0x7FFFFFFFFFFFFFFFL)
        AbsImplementation.SQRT -> sqrt(d * d)
        AbsImplementation.IF_ELSE -> if (d < 0) -d else d
      }
      i++
    }
    return value
  }
}