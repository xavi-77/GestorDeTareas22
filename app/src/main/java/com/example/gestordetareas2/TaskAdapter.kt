package com.example.gestordetareas2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private var listaTareas: List<Task> = emptyList()
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTaskName: TextView = view.findViewById(R.id.tvTaskName)
        val tvTaskTime: TextView = view.findViewById(R.id.tvTaskTime)
        val tvBadge: TextView = view.findViewById(R.id.tvBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val tarea = listaTareas[position]

        holder.tvTaskName.text = tarea.titulo
        holder.tvTaskTime.text = tarea.descripcion
        holder.tvBadge.text = tarea.prioridad
    }

    override fun getItemCount(): Int = listaTareas.size

    fun updateList(newList: List<Task>) {

        val diffCallback = object : DiffUtil.Callback() {

            override fun getOldListSize() = listaTareas.size

            override fun getNewListSize() = newList.size

            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return listaTareas[oldItemPosition].id ==
                        newList[newItemPosition].id
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return listaTareas[oldItemPosition] ==
                        newList[newItemPosition]
            }
        }

        val diffResult = DiffUtil.calculateDiff(diffCallback)

        listaTareas = newList
        diffResult.dispatchUpdatesTo(this)
    }
}