package com.example.lansiacare.data.remote

import com.example.lansiacare.data.local.TokenManager
import com.example.lansiacare.data.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Avoid infinite retry loops
        if (responseCount(response) >= 2) {
            runBlocking { tokenManager.clearSession() }
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        val refreshToken = runBlocking { tokenManager.getRefreshToken() } ?: return null

        return try {
            val refreshResponse = runBlocking {
                refreshApi.refreshToken(RefreshRequest(refreshToken))
            }
            if (refreshResponse.isSuccessful) {
                val body = refreshResponse.body()
                val newAccessToken = body?.token
                if (!newAccessToken.isNullOrBlank()) {
                    runBlocking {
                        tokenManager.updateTokens(newAccessToken, body.refreshToken)
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .build()
                } else {
                    runBlocking { tokenManager.clearSession() }
                    null
                }
            } else {
                runBlocking { tokenManager.clearSession() }
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
