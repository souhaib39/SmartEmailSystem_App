package com.souhaib.smartmail.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "smart_mails")
data class SmartMailEntity(
    @PrimaryKey 
    val id: String, // الآي دي النقي والموحد القادم من الـ Spring Boot (gmailId)
    val senderName: String,
    val senderEmail: String,
    val subject: String,
    val fullBody: String,
    val aiSummary: String,
    val aiCategory: String,
    val isUrgent: Boolean,
    val uiTimeFormatted: String,
    val uiCategoryColor: String // لون التصنيف المحسوب ديناميكياً لتغذية الـ UI مباشرة
)
