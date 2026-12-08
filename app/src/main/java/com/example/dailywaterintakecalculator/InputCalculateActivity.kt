package com.example.dailywaterintakecalculator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class InputCalculateActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_calculate)

        // TODO (Ahli 3):
        // 1. Ambil EXTRA_NAME & EXTRA_AGE dari intent
        // 2. Validasi Weight (tidak kosong & > 0) dan pilihan Activity Level guna Toast
        // 3. Butang CALCULATE -> hantar semua data ke ResultActivity guna Constants
        // 4. Butang LOGOUT -> kembali ke MainActivity (clear back stack)
    }
}