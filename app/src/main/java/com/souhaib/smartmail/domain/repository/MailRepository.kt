package com.souhaib.smartmail.domain.repository

import com.souhaib.smartmail.data.local.SmartMailEntity
import com.souhaib.smartmail.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface MailRepository{
    
    fun getSmartMails(): Flow<Resource<List<SmartMailEntity>>>

    suspend fun insertMails(mails: List<SmartMailEntity>)

    suspend fun syncMailsFromBackend(userId: String) 
    
    suspend fun sendCodeToBackend(serverAuthCode: String, uid: String)
    
    suspend fun deleteMail(id: String)
}
