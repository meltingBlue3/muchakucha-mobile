package com.muchakucha.app.data.repository

import com.muchakucha.app.data.mapper.toDomain
import com.muchakucha.app.data.remote.api.NoteApi
import com.muchakucha.app.data.remote.dto.NoteCreateDto
import com.muchakucha.app.data.remote.dto.NoteUpdateDto
import com.muchakucha.app.domain.model.Note
import com.muchakucha.app.domain.model.Result
import com.muchakucha.app.domain.repository.NoteRepository
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val noteApi: NoteApi
) : NoteRepository {

    override suspend fun getNotes(groupId: Int): Result<List<Note>> {
        return try {
            val response = noteApi.getNotes(groupId)
            Result.Success(response.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun createNote(groupId: Int, title: String, content: String?): Result<Note> {
        return try {
            val response = noteApi.createNote(
                groupId,
                NoteCreateDto(title = title, content = content)
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun getNote(groupId: Int, noteId: Int): Result<Note> {
        return try {
            val response = noteApi.getNote(groupId, noteId)
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun updateNote(groupId: Int, noteId: Int, title: String?, content: String?): Result<Note> {
        return try {
            val response = noteApi.updateNote(
                groupId,
                noteId,
                NoteUpdateDto(title = title, content = content)
            )
            Result.Success(response.toDomain())
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }

    override suspend fun deleteNote(groupId: Int, noteId: Int): Result<Unit> {
        return try {
            noteApi.deleteNote(groupId, noteId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }
}

