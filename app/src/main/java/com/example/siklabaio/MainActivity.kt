package com.example.siklabaio

import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.siklabaio.ui.FlameMascotView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val flameMascot = findViewById<FlameMascotView>(R.id.flameMascot)
        val tilUsername = findViewById<TextInputLayout>(R.id.tilUsername)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val etUsername = findViewById<TextInputEditText>(R.id.editTextText)
        val etPassword = findViewById<TextInputEditText>(R.id.editTextTextPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.button)

        val syncFocusState = {
            flameMascot.onFormFocusChanged(
                isUsernameFocused = etUsername.hasFocus(),
                isPasswordFocused = etPassword.hasFocus()
            )
            if (etUsername.hasFocus()) {
                flameMascot.trackTextLength(etUsername.text?.length ?: 0)
            }
        }

        etUsername.setOnFocusChangeListener { _, _ -> syncFocusState() }
        etPassword.setOnFocusChangeListener { _, _ -> syncFocusState() }

        etUsername.doAfterTextChanged { text ->
            tilUsername.error = null
            if (etUsername.hasFocus()) {
                flameMascot.trackTextLength(text?.length ?: 0)
            }
        }

        etPassword.doAfterTextChanged {
            tilPassword.error = null
        }

        tilPassword.setEndIconOnClickListener {
            isPasswordVisible = !isPasswordVisible
            val selection = etPassword.selectionEnd.coerceAtLeast(0)
            etPassword.transformationMethod = if (isPasswordVisible) {
                null
            } else {
                PasswordTransformationMethod.getInstance()
            }
            etPassword.setSelection(selection)

            tilPassword.setEndIconDrawable(
                if (isPasswordVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off
            )
            tilPassword.endIconContentDescription = if (isPasswordVisible) {
                "Hide password"
            } else {
                "Show password"
            }
            flameMascot.setPasswordVisible(isPasswordVisible)
        }

        btnLogin.setOnClickListener {
            attemptLogin(
                username = etUsername.text?.toString()?.trim().orEmpty(),
                password = etPassword.text?.toString().orEmpty(),
                tilUsername = tilUsername,
                tilPassword = tilPassword,
                flameMascot = flameMascot
            )
        }
    }

    private fun attemptLogin(
        username: String,
        password: String,
        tilUsername: TextInputLayout,
        tilPassword: TextInputLayout,
        flameMascot: FlameMascotView
    ) {
        var hasError = false

        if (username.isEmpty()) {
            tilUsername.error = "Please enter your username"
            hasError = true
        } else {
            tilUsername.error = null
        }

        if (password.length < 4) {
            tilPassword.error = "Password must be at least 4 characters"
            hasError = true
        } else {
            tilPassword.error = null
        }

        if (hasError) {
            flameMascot.triggerError()
        } else {
            flameMascot.triggerSuccess()
            Toast.makeText(this, "Welcome, $username!", Toast.LENGTH_SHORT).show()
        }
    }
}
