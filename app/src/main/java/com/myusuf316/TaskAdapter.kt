package com.myusuf316

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.myusuf316.databinding.ItemTaskBinding

class TaskAdapter(
	private val tasks: List<Task>,
	private val onCheckChanged: (Task, Boolean) -> Unit,
	private val onEditClick: (Task) -> Unit,
	private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

	inner class TaskViewHolder(private val binding: ItemTaskBinding) :
		RecyclerView.ViewHolder(binding.root) {

		fun bind(task: Task) {
			binding.apply {
				tvTitle.text = task.title
				tvDescription.text = if (task.description.isNotEmpty()) {
					task.description
				} else {
					"Tidak ada deskripsi"
				}
				tvDeadline.text = task.deadline

				// ✅ FIX: Hapus listener dulu sebelum set nilai
				checkboxTask.setOnCheckedChangeListener(null)
				checkboxTask.isChecked = task.isCompleted

				// Style untuk completed task
				if (task.isCompleted) {
					tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
					tvTitle.alpha = 0.6f
					tvDescription.alpha = 0.6f
					tvDeadline.alpha = 0.6f
					cardTask.alpha = 0.7f
				} else {
					tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
					tvTitle.alpha = 1f
					tvDescription.alpha = 1f
					tvDeadline.alpha = 1f
					cardTask.alpha = 1f
				}

				// ✅ FIX: Set listener SETELAH nilai di-set
				checkboxTask.setOnCheckedChangeListener { _, isChecked ->
					// Cek apakah perubahan benar-benar dari user click
					if (isChecked != task.isCompleted) {
						onCheckChanged(task, isChecked)
					}
				}

				// Delete button
				btnDelete.setOnClickListener {
					onDeleteClick(task)
				}

				// Edit on card click (kecuali kalau klik checkbox atau delete)
				cardTask.setOnClickListener {
					onEditClick(task)
				}
			}
		}
	}

	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
		val binding = ItemTaskBinding.inflate(
			LayoutInflater.from(parent.context),
			parent,
			false
		)
		return TaskViewHolder(binding)
	}

	override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
		holder.bind(tasks[position])
	}

	override fun getItemCount() = tasks.size
}