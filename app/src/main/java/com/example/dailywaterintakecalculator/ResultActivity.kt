package com.example.dailywaterintakecalculator

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import java.text.NumberFormat
import java.util.Locale

/** Screen 4 - shows the submitted details, daily water estimate and hydration tips. */
class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)
        applyWindowInsets()

        val name = intent.getStringExtra(Constants.EXTRA_NAME).orEmpty().ifBlank { "—" }
        val age = intent.getIntExtra(Constants.EXTRA_AGE, -1)
        val weightKg = intent.getDoubleExtra(Constants.EXTRA_WEIGHT, 0.0)
        val activityLevel = intent.getStringExtra(Constants.EXTRA_ACTIVITY_LEVEL).orEmpty().ifBlank { "—" }

        val waterIntakeMl = (weightKg * MILLILITRES_PER_KG).toInt()
        val waterIntakeLitres = waterIntakeMl / MILLILITRES_PER_LITRE
        val litres = String.format(Locale.getDefault(), "%.2f", waterIntakeLitres)
        val groupedMl = NumberFormat.getIntegerInstance().format(waterIntakeMl)
        val weightText = if (weightKg % 1.0 == 0.0) {
            weightKg.toInt().toString()
        } else {
            String.format(Locale.getDefault(), "%.1f", weightKg)
        }

        findViewById<TextView>(R.id.tvResultName).text = "${getString(R.string.result_detail_name)}   :   $name"
        findViewById<TextView>(R.id.tvResultAge).text =
            "${getString(R.string.result_detail_age)}   :   ${if (age > 0) "$age years" else "—"}"
        findViewById<TextView>(R.id.tvResultWeight).text =
            "${getString(R.string.result_detail_weight)}   :   $weightText kg"
        findViewById<TextView>(R.id.tvResultActivity).text =
            "${getString(R.string.result_detail_activity)}   :   $activityLevel"
        findViewById<TextView>(R.id.tvWaterMl).text = "$groupedMl ml"
        findViewById<TextView>(R.id.tvWaterLitres).text = "(≈ $litres litres) per day"
        findViewById<TextView>(R.id.tvHydrationOne).text =
            getString(R.string.result_tip_drink, litres)
        findViewById<TextView>(R.id.tvHydrationTwo).text = getString(R.string.result_tip_spread)
        findViewById<TextView>(R.id.tvHydrationThree).text = getString(R.string.result_tip_weather)

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnLogoutResult).setOnClickListener { logout() }
    }

    /** Extends the result screen behind the status and navigation bars while keeping controls clear. */
    private fun applyWindowInsets() {
        val toolbar = findViewById<TextView>(R.id.resultToolbar)
        val scroll = findViewById<android.view.View>(R.id.resultScroll)
        val actions = findViewById<android.view.View>(R.id.resultActions)
        val toolbarTop = toolbar.paddingTop
        val toolbarHeight = toolbar.layoutParams.height
        val actionsBottom = actions.paddingBottom
        val actionsLeft = actions.paddingLeft
        val actionsRight = actions.paddingRight

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.resultRoot)) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            toolbar.layoutParams = toolbar.layoutParams.apply {
                height = toolbarHeight + bars.top
            }
            toolbar.updatePadding(top = toolbarTop + bars.top)
            scroll.updatePadding(left = bars.left, right = bars.right)
            actions.updatePadding(
                left = actionsLeft + bars.left,
                right = actionsRight + bars.right,
                bottom = actionsBottom + bars.bottom
            )
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun logout() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finish()
    }

    private companion object {
        const val MILLILITRES_PER_KG = 35.0
        const val MILLILITRES_PER_LITRE = 1000.0
    }
}
