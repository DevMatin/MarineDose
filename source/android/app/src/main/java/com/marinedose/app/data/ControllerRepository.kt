package com.marinedose.app.data

import com.marinedose.api.MarineDoseApiClient
import com.marinedose.api.MarineDoseResult
import com.marinedose.api.MarineDoseStatus
import com.marinedose.api.PumpConfigUpdate

class ControllerRepository(
    private val settingsRepository: ControllerSettingsRepository,
    private val apiClientFactory: MarineDoseApiClientFactory,
) {
    fun getSavedControllerIp(): String =
        settingsRepository.getControllerIp()

    fun saveControllerIp(ipAddress: String) {
        settingsRepository.saveControllerIp(ipAddress)
    }

    fun clearSavedControllerIp(): String {
        settingsRepository.clearControllerIp()
        return settingsRepository.getControllerIp()
    }

    fun getSetupControllerIp(): String =
        ControllerSettingsRepository.SETUP_AP_CONTROLLER_IP

    fun saveSetupControllerIp(): String {
        settingsRepository.saveControllerIp(ControllerSettingsRepository.SETUP_AP_CONTROLLER_IP)
        return ControllerSettingsRepository.SETUP_AP_CONTROLLER_IP
    }

    fun createApiClient(): MarineDoseApiClient =
        apiClientFactory.create(settingsRepository.getControllerIp())

    suspend fun checkConnection(controllerAddress: String): MarineDoseResult<MarineDoseStatus> {
        val normalizedAddress = normalizeControllerAddress(controllerAddress)
        val result = apiClientFactory.create(normalizedAddress).getStatus()
        if (result is MarineDoseResult.Success) {
            settingsRepository.saveControllerIp(normalizedAddress)
        }
        return result
    }

    suspend fun refreshStatus(controllerAddress: String): MarineDoseResult<MarineDoseStatus> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).getStatus()

    suspend fun emergencyStop(controllerAddress: String): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).emergencyStop()

    suspend fun manualDose(controllerAddress: String, pumpIndex: Int, ml: Double): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).manualDose(pumpIndex, ml)

    suspend fun primeStart(controllerAddress: String, pumpIndex: Int): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).primeStart(pumpIndex)

    suspend fun primeStop(controllerAddress: String): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).primeStop()

    suspend fun calibrationRun(controllerAddress: String, pumpIndex: Int): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).calibrationRun(pumpIndex)

    suspend fun calibrationSave(controllerAddress: String, pumpIndex: Int, grams: Double): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).calibrationSave(pumpIndex, grams)

    suspend fun savePumpConfig(controllerAddress: String, update: PumpConfigUpdate): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).savePumpConfig(update)

    suspend fun saveTimezone(controllerAddress: String, timezone: String): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).saveTimezone(timezone)

    suspend fun resetWifi(controllerAddress: String): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).resetWifi()

    suspend fun factoryReset(controllerAddress: String): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).factoryReset()

    suspend fun setPumpCount(controllerAddress: String, count: Int): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).setPumpCount(count)

    suspend fun otaCheck(controllerAddress: String): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).otaCheck()

    suspend fun otaInstall(controllerAddress: String): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).otaInstall()

    suspend fun setOtaAutoInstall(controllerAddress: String, enabled: Boolean): MarineDoseResult<String> =
        apiClientFactory.create(normalizeControllerAddress(controllerAddress)).setOtaAutoInstall(enabled)

    private fun normalizeControllerAddress(controllerAddress: String): String {
        val trimmed = controllerAddress.trim().trimEnd('/')
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        return "http://$trimmed"
    }
}
