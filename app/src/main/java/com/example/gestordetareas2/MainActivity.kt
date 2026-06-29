package com.example.gestordetareas2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MainActivity : AppCompatActivity() {

    private lateinit var btnAddTask: Button
    private lateinit var btnLogout: Button
    private lateinit var btnMap: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var recyclerView: RecyclerView
    private lateinit var taskAdapter: TaskAdapter

    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // 🔐 Verificación de sesión
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
        loadTasksFromFirebase()
    }

    private fun initViews() {

        recyclerView = findViewById(R.id.recyclerTasks)
        recyclerView.layoutManager = LinearLayoutManager(this)

        taskAdapter = TaskAdapter()
        recyclerView.adapter = taskAdapter

        btnAddTask = findViewById(R.id.btnAddTask)
        btnLogout = findViewById(R.id.btnLogout)
        btnMap = findViewById(R.id.btnMap)
    }

    private fun setupListeners() {

        btnAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        btnLogout.setOnClickListener {
            auth.signOut()

            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }

        btnMap.setOnClickListener {
            startActivity(Intent(this, MapsActivity::class.java))
        }
    }

    private fun loadTasksFromFirebase() {

        val userId = auth.currentUser?.uid ?: return

        listener = db.collection("tasks")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshots, error ->

                if (error != null) {
                    Log.e("Firestore", "Error al cargar tareas", error)
                    Toast.makeText(this, "Error cargando tareas", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots == null) return@addSnapshotListener

                val newList = snapshots.mapNotNull { doc ->

                    val titulo = doc.getString("titulo") ?: return@mapNotNull null
                    val descripcion = doc.getString("descripcion") ?: ""
                    val prioridad = doc.getString("prioridad") ?: ""

                    // 🔐 Validación básica de seguridad
                    if (titulo.length > 100) return@mapNotNull null

                    Task(
                        id = doc.id,
                        titulo = titulo,
                        descripcion = descripcion,
                        prioridad = prioridad
                    )
                }

                taskAdapter.updateList(newList)
            }
    }

    override fun onStart() {
        super.onStart()

        // 🔐 revalidación de sesión
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onStop() {
        super.onStop()

        // 🔐 evitar memory leaks
        listener?.remove()
        listener = null
    }
}