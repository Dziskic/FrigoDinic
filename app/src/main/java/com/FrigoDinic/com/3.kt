package com.FrigoDinic.com

import java.time.LocalDate

enum class UserPermission {
    MANAGE_TEAM,        // promena uloga, odobravanje/blokiranje naloga
    CREATE_TASK,        // dodavanje novog zadatka u kalendar
    EDIT_ANY_TASK,      // izmena bilo kog zadatka / brisanje
    VIEW_ALL_TASKS,     // pregled kalendara svih majstora
    VIEW_FINANCIALS,    // ukupna zarada i izveštaji svih radnika
    COMPLETE_OWN_TASK   // štikliranje svog zadatka + unos izveštaja i naplate
}

fun permissionsForRole(role: AccountRole): Set<UserPermission> = when (role) {
    AccountRole.OWNER -> UserPermission.entries.toSet() // Vlasnik može sve
    AccountRole.MASTER,
    AccountRole.WORKER -> setOf(UserPermission.COMPLETE_OWN_TASK)
}

fun hasPermission(role: AccountRole, permission: UserPermission): Boolean =
    permission in permissionsForRole(role)

data class TaskCompletionReport(
    val workDone: String = "",
    val amountCharged: Double = 0.0,
    val note: String = "",
    val completedAtMillis: Long = System.currentTimeMillis()
)

data class WorkTask(
    val id: String,
    val assignedUserId: String,
    val assignedUserName: String,
    val date: LocalDate,
    val startHour: Int,
    val endHour: Int,
    val title: String,
    val clientAddress: String,
    val isCompleted: Boolean = false,
    val report: TaskCompletionReport? = null
)
