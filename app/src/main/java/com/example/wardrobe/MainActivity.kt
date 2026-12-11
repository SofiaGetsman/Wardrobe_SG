package com.example.wardrobe

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.wardrobe.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private var isRegisterMode = false
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPasswordToggle()

        // Переключение между входом и регистрацией по клику
        binding.tvSwitchMode.setOnClickListener {
            isRegisterMode = !isRegisterMode
            binding.tvError.isVisible = false
            resetBorders()

            if (isRegisterMode) {
                binding.tvSubtitle.text = "Создайте свой профиль"
                binding.btnAction.text = "Зарегистрироваться"
                binding.tvSwitchMode.text = "Уже есть аккаунт? Войти"
            } else {
                binding.tvSubtitle.text = "Твой личный цифровой гардероб"
                binding.btnAction.text = "Войти"
                binding.tvSwitchMode.text = "Нет аккаунта? Зарегистрироваться"
            }
        }

        // Проверка полей и вход
        binding.btnAction.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            resetBorders()

            if (username.isEmpty() || password.isEmpty()) {
                binding.tvError.isVisible = true
                if (username.isEmpty()) binding.etUsername.setBackgroundResource(R.drawable.bg_input_error)
                if (password.isEmpty()) binding.etPassword.setBackgroundResource(R.drawable.bg_input_error)
                return@setOnClickListener
            }

            // Сохраняем имя пользователя в память телефона
            val prefs = getSharedPreferences("wardrobe_prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("username", username).apply()

            Toast.makeText(this, "Добро пожаловать, $username!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, WardrobeActivity::class.java))
            finish()
        }
    }

    private fun resetBorders() {
        binding.etUsername.setBackgroundResource(R.drawable.bg_input_normal)
        binding.etPassword.setBackgroundResource(R.drawable.bg_input_normal)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupPasswordToggle() {
        updatePasswordIcon()

        binding.etPassword.setOnTouchListener { view, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val editText = binding.etPassword
                // В compoundDrawablesRelative индексы: [0]=start, [1]=top, [2]=end, [3]=bottom
                val drawableEnd = editText.compoundDrawablesRelative[2]

                if (drawableEnd != null) {
                    val clickStartX = editText.width - editText.paddingEnd - drawableEnd.intrinsicWidth - 24
                    if (event.x >= clickStartX) {
                        isPasswordVisible = !isPasswordVisible
                        updatePasswordIcon()
                        view.performClick()
                        return@setOnTouchListener true
                    }
                }
            }
            false
        }
    }

    private fun updatePasswordIcon() {
        val start = binding.etPassword.selectionStart
        val end = binding.etPassword.selectionEnd

        if (isPasswordVisible) {
            binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.etPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(
                null,
                null,
                ContextCompat.getDrawable(this, R.drawable.ic_eye_passw_open),
                null
            )
        } else {
            binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.etPassword.setCompoundDrawablesRelativeWithIntrinsicBounds(
                null,
                null,
                ContextCompat.getDrawable(this, R.drawable.ic_passw),
                null
            )
        }

        if (start >= 0 && end >= 0) {
            binding.etPassword.setSelection(start, end)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}