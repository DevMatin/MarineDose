package com.marinedose.api

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
import java.util.Locale

sealed class MarineDoseResult<out T> {
    data class Success<T>(val value: T) : MarineDoseResult<T>()
    data class ValidationFailure(val errors: List<ValidationError>) : MarineDoseResult<Nothing>()
    data class HttpFailure(val statusCode: Int, val body: String?) : MarineDoseResult<Nothing>()
    data class NetworkFailure(val exception: IOException) : MarineDoseResult<Nothing>()
    data class UnexpectedFailure(val exception: Throwable) : MarineDoseResult<Nothing>()
}

class MarineDoseApiClient private constructor(
    private val api: MarineDoseHttpApi,
) {
    suspend fun getStatus(): MarineDoseResult<MarineDoseStatus> =
        request { api.getStatus() }

    suspend fun manualDose(pumpIndex: Int, ml: Double): MarineDoseResult<String> {
        val errors = listOfNotNull(
            MarineDoseValidation.validatePumpIndex(pumpIndex),
            MarineDoseValidation.validateMl(ml),
        )
        if (errors.isNotEmpty()) return MarineDoseResult.ValidationFailure(errors)
        return request { api.manualDose(pumpIndex, ml) }
    }

    suspend fun primeStart(pumpIndex: Int): MarineDoseResult<String> {
        MarineDoseValidation.validatePumpIndex(pumpIndex)?.let {
            return MarineDoseResult.ValidationFailure(listOf(it))
        }
        return request { api.primeStart(pumpIndex) }
    }

    suspend fun primeStop(): MarineDoseResult<String> =
        request { api.primeStop() }

    suspend fun calibrationRun(pumpIndex: Int): MarineDoseResult<String> {
        MarineDoseValidation.validatePumpIndex(pumpIndex)?.let {
            return MarineDoseResult.ValidationFailure(listOf(it))
        }
        return request { api.calibrationRun(pumpIndex) }
    }

    suspend fun calibrationSave(pumpIndex: Int, grams: Double): MarineDoseResult<String> {
        val errors = listOfNotNull(
            MarineDoseValidation.validatePumpIndex(pumpIndex),
            MarineDoseValidation.validateCalibrationGrams(grams),
        )
        if (errors.isNotEmpty()) return MarineDoseResult.ValidationFailure(errors)
        return request { api.calibrationSave(pumpIndex, grams) }
    }

    suspend fun savePumpConfig(update: PumpConfigUpdate): MarineDoseResult<String> {
        val errors = MarineDoseValidation.validatePumpConfig(update)
        if (errors.isNotEmpty()) return MarineDoseResult.ValidationFailure(errors)
        return request { api.savePumpConfig(update.toFirmwareQuery()) }
    }

    suspend fun saveTimezone(timezone: String): MarineDoseResult<String> {
        if (timezone.isBlank()) {
            return MarineDoseResult.ValidationFailure(
                listOf(ValidationError("tz", "Timezone must not be blank.")),
            )
        }
        return request { api.saveTimezone(timezone) }
    }

    suspend fun emergencyStop(): MarineDoseResult<String> =
        request { api.emergencyStop() }

    suspend fun resetWifi(): MarineDoseResult<String> =
        request { api.resetWifi() }

    suspend fun factoryReset(): MarineDoseResult<String> =
        request { api.factoryReset() }

    suspend fun setPumpCount(count: Int): MarineDoseResult<String> {
        MarineDoseValidation.validatePumpCount(count)?.let {
            return MarineDoseResult.ValidationFailure(listOf(it))
        }
        return request { api.setPumpCount(count) }
    }

    suspend fun getOtaStatus(): MarineDoseResult<MarineDoseOtaStatus> =
        request { api.getOtaStatus() }

    suspend fun otaCheck(): MarineDoseResult<String> =
        request { api.otaCheck() }

    suspend fun otaInstall(): MarineDoseResult<String> =
        request { api.otaInstall() }

    suspend fun setOtaAutoInstall(enabled: Boolean): MarineDoseResult<String> =
        request { api.otaAuto(if (enabled) 1 else 0) }

    private suspend fun <T> request(call: suspend () -> Response<T>): MarineDoseResult<T> =
        try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    MarineDoseResult.Success(body)
                } else {
                    MarineDoseResult.UnexpectedFailure(IllegalStateException("HTTP response body was empty."))
                }
            } else {
                MarineDoseResult.HttpFailure(response.code(), response.errorBody()?.string())
            }
        } catch (exception: IOException) {
            MarineDoseResult.NetworkFailure(exception)
        } catch (exception: Throwable) {
            MarineDoseResult.UnexpectedFailure(exception)
        }

    private fun PumpConfigUpdate.toFirmwareQuery(): Map<String, String> =
        MarineDoseFirmwareQuery.savePumpConfig(this)

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

        fun create(
            baseUrl: String,
            okHttpClient: OkHttpClient = OkHttpClient.Builder().build(),
        ): MarineDoseApiClient {
            val normalizedBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val retrofit = Retrofit.Builder()
                .baseUrl(normalizedBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
            return MarineDoseApiClient(retrofit.create(MarineDoseHttpApi::class.java))
        }
    }
}

object MarineDoseFirmwareQuery {
    fun savePumpConfig(update: PumpConfigUpdate): Map<String, String> {
        val query = linkedMapOf(
            "p" to update.pumpIndex.toString(),
            "name" to update.name,
            "enabled" to if (update.enabled) "1" else "0",
            "rate" to update.mlPerSec.toFirmwareDecimal(),
        )
        update.schedules.forEachIndexed { index, schedule ->
            query["s${index}en"] = if (schedule.enabled) "1" else "0"
            query["s${index}h"] = schedule.hour.toString()
            query["s${index}m"] = schedule.minute.toString()
            query["s${index}ml"] = schedule.ml.toFirmwareDecimal()
        }
        return query
    }

    private fun Double.toFirmwareDecimal(): String =
        String.format(Locale.US, "%.4f", this).trimTrailingZeros()

    private fun String.trimTrailingZeros(): String =
        if (contains('.')) trimEnd('0').trimEnd('.') else this
}
