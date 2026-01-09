package com.muchakucha.app.domain.model

data class Task(
    val id: Int,
    val groupId: Int,
    val title: String,
    val description: String?,
    val dueDate: String?,
    val status: TaskStatus,
    val priority: TaskPriority,
    val assignedTo: Int?,
    val createdBy: Int,
    val createdAt: String,
    val updatedAt: String,
    val labels: List<LabelBasic>
)

enum class TaskStatus(val value: String) {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed");

    companion object {
        fun fromString(value: String): TaskStatus {
            return values().find { it.value == value } ?: PENDING
        }
    }
}

enum class TaskPriority(val value: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    companion object {
        fun fromString(value: String): TaskPriority {
            return values().find { it.value == value } ?: MEDIUM
        }
    }
}

