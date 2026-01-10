package com.muchakucha.app.data.remote.api

import com.muchakucha.app.data.remote.dto.NoteCreateDto
import com.muchakucha.app.data.remote.dto.NoteDto
import com.muchakucha.app.data.remote.dto.NoteUpdateDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface NoteApi {
    @GET("/api/groups/{group_id}/notes")
    suspend fun getNotes(@Path("group_id") groupId: Int): List<NoteDto>

    @POST("/api/groups/{group_id}/notes")
    suspend fun createNote(
        @Path("group_id") groupId: Int,
        @Body request: NoteCreateDto
    ): NoteDto

    @GET("/api/groups/{group_id}/notes/{note_id}")
    suspend fun getNote(
        @Path("group_id") groupId: Int,
        @Path("note_id") noteId: Int
    ): NoteDto

    @PUT("/api/groups/{group_id}/notes/{note_id}")
    suspend fun updateNote(
        @Path("group_id") groupId: Int,
        @Path("note_id") noteId: Int,
        @Body request: NoteUpdateDto
    ): NoteDto

    @DELETE("/api/groups/{group_id}/notes/{note_id}")
    suspend fun deleteNote(
        @Path("group_id") groupId: Int,
        @Path("note_id") noteId: Int
    ): Response<Unit>
}

