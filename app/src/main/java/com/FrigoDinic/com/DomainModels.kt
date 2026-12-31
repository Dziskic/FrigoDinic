enum class ServiceCategory(val label: String) {
    REPAIR("Popravka"),
    INSTALLATION("Montaža"),
    SERVICE("Servis"),
    MAINTENANCE("Održavanje")
}

data class CreateReviewRequest(
    val taskId: String,
    val authorName: String,
    val masterName: String,
    val serviceCategory: String,
    val rating: Int,
    val comment: String
)
package com.FrigoDinic.com

data class AuthUser(
    val id: String,
    val name: String = ""
)

data class TaskCompletionReport(
    val workDone: String = "",
    val amountCharged: Double = 0.0,
    val note: String = "",
    val completedAtMillis: Long = System.currentTimeMillis()
)

data class WorkTask(
    val id: String,
    val title: String,
    val assignedUserId: String,
    val date: String,
    val startHour: Int,
    val endHour: Int,
    val clientAddress: String = "",
    val isCompleted: Boolean = false,
    val report: TaskCompletionReport? = null
)
