package com.example.dailywaterintakecalculator

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * Screen 3 - Input & Calculate:
 * Collects Weight (kg) and an Activity Level (Low / Moderate / High), validates them
 * (inline error + Toast), and forwards everything to ResultActivity via Intent.
 * LOGOUT clears the back stack and returns to the Splash screen.
 *
 * Intent extras sent to ResultActivity (keys in [Constants]):
 *  - EXTRA_NAME            String
 *  - EXTRA_AGE             Int
 *  - EXTRA_WEIGHT          Double  (kg)
 *  - EXTRA_ACTIVITY_LEVEL  String  ("Low", "Moderate" or "High")
 */
class InputCalculateActivity : AppCompatActivity() {

    private enum class ActivityLevel(val label: String) {
        LOW("Low"),
        MODERATE("Moderate"),
        HIGH("High")
    }

    private lateinit var tilWeight: TextInputLayout
    private lateinit var etWeight: TextInputEditText
    private lateinit var levelCards: Map<ActivityLevel, MaterialCardView>
    private lateinit var levelTicks: Map<ActivityLevel, ImageView>

    private var selectedLevel: ActivityLevel? = null
    private var name: String? = null
    private var age: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        // Light status-bar icons because the hero header is dark.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_calculate)

        // 1. Data coming from Screen 2 (PersonalInfoActivity)
        name = intent.getStringExtra(Constants.EXTRA_NAME)
        age = intent.getIntExtra(Constants.EXTRA_AGE, -1)

        bindViews()
        showGreeting()
        applyWindowInsets()

        // Restore the chosen level after rotation / process recreation.
        selectedLevel = savedInstanceState
            ?.getInt(STATE_LEVEL, -1)
            ?.let { ActivityLevel.entries.getOrNull(it) }
        updateLevelSelection()

        // 2. Activity level cards
        levelCards.forEach { (level, card) ->
            card.setOnClickListener {
                selectedLevel = level
                updateLevelSelection()
            }
        }

        // Clear the weight error as soon as the user edits the field.
        etWeight.doAfterTextChanged { tilWeight.error = null }
        etWeight.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitInput()
                true
            } else {
                false
            }
        }

        // 3. CALCULATE -> validate, then send everything to ResultActivity
        findViewById<Button>(R.id.btnCalculate).setOnClickListener { submitInput() }

        // 4. LOGOUT -> back to the Splash screen and clear the back stack
        findViewById<Button>(R.id.btnLogout).setOnClickListener { logout() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_LEVEL, selectedLevel?.ordinal ?: -1)
    }

    private fun bindViews() {
        tilWeight = findViewById(R.id.tilWeight)
        etWeight = findViewById(R.id.etWeight)
        levelCards = mapOf(
            ActivityLevel.LOW to findViewById(R.id.cardLow),
            ActivityLevel.MODERATE to findViewById(R.id.cardModerate),
            ActivityLevel.HIGH to findViewById(R.id.cardHigh)
        )
        levelTicks = mapOf(
            ActivityLevel.LOW to findViewById(R.id.tickLow),
            ActivityLevel.MODERATE to findViewById(R.id.tickModerate),
            ActivityLevel.HIGH to findViewById(R.id.tickHigh)
        )
    }

    private fun showGreeting() {
        val displayName = name?.takeIf { it.isNotBlank() }
        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        if (displayName != null) {
            tvGreeting.text = getString(R.string.greeting_format, displayName)
        }

        val tvAgeChip = findViewById<TextView>(R.id.tvAgeChip)
        if (age > 0) {
            tvAgeChip.text = getString(R.string.age_chip_format, age)
            tvAgeChip.visibility = View.VISIBLE
        }
    }

    /** Keeps the hero below the status bar and the content above the navigation bar/keyboard. */
    private fun applyWindowInsets() {
        val hero = findViewById<View>(R.id.heroSection)
        val scroll = findViewById<View>(R.id.scrollContent)
        val heroTopPadding = hero.paddingTop

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())

            hero.updatePadding(top = heroTopPadding + bars.top)
            scroll.updatePadding(
                left = bars.left,
                right = bars.right,
                bottom = maxOf(bars.bottom, ime.bottom)
            )
            WindowInsetsCompat.CONSUMED
        }
    }

    /** Highlights the selected card (blue outline + tick) and resets the other two. */
    private fun updateLevelSelection() {
        levelCards.forEach { (level, card) ->
            val selected = level == selectedLevel
            val strokeDp = if (selected) 2 else 1
            card.strokeWidth = (strokeDp * resources.displayMetrics.density).toInt()
            card.strokeColor = ContextCompat.getColor(
                this,
                if (selected) R.color.water_blue else R.color.level_card_stroke
            )
            card.setCardBackgroundColor(
                ContextCompat.getColor(
                    this,
                    if (selected) R.color.level_card_selected_bg else R.color.white
                )
            )
            levelTicks.getValue(level).visibility = if (selected) View.VISIBLE else View.INVISIBLE
        }
    }

    private fun submitInput() {
        when (val result = validateInput(etWeight.text?.toString().orEmpty(), selectedLevel?.label)) {
            is ValidationResult.Valid -> {
                tilWeight.error = null
                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra(Constants.EXTRA_NAME, name)
                    putExtra(Constants.EXTRA_AGE, age)
                    putExtra(Constants.EXTRA_WEIGHT, result.weightKg)
                    putExtra(Constants.EXTRA_ACTIVITY_LEVEL, result.activityLevel)
                }
                startActivity(intent)
            }
            is ValidationResult.Invalid -> {
                tilWeight.error = result.weightError?.let { getString(it) }
                if (result.weightError != null) etWeight.requestFocus()
                Toast.makeText(this, getString(result.toastMessage), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun logout() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finish()
    }

    internal sealed class ValidationResult {
        data class Valid(val weightKg: Double, val activityLevel: String) : ValidationResult()

        /** [weightError] is null when only the activity level is missing. */
        data class Invalid(
            @param:StringRes val weightError: Int?,
            @param:StringRes val toastMessage: Int
        ) : ValidationResult()
    }

    internal companion object {
        private const val STATE_LEVEL = "state_level"
        private const val MAX_WEIGHT_KG = 500.0

        fun validateInput(rawWeight: String, activityLevel: String?): ValidationResult {
            val weightText = rawWeight.trim().replace(',', '.')
            val weight = weightText.toDoubleOrNull()

            val weightError = when {
                weightText.isEmpty() -> R.string.toast_empty_weight
                weight == null || !weight.isFinite() || weight <= 0.0 || weight > MAX_WEIGHT_KG ->
                    R.string.toast_invalid_weight
                else -> null
            }

            if (weightError != null) {
                return ValidationResult.Invalid(weightError, weightError)
            }
            if (activityLevel == null) {
                return ValidationResult.Invalid(null, R.string.toast_select_activity)
            }
            return ValidationResult.Valid(weightKg = weight!!, activityLevel = activityLevel)
        }
    }
}
