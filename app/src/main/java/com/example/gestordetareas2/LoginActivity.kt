package com.example.gestordetareas2

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText

    private lateinit var btnLogin: MaterialButton
    private lateinit var btnRegister: MaterialButton

    private lateinit var auth: FirebaseAuth

    private var loginAttempts = 0
    private var isBlocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        initViews()
        setupListeners()
    }

    override fun onStart() {
        super.onStart()

        auth.currentUser?.let {
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }
    }

    private fun initViews() {
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)
    }

    private fun setupListeners() {

        btnLogin.setOnClickListener {

            if (isBlocked) {
                Toast.makeText(this, "Demasiados intentos. Espera un momento.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (validarCampos()) {
                iniciarSesion(
                    etEmail.text.toString().trim(),
                    etPassword.text.toString().trim()
                )
            }
        }

        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun validarCampos(): Boolean {

        var valido = true

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        tilEmail.error = null
        tilPassword.error = null

        if (email.isEmpty()) {
            tilEmail.error = "Ingresa tu correo"
            valido = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Correo inválido"
            valido = false
        }

        if (password.isEmpty()) {
            tilPassword.error = "Ingresa tu contraseña"
            valido = false
        } else if (password.length < 6) {
            tilPassword.error = "Mínimo 6 caracteres"
            valido = false
        }

        return valido
    }

    private fun iniciarSesion(email: String, password: String) {

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    loginAttempts = 0

                    Toast.makeText(this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    finish()

                } else {

                    loginAttempts++

                    Toast.makeText(
                        this,
                        "Error de autenticación",
                        Toast.LENGTH_SHORT
                    ).show()

                    if (loginAttempts >= 3) {
                        bloquearLogin()
                    }
                }
            }
    }

    private fun bloquearLogin() {
        isBlocked = true

        Toast.makeText(this, "Bloqueado por seguridad (10s)", Toast.LENGTH_SHORT).show()

        Handler(Looper.getMainLooper()).postDelayed({
            isBlocked = false
            loginAttempts = 0
        }, 10000)
    }
}