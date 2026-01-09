package com.muchakucha.app.domain.model

data class Event(
    val id: Int,
    val groupId: Int,
    val title: String,
    val description: String?,
    val startTime: String,
    val endTime: String,
    val allDay: Boolean,
    val location: String?,
    val createdBy: Int,
    val createdAt: String,
    val updatedAt: String,
    val labels: List<LabelBasic>
)

data class LabelBasic(
    val id: Int,
    val name: String,
    val color: String
)

