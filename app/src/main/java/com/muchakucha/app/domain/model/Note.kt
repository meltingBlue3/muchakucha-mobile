package com.muchakucha.app.domain.model

data class Note(
    val id: Int,
    val groupId: Int,
    val title: String,
    val content: String?,
    val createdBy: Int,
    val createdAt: String,
    val updatedAt: String
)

