package com.university.crm.core.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Mirrors `apps/web/src/lib/authStorage.ts` `installAuthFetchInterceptor()`.
 * Injects Bearer token, X-Device-ID (for device recognition & MFA skip), and optional X-Organization-Id.
 */
class AuthInterceptor(
    private val tokenProvider: () -> String?,
    private val deviceIdProvider: () -> String,
    private val organizationIdProvider: () -> String?,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()
            .header("Accept", "application/json")
            .header("X-Device-ID", deviceIdProvider())

        val token = tokenProvider()
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        val orgId = organizationIdProvider()
        if (!orgId.isNullOrBlank()) {
            builder.header("X-Organization-Id", orgId)
        }

        return chain.proceed(builder.build())
    }
}
