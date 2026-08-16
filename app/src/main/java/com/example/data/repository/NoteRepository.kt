package com.example.data.repository

import com.example.data.local.NoteDao
import com.example.data.model.NoteEntity
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    fun getNoteById(id: Long): Flow<NoteEntity?> = noteDao.getNoteByIdFlow(id)

    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes(query)

    suspend fun insertNote(note: NoteEntity): Long = noteDao.insertNote(note)

    suspend fun updateNote(note: NoteEntity) = noteDao.updateNote(note)

    suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)

    suspend fun deleteNoteById(id: Long) = noteDao.deleteNoteById(id)

    suspend fun toggleActionItem(noteId: Long, actionIndex: Int) {
        val existingNote = noteDao.getNoteById(noteId) ?: return
        val updatedIndices = existingNote.completedActionIndices.toMutableList()
        if (updatedIndices.contains(actionIndex)) {
            updatedIndices.remove(actionIndex)
        } else {
            updatedIndices.add(actionIndex)
        }
        noteDao.updateNote(existingNote.copy(completedActionIndices = updatedIndices))
    }
}
