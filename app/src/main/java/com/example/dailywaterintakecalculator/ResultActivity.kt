package com.example.dailywaterintakecalculator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // TODO (Ahli 4):
        // 1. Ambil Name, Age, Weight, Activity Level dari intent guna Constants
        // 2. Kira waterIntakeMl = weight * 35, dan waterIntakeLitres = waterIntakeMl / 1000.0
        // 3. Papar maklumat pengguna, hasil kiraan (ml & litres), dan hydration recommendation
        // 4. Butang BACK -> finish() | Butang LOGOUT -> kembali ke MainActivity / tutup app
    }
}