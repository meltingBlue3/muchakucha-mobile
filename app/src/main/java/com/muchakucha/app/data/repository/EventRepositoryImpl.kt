package com.muchakucha.app.data.repository

import com.muchakucha.app.data.mapper.toDomain
import com.muchakucha.app.data.remote.api.EventApi
import com.muchakucha.app.data.remote.dto.EventCreateDto
import com.muchakucha.app.data.remote.dto.EventUpdateDto
import com.muchakucha.app.domain.model.Event
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.EventRepository
import javax.inject.Inject

class EventRepositoryImpl @Inject constructor(
    private val eventApi: EventApi
) : EventRepository {

    override suspend fun getEvents(
        groupId: Int,
        startDate: String?,
        endDate: String?,
        labelIds: List<Int>?
    ): Result<List<Event>> {
        return try {
            val labelIdsStr = labelIds?.joinToString(",")
            val response = eventApi.getEvents(groupId, startDate, endDate, labelIdsStr)
            Result.Success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun createEvent(
        groupId: Int,
        title: String,
        description: String?,
        startTime: String,
        endTime: String,
        allDay: Boolean,
        location: String?,
        labelIds: List<Int>
    ): Result<Event> {
        return try {
            val response = eventApi.createEvent(
                groupId,
                EventCreateDto(
                    title = title,
                    description = description,
                    startTime = startTime,
                    endTime = endTime,
                    allDay = allDay,
                    location = location,
                    labelIds = labelIds
                )
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getEvent(groupId: Int, eventId: Int): Result<Event> {
        return try {
            val response = eventApi.getEvent(groupId, eventId)
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun updateEvent(
        groupId: Int,
        eventId: Int,
        title: String?,
        description: String?,
        startTime: String?,
        endTime: String?,
        allDay: Boolean?,
        location: String?,
        labelIds: List<Int>?
    ): Result<Event> {
        return try {
            val response = eventApi.updateEvent(
                groupId,
                eventId,
                EventUpdateDto(
                    title = title,
                    description = description,
                    startTime = startTime,
                    endTime = endTime,
                    allDay = allDay,
                    location = location,
                    labelIds = labelIds
                )
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun deleteEvent(groupId: Int, eventId: Int): Result<Unit> {
        return try {
            eventApi.deleteEvent(groupId, eventId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }
}

