package com.example.gestordetareas2

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class AddTaskActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText

    private lateinit var btnPriorityHigh: Button
    private lateinit var btnPriorityMid: Button
    private lateinit var btnPriorityLow: Button

    private lateinit var btnSaveTask: Button
    private lateinit var btnCancel: Button
    private lateinit var btnBack: ImageButton

    private lateinit var tvDateTime: TextView
    private lateinit var layoutDateTime: LinearLayout

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var prioridadSeleccionada = "Normal"
    private var fechaSeleccionada: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser == null) {
            finish()
            return
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)

        btnPriorityHigh = findViewById(R.id.btnPriorityHigh)
        btnPriorityMid = findViewById(R.id.btnPriorityMid)
        btnPriorityLow = findViewById(R.id.btnPriorityLow)

        btnSaveTask = findViewById(R.id.btnSaveTask)
        btnCancel = findViewById(R.id.btnCancel)
        btnBack = findViewById(R.id.btnBack)

        tvDateTime = findViewById(R.id.tvDateTime)
        layoutDateTime = findViewById(R.id.layoutDateTime)
    }

    private fun setupListeners() {

        btnPriorityHigh.setOnClickListener { prioridadSeleccionada = "Alta" }
        btnPriorityMid.setOnClickListener { prioridadSeleccionada = "Media" }
        btnPriorityLow.setOnClickListener { prioridadSeleccionada = "Normal" }

        layoutDateTime.setOnClickListener {
            seleccionarFechaHora()
        }

        btnSaveTask.setOnClickListener {
            guardarTarea()
        }

        btnCancel.setOnClickListener { finish() }
        btnBack.setOnClickListener { finish() }
    }

    private fun seleccionarFechaHora() {

        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                val timePicker = TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->

                        fechaSeleccionada =
                            "$dayOfMonth/${month + 1}/$year $hourOfDay:$minute"

                        tvDateTime.text = fechaSeleccionada
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                )

                timePicker.show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.show()
    }

    private fun guardarTarea() {

        val titulo = etTitle.text.toString().trim()
        val descripcion = etDescription.text.toString().trim()

        if (titulo.isEmpty()) {
            etTitle.error = "Título obligatorio"
            return
        }

        if (titulo.length > 100) {
            etTitle.error = "Título demasiado largo"
            return
        }

        if (fechaSeleccionada == null) {
            Toast.makeText(this, "Selecciona fecha", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Sesión inválida", Toast.LENGTH_SHORT).show()
            return
        }

        val safeDescripcion = descripcion.ifBlank { "Sin descripción" }

        val tarea = hashMapOf(
            "titulo" to titulo,
            "descripcion" to safeDescripcion,
            "fecha" to fechaSeleccionada,
            "prioridad" to prioridadSeleccionada,
            "estado" to false,
            "userId" to userId
        )

        db.collection("tasks")
            .add(tarea)
            .addOnSuccessListener {
                Toast.makeText(this, "Tarea guardada", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Log.e("AddTask", "Error guardando tarea", e)
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
            }
    }
}