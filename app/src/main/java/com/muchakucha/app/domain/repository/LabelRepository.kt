package com.muchakucha.app.domain.repository

import com.muchakucha.app.domain.model.Label
import com.muchakucha.app.domain.model.LabelWithStats
import com.muchakucha.app.domain.model.Result

interface LabelRepository {
    suspend fun getLabels(groupId: Int): Result<List<Label>>
    suspend fun getLabelsWithStats(groupId: Int): Result<List<LabelWithStats>>
    suspend fun createLabel(groupId: Int, name: String, color: String): Result<Label>
    suspend fun getLabel(groupId: Int, labelId: Int): Result<Label>
    suspend fun updateLabel(groupId: Int, labelId: Int, name: String?, color: String?): Result<Label>
    suspend fun deleteLabel(groupId: Int, labelId: Int): Result<Unit>
}

