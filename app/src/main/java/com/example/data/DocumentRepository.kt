package com.example.data

import kotlinx.coroutines.flow.Flow

class DocumentRepository(private val documentDao: DocumentDao) {
    val allDocuments: Flow<List<AcademicDocument>> = documentDao.getAllDocuments()

    fun getDocumentsBySemester(semester: Int): Flow<List<AcademicDocument>> =
        documentDao.getDocumentsBySemester(semester)

    fun searchDocuments(query: String): Flow<List<AcademicDocument>> =
        documentDao.searchDocuments("%$query%")

    suspend fun insert(document: AcademicDocument): Long =
        documentDao.insertDocument(document)

    suspend fun delete(document: AcademicDocument) =
        documentDao.deleteDocument(document)

    suspend fun updateSyncStatus(id: Long, synced: Boolean) =
        documentDao.updateSyncStatus(id, synced)

    suspend fun clearAll() =
        documentDao.clearAll()
}
