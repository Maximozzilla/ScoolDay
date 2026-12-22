package com.example.skool.data

import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>()
    data class Failure(val message: String) : ApiResult<Nothing>()
}

/**
 * Thin wrapper around ApiService that also keeps SessionManager's cached totalXp in sync,
 * so the dashboard can show a last-known value instantly while a fresh /api/me call is
 * still in flight (or if it fails, e.g. no network / backend not running).
 */
class ProgressRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    suspend fun register(name: String, pin: String): ApiResult<AuthResponse> =
        authCall { apiService.register(AuthRequest(name, pin)) }

    suspend fun login(name: String, pin: String): ApiResult<AuthResponse> =
        authCall { apiService.login(AuthRequest(name, pin)) }

    private suspend fun authCall(call: suspend () -> retrofit2.Response<AuthResponse>): ApiResult<AuthResponse> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sessionManager.save(body)
                ApiResult.Success(body)
            } else {
                ApiResult.Failure(errorMessage(response))
            }
        } catch (e: IOException) {
            ApiResult.Failure("Can't reach the server. Check that the backend is running and you're on the same network.")
        } catch (e: Exception) {
            ApiResult.Failure(e.message ?: "Something went wrong.")
        }
    }

    suspend fun refreshMe(): ApiResult<StudentSummary> {
        return try {
            val response = apiService.me()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sessionManager.updateXp(body.totalXp)
                ApiResult.Success(body)
            } else {
                ApiResult.Failure(errorMessage(response))
            }
        } catch (e: IOException) {
            ApiResult.Failure("Can't reach the server right now.")
        } catch (e: Exception) {
            ApiResult.Failure(e.message ?: "Something went wrong.")
        }
    }

    suspend fun submitGameResult(
        gameRoute: String,
        correctAnswers: Int,
        totalQuestions: Int
    ): ApiResult<StudentSummary> {
        val xpEarned = Xp.xpForResult(correctAnswers)
        return try {
            val response = apiService.postGameResult(
                GameResultRequest(
                    gameRoute = gameRoute,
                    score = correctAnswers,
                    correctAnswers = correctAnswers,
                    totalQuestions = totalQuestions,
                    xpEarned = xpEarned
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                sessionManager.updateXp(body.totalXp)
                ApiResult.Success(body)
            } else {
                ApiResult.Failure(errorMessage(response))
            }
        } catch (e: IOException) {
            ApiResult.Failure("Couldn't save your score -- the server may be unreachable. Your XP wasn't updated this time.")
        } catch (e: Exception) {
            ApiResult.Failure(e.message ?: "Something went wrong.")
        }
    }

    suspend fun logout() = sessionManager.clear()

    private fun errorMessage(response: retrofit2.Response<*>): String {
        return when (response.code()) {
            401 -> "Incorrect name or PIN."
            409 -> "That name is already taken. Try logging in instead."
            400 -> "Please check your name (2-40 characters) and PIN (4-6 digits)."
            else -> "Server error (${response.code()}). Please try again."
        }
    }
}
