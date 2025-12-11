package com.myusuf316

data class Task(
	val id: String = "",
	val title: String = "",
	val description: String = "",
	val deadline: String = "",
	val isCompleted: Boolean = false,
	val timestamp: Long = System.currentTimeMillis()
)