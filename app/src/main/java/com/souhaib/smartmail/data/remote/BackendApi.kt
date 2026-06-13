package com.souhaib.smartmail.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface BackendApi {

    @GET("/api/v1/emails/list") 
    suspend fun getNewMails(
        @Query("uid") firebaseUid: String
    ): List<EmailSimpleResponse> 


    @GET("/api/v1/auth/google")
    suspend fun authenticateWithBackend(
        @Query("code") serverAuthCode: String,
        @Query("uid") firebaseUid: String
    ): Response<ResponseBody> 
}
