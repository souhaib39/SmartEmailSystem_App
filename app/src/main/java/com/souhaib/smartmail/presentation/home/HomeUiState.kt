package com.souhaib.smartmail.presentation.home

import com.souhaib.smartmail.data.local.SmartMailEntity

data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    
    val allMails: List<SmartMailEntity> = emptyList(),
    val urgentMails: List<SmartMailEntity> = emptyList(),
    val totalSpamCount: Int = 0,
    val totalWorkCount: Int = 0,

    val userName: String? = null,
    val userPhotoUrl: String? = null,

    val selectedMail: SmartMailEntity? = null,
    val isMagicMode: Boolean = false // 👈 ترحيل الحالة إلى الـ State العام
)
