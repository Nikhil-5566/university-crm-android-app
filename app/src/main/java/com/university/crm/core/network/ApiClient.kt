package com.university.crm.core.network

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Retrofit
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit

/**
 * Lightweight kotlinx.serialization Converter.Factory for Retrofit so no extra converter artifact
 * is required beyond `retrofit` + `kotlinx-serialization-json`.
 */
class KotlinxSerializationConverterFactory(
    private val json: Json,
) : Converter.Factory() {
    private val jsonMediaType = "application/json; charset=UTF-8".toMediaType()

    @OptIn(InternalSerializationApi::class)
    override fun responseBodyConverter(
        type: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit,
    ): Converter<ResponseBody, *> {
        val serializer = json.serializersModule.serializer(type)
        return Converter<ResponseBody, Any> { body ->
            json.decodeFromString(serializer, body.string())
        }
    }

    @OptIn(InternalSerializationApi::class)
    override fun requestBodyConverter(
        type: Type,
        parameterAnnotations: Array<out Annotation>,
        methodAnnotations: Array<out Annotation>,
        retrofit: Retrofit,
    ): Converter<*, RequestBody> {
        val serializer = json.serializersModule.serializer(type)
        return Converter<Any, RequestBody> { value ->
            json.encodeToString(serializer, value).toRequestBody(jsonMediaType)
        }
    }
}

class ApiClient(
    baseUrl: String = DEFAULT_BASE_URL,
    tokenProvider: () -> String?,
    deviceIdProvider: () -> String,
    organizationIdProvider: () -> String?,
) {
    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenProvider, deviceIdProvider, organizationIdProvider))
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    val service: CrmApiService = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(KotlinxSerializationConverterFactory(json))
        .build()
        .create(CrmApiService::class.java)

    companion object {
        const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"
    }
}
