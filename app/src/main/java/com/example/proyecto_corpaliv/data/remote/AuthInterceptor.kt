package com.example.proyecto_corpaliv.data.remote

import com.example.proyecto_corpaliv.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    private val rutasPublicas = setOf(
        "/auth/login",
        "/auth/register",
        "/auth/forgot-password",
        "/auth/reset-password"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val ruta = original.url.encodedPath.trimEnd('/')
        val token = SessionManager.token

        val request = if (
            ruta !in rutasPublicas &&
            !token.isNullOrBlank() &&
            original.header("Authorization") == null
        ) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        return chain.proceed(request)
    }
}