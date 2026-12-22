package com.example.skool.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body request: AuthRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @GET("api/me")
    suspend fun me(): Response<StudentSummary>

    @GET("api/me/history")
    suspend fun history(): Response<List<GameResultHistoryItem>>

    @POST("api/game-results")
    suspend fun postGameResult(@Body request: GameResultRequest): Response<StudentSummary>
}
