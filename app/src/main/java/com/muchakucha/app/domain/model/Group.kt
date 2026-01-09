package com.muchakucha.app.domain.model

data class Group(
    val id: Int,
    val name: String,
    val description: String?,
    val createdBy: Int,
    val createdAt: String,
    val updatedAt: String
)

data class GroupMemberDetail(
    val id: Int,
    val groupId: Int,
    val userId: Int,
    val role: GroupRole,
    val joinedAt: String,
    val userEmail: String,
    val userNickname: String
)

enum class GroupRole(val value: String) {
    OWNER("owner"),
    ADMIN("admin"),
    MEMBER("member");

    companion object {
        fun fromString(value: String): GroupRole {
            return values().find { it.value == value } ?: MEMBER
        }
    }
}

