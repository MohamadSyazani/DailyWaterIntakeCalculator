package com.example.dailywaterintakecalculator

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class PersonalInfoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal_info)

        // TODO (Ahli 2):
        // 1. Validasi Name (tidak kosong) & Age (tidak kosong dan > 0) guna Toast
        // 2. Guna Intent ke InputCalculateActivity dengan Constants.EXTRA_NAME & Constants.EXTRA_AGE
    }
}