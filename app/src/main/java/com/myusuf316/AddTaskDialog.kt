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

class AddTaskDialog(
	private val context: Context,
	private val tasksRef: DatabaseReference,
	private val onTaskAdded: () -> Unit
) {

	fun show() {
		val dialogBinding = DialogAddTaskBinding.inflate(LayoutInflater.from(context))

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

			// Set minimum date = hari ini (tidak bisa pilih tanggal sebelumnya)
			datePickerDialog.datePicker.minDate = calendar.timeInMillis

			datePickerDialog.show()
		}

		// Buat Dialog
		MaterialAlertDialogBuilder(context)
			.setTitle("Tambah Tugas Baru")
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

				saveTaskToFirebase(title, description, deadline)
				dialog.dismiss()
			}
			.setNegativeButton("Batal") { dialog, _ ->
				dialog.dismiss()
			}
			.show()
	}

	private fun saveTaskToFirebase(title: String, description: String, deadline: String) {
		val id = tasksRef.push().key ?: return

		val newTask = Task(
			id = id,
			title = title,
			description = description,
			deadline = deadline,
			isCompleted = false,
			timestamp = System.currentTimeMillis()
		)

		tasksRef.child(id).setValue(newTask)
			.addOnSuccessListener {
				Toast.makeText(context, "Tugas berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
				onTaskAdded()
			}
			.addOnFailureListener { error ->
				Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
			}
	}
}