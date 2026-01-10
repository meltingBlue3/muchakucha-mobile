package com.muchakucha.app.data.remote.api

import com.muchakucha.app.data.remote.dto.EventCreateDto
import com.muchakucha.app.data.remote.dto.EventDto
import com.muchakucha.app.data.remote.dto.EventUpdateDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EventApi {
    @GET("/api/groups/{group_id}/events")
    suspend fun getEvents(
        @Path("group_id") groupId: Int,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("label_ids") labelIds: String? = null
    ): List<EventDto>

    @POST("/api/groups/{group_id}/events")
    suspend fun createEvent(
        @Path("group_id") groupId: Int,
        @Body request: EventCreateDto
    ): EventDto

    @GET("/api/groups/{group_id}/events/{event_id}")
    suspend fun getEvent(
        @Path("group_id") groupId: Int,
        @Path("event_id") eventId: Int
    ): EventDto

    @PUT("/api/groups/{group_id}/events/{event_id}")
    suspend fun updateEvent(
        @Path("group_id") groupId: Int,
        @Path("event_id") eventId: Int,
        @Body request: EventUpdateDto
    ): EventDto

    @DELETE("/api/groups/{group_id}/events/{event_id}")
    suspend fun deleteEvent(
        @Path("group_id") groupId: Int,
        @Path("event_id") eventId: Int
    ): Response<Unit>
}

