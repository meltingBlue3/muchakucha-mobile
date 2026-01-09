package com.muchakucha.app.domain.repository

import com.muchakucha.app.domain.model.Event
import com.muchakucha.app.domain.model.Result

interface EventRepository {
    suspend fun getEvents(
        groupId: Int,
        startDate: String? = null,
        endDate: String? = null,
        labelIds: List<Int>? = null
    ): Result<List<Event>>

    suspend fun createEvent(
        groupId: Int,
        title: String,
        description: String?,
        startTime: String,
        endTime: String,
        allDay: Boolean,
        location: String?,
        labelIds: List<Int>
    ): Result<Event>

    suspend fun getEvent(groupId: Int, eventId: Int): Result<Event>

    suspend fun updateEvent(
        groupId: Int,
        eventId: Int,
        title: String?,
        description: String?,
        startTime: String?,
        endTime: String?,
        allDay: Boolean?,
        location: String?,
        labelIds: List<Int>?
    ): Result<Event>

    suspend fun deleteEvent(groupId: Int, eventId: Int): Result<Unit>
}

