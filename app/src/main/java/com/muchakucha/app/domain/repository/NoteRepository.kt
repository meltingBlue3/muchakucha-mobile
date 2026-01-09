package com.muchakucha.app.domain.repository

import com.muchakucha.app.domain.model.Note
import com.muchakucha.app.domain.model.Result

interface NoteRepository {
    suspend fun getNotes(groupId: Int): Result<List<Note>>
    suspend fun createNote(groupId: Int, title: String, content: String?): Result<Note>
    suspend fun getNote(groupId: Int, noteId: Int): Result<Note>
    suspend fun updateNote(groupId: Int, noteId: Int, title: String?, content: String?): Result<Note>
    suspend fun deleteNote(groupId: Int, noteId: Int): Result<Unit>
}

