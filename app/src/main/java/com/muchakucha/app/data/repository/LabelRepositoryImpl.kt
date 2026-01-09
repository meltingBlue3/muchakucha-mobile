package com.muchakucha.app.data.repository

import com.muchakucha.app.data.mapper.toDomain
import com.muchakucha.app.data.remote.api.LabelApi
import com.muchakucha.app.data.remote.dto.LabelCreateDto
import com.muchakucha.app.data.remote.dto.LabelUpdateDto
import com.muchakucha.app.domain.model.Label
import com.muchakucha.app.domain.model.LabelWithStats
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.LabelRepository
import javax.inject.Inject

class LabelRepositoryImpl @Inject constructor(
    private val labelApi: LabelApi
) : LabelRepository {

    override suspend fun getLabels(groupId: Int): Result<List<Label>> {
        return try {
            val response = labelApi.getLabels(groupId)
            Result.Success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getLabelsWithStats(groupId: Int): Result<List<LabelWithStats>> {
        return try {
            val response = labelApi.getLabelsWithStats(groupId)
            Result.Success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun createLabel(groupId: Int, name: String, color: String): Result<Label> {
        return try {
            val response = labelApi.createLabel(
                groupId,
                LabelCreateDto(name = name, color = color)
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getLabel(groupId: Int, labelId: Int): Result<Label> {
        return try {
            val response = labelApi.getLabel(groupId, labelId)
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun updateLabel(groupId: Int, labelId: Int, name: String?, color: String?): Result<Label> {
        return try {
            val response = labelApi.updateLabel(
                groupId,
                labelId,
                LabelUpdateDto(name = name, color = color)
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun deleteLabel(groupId: Int, labelId: Int): Result<Unit> {
        return try {
            labelApi.deleteLabel(groupId, labelId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }
}

