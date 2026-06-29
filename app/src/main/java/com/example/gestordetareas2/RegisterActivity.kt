package com.example.gestordetareas2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etApellido: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText

    private lateinit var cbTerminos: CheckBox
    private lateinit var tvTerminos: TextView
    private lateinit var btnCrearCuenta: MaterialButton
    private lateinit var tvIrLogin: TextView

    private lateinit var auth: FirebaseAuth

    private var registerAttempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etNombre = findViewById(R.id.etNombre)
        etApellido = findViewById(R.id.etApellido)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)

        cbTerminos = findViewById(R.id.cbTerms)
        tvTerminos = findViewById(R.id.tvTermsLink)
        btnCrearCuenta = findViewById(R.id.btnCreateAccount)
        tvIrLogin = findViewById(R.id.tvLogin)
    }

    private fun setupListeners() {

        btnCrearCuenta.setOnClickListener {

            if (registerAttempts >= 5) {
                Toast.makeText(this, "Demasiados intentos. Intenta más tarde", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (validarCampos()) {
                crearCuenta()
            }
        }

        tvIrLogin.setOnClickListener {
            finish()
        }

        tvTerminos.setOnClickListener {
            Toast.makeText(this, "Términos y condiciones", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validarCampos(): Boolean {

        var valido = true

        val nombre = etNombre.text.toString().trim()
        val apellido = etApellido.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (nombre.isEmpty() || nombre.length < 2) {
            valido = false
        }

        if (apellido.isEmpty() || apellido.length < 2) {
            valido = false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            valido = false
        }

        // 🔐 contraseña más segura
        val passwordRegex = Regex("^(?=.*[A-Z])(?=.*[0-9]).{6,}$")

        if (!password.matches(passwordRegex)) {
            Toast.makeText(
                this,
                "La contraseña debe tener mayúscula y número",
                Toast.LENGTH_SHORT
            ).show()
            valido = false
        }

        if (!cbTerminos.isChecked) {
            Toast.makeText(this, "Debes aceptar los términos", Toast.LENGTH_SHORT).show()
            valido = false
        }

        return valido
    }

    private fun crearCuenta() {

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    registerAttempts = 0

                    Toast.makeText(this, "Cuenta creada", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })

                } else {

                    registerAttempts++

                    Log.e("REGISTER", "Error registro")

                    Toast.makeText(
                        this,
                        "No se pudo crear la cuenta",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}