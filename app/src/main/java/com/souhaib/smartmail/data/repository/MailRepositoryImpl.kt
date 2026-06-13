package com.souhaib.smartmail.data.repository

import com.souhaib.smartmail.data.local.SmartMailDao
import com.souhaib.smartmail.data.local.SmartMailEntity
import com.souhaib.smartmail.data.remote.BackendApi
import com.souhaib.smartmail.data.remote.toEntity 
import com.souhaib.smartmail.domain.repository.MailRepository
import com.souhaib.smartmail.domain.util.Resource
import com.souhaib.smartmail.data.local.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MailRepositoryImpl @Inject constructor(
    private val dao: SmartMailDao,
    private val api: BackendApi,
    private val sessionManager: SessionManager
) : MailRepository {


    override fun getSmartMails(): Flow<Resource<List<SmartMailEntity>>> = dao.getAllMails()
        .map { mails ->
            Resource.Success(mails) as Resource<List<SmartMailEntity>>
        }
        .onStart {
            emit(Resource.Loading())
        }
        .catch { exception ->
            emit(Resource.Error(message = exception.localizedMessage ?: "حدث خطأ غير متوقع"))
        }

    override suspend fun insertMails(mails: List<SmartMailEntity>) {
        dao.insertMails(mails)
    }
    
    override suspend fun sendCodeToBackend(serverAuthCode: String, uid: String) {
      withContext(Dispatchers.IO) {
        try {
            val response = api.authenticateWithBackend(serverAuthCode, uid)
            if (response.isSuccessful && response.body() != null) {
                
                val jwtToken = response.body()?.string()?.trim()
                
                android.util.Log.d("AUTH_SUCCESS", "JWT Token received successfully: $jwtToken")
                
                if (!jwtToken.isNullOrBlank()) {
                    sessionManager.saveJwtToken(jwtToken)
                }
                
            } else {
                android.util.Log.e("AUTH_ERROR", "Error code: ${response.code()} | ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            android.util.Log.e("AUTH_EXCEPTION", "Failed to connect: ${e.message}")
        }
     }
   }

    override suspend fun syncMailsFromBackend(userId: String) {
        withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("SMART_MAIL_SYNC", "بدء مزامنة الرسائل للمستخدم: $userId")
                

                val remoteMails = api.getNewMails(firebaseUid = userId)


                val localEntities = remoteMails.map { dto ->

                    val safeDto = if (dto.gmailId.isNullOrEmpty()) {
                        dto.copy(gmailId = dto.subject + dto.receivedAt)
                    } else {
                        dto
                    }
                    

                    safeDto.toEntity() 
                }


                dao.clearAllMails()
                dao.insertMails(localEntities)

                android.util.Log.d("SMART_MAIL_SYNC", "تمت المزامنة وحفظ الرسائل بنجاح!")

            } catch (e: Exception) {
                android.util.Log.e("SMART_MAIL_SYNC", "خطأ أثناء المزامنة: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    override suspend fun deleteMail(id: String) {
        dao.deleteMailById(id)
    }
}
