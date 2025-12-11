package com.myusuf316

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.myusuf316.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

	private lateinit var binding: ActivityMainBinding
	private lateinit var tasksRef: DatabaseReference
	private lateinit var taskAdapter: TaskAdapter
	private val tasksList = mutableListOf<Task>()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		binding = ActivityMainBinding.inflate(layoutInflater)
		setContentView(binding.root)

		setupRecyclerView()
		setupFirebase()
		setupAddButton()
		fetchTasks()
	}

	private fun setupRecyclerView() {
		taskAdapter = TaskAdapter(
			tasks = tasksList,
			onCheckChanged = { task, isChecked ->
				updateTaskStatus(task, isChecked)
			},
			onEditClick = { task ->
				showEditDialog(task)
			},
			onDeleteClick = { task ->
				deleteTask(task)
			}
		)

		binding.rvTasks.apply {
			layoutManager = LinearLayoutManager(this@MainActivity)
			adapter = taskAdapter
		}
	}

	private fun setupFirebase() {
		tasksRef = FirebaseDatabase.getInstance().getReference("tasks")
	}

	private fun setupAddButton() {
		binding.fabAddTask.setOnClickListener {
			val dialog = AddTaskDialog(
				context = this,
				tasksRef = tasksRef,
				onTaskAdded = {
					// Dialog akan otomatis refresh data lewat listener
				}
			)
			dialog.show()
		}
	}

	private fun fetchTasks() {
		tasksRef.addValueEventListener(object : ValueEventListener {
			override fun onDataChange(snapshot: DataSnapshot) {
				tasksList.clear()

				val uncompletedTasks = mutableListOf<Task>()
				val completedTasks = mutableListOf<Task>()

				for (data in snapshot.children) {
					val task = data.getValue(Task::class.java)
					task?.let {
						val taskWithId = it.copy(id = data.key ?: "")
						if (taskWithId.isCompleted) {
							completedTasks.add(taskWithId)
						} else {
							uncompletedTasks.add(taskWithId)
						}
					}
				}

				// Urutkan: uncompleted di atas, completed di bawah
				tasksList.addAll(uncompletedTasks.sortedBy { it.timestamp })
				tasksList.addAll(completedTasks.sortedBy { it.timestamp })

				taskAdapter.notifyDataSetChanged()
				updateEmptyState()
			}

			override fun onCancelled(error: DatabaseError) {
				Toast.makeText(
					this@MainActivity,
					"Error: ${error.message}",
					Toast.LENGTH_SHORT
				).show()
			}
		})
	}

	private fun updateEmptyState() {
		if (tasksList.isEmpty()) {
			binding.rvTasks.visibility = View.GONE
			binding.emptyStateLayout.visibility = View.VISIBLE
		} else {
			binding.rvTasks.visibility = View.VISIBLE
			binding.emptyStateLayout.visibility = View.GONE
		}
	}

	private fun updateTaskStatus(task: Task, isCompleted: Boolean) {

		val currentPosition = tasksList.indexOfFirst { it.id == task.id }
		if (currentPosition == -1) return

		val updatedTask = task.copy(isCompleted = isCompleted)
		tasksList[currentPosition] = updatedTask

		val uncompletedCount = tasksList.count { !it.isCompleted }
		val newPosition = if (isCompleted) {
			// Kalau dicentang, pindah ke bagian completed (setelah semua uncompleted)
			uncompletedCount
		} else {
			// Kalau di-uncheck, pindah ke akhir bagian uncompleted
			uncompletedCount - 1
		}

		// ✅ Pindahkan item dengan animasi
		if (currentPosition != newPosition) {
			tasksList.removeAt(currentPosition)
			tasksList.add(newPosition, updatedTask)
			taskAdapter.notifyItemMoved(currentPosition, newPosition)

			// Update item di posisi baru untuk refresh tampilan
			taskAdapter.notifyItemChanged(newPosition)
		} else {
			// Kalau posisi sama, cukup update tampilan
			taskAdapter.notifyItemChanged(currentPosition)
		}

		// ✅ Update ke Firebase
		tasksRef.child(task.id).setValue(updatedTask)
			.addOnSuccessListener {
				val message = if (isCompleted) "Tugas diselesaikan ✓" else "Tugas dibatalkan"
				Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
			}
			.addOnFailureListener { error ->
				// Kalau gagal, kembalikan ke status semula
				val revertedTask = task.copy(isCompleted = !isCompleted)
				val revertPosition = tasksList.indexOfFirst { it.id == task.id }
				if (revertPosition != -1) {
					tasksList[revertPosition] = revertedTask
					taskAdapter.notifyItemChanged(revertPosition)
				}
				Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
			}
	}

	private fun showEditDialog(task: Task) {
		val dialog = EditTaskDialog(
			context = this,
			tasksRef = tasksRef,
			task = task,
			onTaskUpdated = {

			}
		)
		dialog.show()
	}

	private fun deleteTask(task: Task) {
		androidx.appcompat.app.AlertDialog.Builder(this)
			.setTitle("Hapus Tugas")
			.setMessage("Apakah Anda yakin ingin menghapus tugas \"${task.title}\"?")
			.setPositiveButton("Hapus") { _, _ ->
				tasksRef.child(task.id).removeValue()
					.addOnSuccessListener {
						Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
					}
					.addOnFailureListener { error ->
						Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
					}
			}
			.setNegativeButton("Batal", null)
			.show()
	}
}