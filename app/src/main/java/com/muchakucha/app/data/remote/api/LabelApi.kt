package com.muchakucha.app.data.remote.api

import com.muchakucha.app.data.remote.dto.LabelCreateDto
import com.muchakucha.app.data.remote.dto.LabelDto
import com.muchakucha.app.data.remote.dto.LabelUpdateDto
import com.muchakucha.app.data.remote.dto.LabelWithStatsDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface LabelApi {
    @GET("/api/groups/{group_id}/labels")
    suspend fun getLabels(@Path("group_id") groupId: Int): List<LabelDto>

    @GET("/api/groups/{group_id}/labels/stats")
    suspend fun getLabelsWithStats(@Path("group_id") groupId: Int): List<LabelWithStatsDto>

    @POST("/api/groups/{group_id}/labels")
    suspend fun createLabel(
        @Path("group_id") groupId: Int,
        @Body request: LabelCreateDto
    ): LabelDto

    @GET("/api/groups/{group_id}/labels/{label_id}")
    suspend fun getLabel(
        @Path("group_id") groupId: Int,
        @Path("label_id") labelId: Int
    ): LabelDto

    @PUT("/api/groups/{group_id}/labels/{label_id}")
    suspend fun updateLabel(
        @Path("group_id") groupId: Int,
        @Path("label_id") labelId: Int,
        @Body request: LabelUpdateDto
    ): LabelDto

    @DELETE("/api/groups/{group_id}/labels/{label_id}")
    suspend fun deleteLabel(
        @Path("group_id") groupId: Int,
        @Path("label_id") labelId: Int
    ): Response<Unit>
}

