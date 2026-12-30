package com.FrigoDinic.com

import java.time.LocalDate

enum class ViewerRole {
    CUSTOMER, // Mušterija
    WORKER,   // Radnik / Majstor
    OWNER     // Vlasnik (djole330iix@gmail.com)
}

data class ServiceReview(
    val id: String,
    val taskId: String,
    val authorName: String,
    val authorRole: ViewerRole,
    val masterName: String,
    val rating: Int, // 1..5
    val comment: String,
    val createdAt: LocalDate,
    val ownerReply: String? = null
)
