package com.marinedose.app.data

import com.marinedose.api.MarineDoseApiClient
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

interface MarineDoseApiClientFactory {
    fun create(controllerAddress: String): MarineDoseApiClient
}

class DefaultMarineDoseApiClientFactory : MarineDoseApiClientFactory {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    override fun create(controllerAddress: String): MarineDoseApiClient =
        MarineDoseApiClient.create(
            baseUrl = normalizeControllerAddress(controllerAddress),
            okHttpClient = okHttpClient,
        )

    private fun normalizeControllerAddress(controllerAddress: String): String {
        val trimmed = controllerAddress.trim().trimEnd('/')
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        return "http://$trimmed"
    }
}
