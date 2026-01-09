package com.muchakucha.app.data.mapper

import com.muchakucha.app.data.remote.dto.*
import com.muchakucha.app.domain.model.*

// User Mappers
fun UserDto.toDomain() = User(
    id = id,
    email = email,
    nickname = nickname,
    createdAt = createdAt,
    updatedAt = updatedAt
)

// Group Mappers
fun GroupDto.toDomain() = Group(
    id = id,
    name = name,
    description = description,
    createdBy = createdBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun GroupMemberDetailDto.toDomain() = GroupMemberDetail(
    id = id,
    groupId = groupId,
    userId = userId,
    role = GroupRole.fromString(role),
    joinedAt = joinedAt,
    userEmail = userEmail,
    userNickname = userNickname
)

// Event Mappers
fun EventDto.toDomain() = Event(
    id = id,
    groupId = groupId,
    title = title,
    description = description,
    startTime = startTime,
    endTime = endTime,
    allDay = allDay,
    location = location,
    createdBy = createdBy,
    createdAt = createdAt,
    updatedAt = updatedAt,
    labels = labels.map { it.toDomain() }
)

fun LabelBasicDto.toDomain() = LabelBasic(
    id = id,
    name = name,
    color = color
)

// Task Mappers
fun TaskDto.toDomain() = Task(
    id = id,
    groupId = groupId,
    title = title,
    description = description,
    dueDate = dueDate,
    status = TaskStatus.fromString(status),
    priority = TaskPriority.fromString(priority),
    assignedTo = assignedTo,
    createdBy = createdBy,
    createdAt = createdAt,
    updatedAt = updatedAt,
    labels = labels.map { it.toDomain() }
)

// Note Mappers
fun NoteDto.toDomain() = Note(
    id = id,
    groupId = groupId,
    title = title,
    content = content,
    createdBy = createdBy,
    createdAt = createdAt,
    updatedAt = updatedAt
)

// Label Mappers
fun LabelDto.toDomain() = Label(
    id = id,
    groupId = groupId,
    name = name,
    color = color,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun LabelWithStatsDto.toDomain() = LabelWithStats(
    id = id,
    groupId = groupId,
    name = name,
    color = color,
    createdAt = createdAt,
    updatedAt = updatedAt,
    eventCount = eventCount,
    taskCount = taskCount
)

