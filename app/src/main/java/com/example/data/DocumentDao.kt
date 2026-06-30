package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM academic_documents ORDER BY timestamp DESC")
    fun getAllDocuments(): Flow<List<AcademicDocument>>

    @Query("SELECT * FROM academic_documents WHERE semester = :semester ORDER BY timestamp DESC")
    fun getDocumentsBySemester(semester: Int): Flow<List<AcademicDocument>>

    @Query("SELECT * FROM academic_documents WHERE title LIKE :query OR courseName LIKE :query OR description LIKE :query OR fileType LIKE :query")
    fun searchDocuments(query: String): Flow<List<AcademicDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: AcademicDocument): Long

    @Delete
    suspend fun deleteDocument(document: AcademicDocument)

    @Query("UPDATE academic_documents SET isSynced = :synced WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, synced: Boolean)

    @Query("DELETE FROM academic_documents")
    suspend fun clearAll()
}
