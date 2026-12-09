package com.example.dailywaterintakecalculator

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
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

/**
 * Screen 2 - Personal Information:
 * Collects the user's Name and Age, validates them (inline error + Toast),
 * and forwards valid values to InputCalculateActivity via Intent.
 */
class PersonalInfoActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etAge: EditText
    private lateinit var tvNameError: TextView
    private lateinit var tvAgeError: TextView
    private lateinit var btnStart: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        // Light status-bar icons because the header is dark purple.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal_info)

        etName = findViewById(R.id.etName)
        etAge = findViewById(R.id.etAge)
        tvNameError = findViewById(R.id.tvNameError)
        tvAgeError = findViewById(R.id.tvAgeError)
        btnStart = findViewById(R.id.btnStart)

        applyWindowInsets()

        // START is always enabled: tapping it with bad input shows the error + Toast.
        btnStart.setOnClickListener { submitPersonalInfo() }

        // Clear the error as soon as the user edits the field.
        etName.doAfterTextChanged { showError(etName, tvNameError, null) }
        etAge.doAfterTextChanged { showError(etAge, tvAgeError, null) }

        etAge.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitPersonalInfo()
                true
            } else {
                false
            }
        }
    }

    /** Keeps the header below the status bar and the content above the navigation bar/keyboard. */
    private fun applyWindowInsets() {
        val headerBar = findViewById<android.view.View>(R.id.headerBar)
        val scrollContent = findViewById<android.view.View>(R.id.scrollContent)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())

            headerBar.updatePadding(left = bars.left, top = bars.top, right = bars.right)
            scrollContent.updatePadding(
                left = bars.left,
                right = bars.right,
                bottom = maxOf(bars.bottom, ime.bottom)
            )
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun submitPersonalInfo() {
        when (val result = validateInput(etName.text.toString(), etAge.text.toString())) {
            is ValidationResult.Valid -> {
                val intent = Intent(this, InputCalculateActivity::class.java).apply {
                    putExtra(Constants.EXTRA_NAME, result.name)
                    putExtra(Constants.EXTRA_AGE, result.age)
                }
                startActivity(intent)
            }
            is ValidationResult.Invalid -> {
                showError(etName, tvNameError, result.nameError)
                showError(etAge, tvAgeError, result.ageError)
                Toast.makeText(this, getString(result.toastMessage), Toast.LENGTH_SHORT).show()
                if (result.nameError != null) etName.requestFocus() else etAge.requestFocus()
            }
        }
    }

    /** Shows (or clears, when [messageResId] is null) the red outline and message for one field. */
    private fun showError(field: EditText, errorView: TextView, @StringRes messageResId: Int?) {
        if (messageResId != null) {
            errorView.setText(messageResId)
            errorView.visibility = TextView.VISIBLE
            field.setBackgroundResource(R.drawable.bg_input_box_error)
            field.compoundDrawableTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.error_red))
        } else {
            errorView.visibility = TextView.GONE
            field.setBackgroundResource(R.drawable.bg_input_box)
            field.compoundDrawableTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    internal sealed class ValidationResult {
        data class Valid(val name: String, val age: Int) : ValidationResult()

        /** [nameError] / [ageError] are null for fields that are fine. */
        data class Invalid(
            @param:StringRes val nameError: Int?,
            @param:StringRes val ageError: Int?,
            @param:StringRes val toastMessage: Int
        ) : ValidationResult()
    }

    internal companion object {
        /**
         * Starts with a letter, then letters, spaces and the symbols found in real names:
         * apostrophe (Nur'Aisyah), hyphen, full stop and slash (Muthu a/l Raman).
         * Digits and other symbols are rejected.
         */
        private val NAME_PATTERN = Regex("^\\p{L}[\\p{L}\\p{M} '’.\\-/]*$")

        fun validateInput(rawName: String, rawAge: String): ValidationResult {
            val name = rawName.trim().replace(Regex("\\s+"), " ")
            val ageText = rawAge.trim()

            val nameError = when {
                name.isEmpty() -> R.string.toast_empty_name
                !NAME_PATTERN.matches(name) -> R.string.toast_invalid_name
                else -> null
            }

            val age = ageText.toIntOrNull()
            val ageError = when {
                ageText.isEmpty() -> R.string.toast_empty_age
                age == null || age <= 0 -> R.string.toast_invalid_age
                else -> null
            }

            if (nameError == null && ageError == null && age != null) {
                return ValidationResult.Valid(name = name, age = age)
            }

            val toast = if (name.isEmpty() && ageText.isEmpty()) {
                R.string.toast_empty_fields
            } else {
                nameError ?: ageError ?: R.string.toast_invalid_age
            }
            return ValidationResult.Invalid(nameError, ageError, toast)
        }
    }
}