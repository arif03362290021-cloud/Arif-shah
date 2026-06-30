package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "academic_documents")
data class AcademicDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val courseName: String,
    val fileType: String, // "pdf", "ppt", "photo"
    val description: String,
    val semester: Int, // 1 to 8
    val sizeKB: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,
    val contentNote: String = "" // For text content or code snippets
)
