package com.FrigoDinic.com

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

enum class RealtimeConnectionState {
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    DISCONNECTED
}

sealed interface ScheduleRealtimeEvent {
    data class TaskAssigned(
        val taskId: String,
        val bookingCode: String,
        val assignedWorkerId: String,
        val assignedWorkerName: String,
        val date: LocalDate,
        val startHour: Int,
        val endHour: Int,
        val title: String,
        val clientAddress: String
    ) : ScheduleRealtimeEvent

    data class TaskStatusUpdated(
        val taskId: String,
        val bookingCode: String,
        val isCompleted: Boolean,
        val workerName: String
    ) : ScheduleRealtimeEvent

    data class TaskDeleted(
        val taskId: String,
        val bookingCode: String
    ) : ScheduleRealtimeEvent
}

data class CustomerAppointmentUi(
    val bookingCode: String,
    val serviceTitle: String,
    val date: LocalDate,
    val startHour: Int,
    val endHour: Int,
    val assignedWorkerName: String?, // null dok vlasnik ne dodeli radnika
    val isCompleted: Boolean
)
