package com.muchakucha.app.data.remote.api

import com.muchakucha.app.data.remote.dto.GroupCreateDto
import com.muchakucha.app.data.remote.dto.GroupDto
import com.muchakucha.app.data.remote.dto.GroupMemberAddDto
import com.muchakucha.app.data.remote.dto.GroupMemberDetailDto
import com.muchakucha.app.data.remote.dto.GroupMemberUpdateDto
import com.muchakucha.app.data.remote.dto.GroupUpdateDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface GroupApi {
    @GET("/api/groups")
    suspend fun getMyGroups(): List<GroupDto>

    @POST("/api/groups")
    suspend fun createGroup(@Body request: GroupCreateDto): GroupDto

    @GET("/api/groups/{group_id}")
    suspend fun getGroup(@Path("group_id") groupId: Int): GroupDto

    @PUT("/api/groups/{group_id}")
    suspend fun updateGroup(
        @Path("group_id") groupId: Int,
        @Body request: GroupUpdateDto
    ): GroupDto

    @DELETE("/api/groups/{group_id}")
    suspend fun deleteGroup(@Path("group_id") groupId: Int): Response<Unit>

    @GET("/api/groups/{group_id}/members")
    suspend fun getGroupMembers(@Path("group_id") groupId: Int): List<GroupMemberDetailDto>

    @POST("/api/groups/{group_id}/members")
    suspend fun addMember(
        @Path("group_id") groupId: Int,
        @Body request: GroupMemberAddDto
    ): Response<Unit>

    @PUT("/api/groups/{group_id}/members/{user_id}")
    suspend fun updateMemberRole(
        @Path("group_id") groupId: Int,
        @Path("user_id") userId: Int,
        @Body request: GroupMemberUpdateDto
    ): Response<Unit>

    @DELETE("/api/groups/{group_id}/members/{user_id}")
    suspend fun removeMember(
        @Path("group_id") groupId: Int,
        @Path("user_id") userId: Int
    ): Response<Unit>
}

