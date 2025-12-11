package com.myusuf316

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.myusuf316.databinding.DialogAddTaskBinding
import java.text.SimpleDateFormat
import java.util.*

class EditTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val task: Task,
    private val onTaskUpdated: () -> Unit
) {

    fun show() {
        val dialogBinding = DialogAddTaskBinding.inflate(LayoutInflater.from(context))

        // Pre-fill dengan data task yang ada
        dialogBinding.editTextTitle.setText(task.title)
        dialogBinding.editTextDescription.setText(task.description)
        dialogBinding.editTextDeadline.setText(task.deadline)

        // Setup DatePicker - hanya tanggal hari ini dan ke depan
        dialogBinding.editTextDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                    dialogBinding.editTextDeadline.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )

            // Set minimum date = hari ini
            datePickerDialog.datePicker.minDate = calendar.timeInMillis

            datePickerDialog.show()
        }

        // Buat Dialog
        MaterialAlertDialogBuilder(context)
            .setTitle("Edit Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val title = dialogBinding.editTextTitle.text.toString().trim()
                val description = dialogBinding.editTextDescription.text.toString().trim()
                val deadline = dialogBinding.editTextDeadline.text.toString().trim()

                if (title.isEmpty()) {
                    Toast.makeText(context, "Judul tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (deadline.isEmpty()) {
                    Toast.makeText(context, "Deadline tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                updateTaskInFirebase(title, description, deadline)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updateTaskInFirebase(title: String, description: String, deadline: String) {
        val updatedTask = task.copy(
            title = title,
            description = description,
            deadline = deadline
        )

        tasksRef.child(task.id).setValue(updatedTask)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                onTaskUpdated()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }
}