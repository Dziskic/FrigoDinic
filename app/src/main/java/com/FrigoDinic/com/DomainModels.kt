package com.FrigoDinic.com

enum class AccountRole {
    OWNER,
    MASTER,
    WORKER
}

data class AuthUser(
    val id: String,
    val name: String = "",
    val role: AccountRole = AccountRole.WORKER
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
