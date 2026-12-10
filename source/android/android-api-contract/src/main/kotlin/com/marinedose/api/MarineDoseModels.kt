package com.marinedose.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MarineDoseStatus(
    @SerialName("running")
    val running: Boolean = false,
    @SerialName("runningPump")
    val runningPump: Int = -1,
    @SerialName("runningReason")
    val runningReason: String = "",
    @SerialName("tz")
    val tz: String = "",
    @SerialName("timeValid")
    val timeValid: Boolean = false,
    @SerialName("currentTime")
    val currentTime: String = "not synced",
    @SerialName("fwVersion")
    val fwVersion: String = "",
    @SerialName("fwHw")
    val fwHw: String = "",
    @SerialName("pumpCount")
    val pumpCount: Int = 0,
    @SerialName("maxPumps")
    val maxPumps: Int = MarineDoseFirmwareLimits.PUMP_COUNT,
    @SerialName("ota")
    val ota: MarineDoseOtaStatus? = null,
    @SerialName("pumps")
    val pumps: List<MarineDosePump> = emptyList(),
    @SerialName("logs")
    val logs: List<String> = emptyList(),
) {
    val activePumpCount: Int
        get() = if (pumpCount > 0) pumpCount else pumps.size
}

@Serializable
data class MarineDoseOtaStatus(
    @SerialName("current")
    val current: String = "",
    @SerialName("hw")
    val hw: String = "",
    @SerialName("available")
    val available: String = "",
    @SerialName("updateAvailable")
    val updateAvailable: Boolean = false,
    @SerialName("state")
    val state: String = "idle",
    @SerialName("progress")
    val progress: Int = 0,
    @SerialName("error")
    val error: String = "",
    @SerialName("auto")
    val auto: Boolean = false,
    @SerialName("busy")
    val busy: Boolean = false,
    @SerialName("lastCheck")
    val lastCheck: String = "",
) {
    val isInstalling: Boolean
        get() = state == STATE_DOWNLOADING || state == STATE_REBOOTING

    companion object {
        const val STATE_IDLE = "idle"
        const val STATE_CHECKING = "checking"
        const val STATE_UP_TO_DATE = "up_to_date"
        const val STATE_AVAILABLE = "available"
        const val STATE_DOWNLOADING = "downloading"
        const val STATE_REBOOTING = "rebooting"
        const val STATE_ERROR = "error"
    }
}

@Serializable
data class MarineDosePump(
    @SerialName("id")
    val id: Int = -1,
    @SerialName("pin")
    val pin: Int = -1,
    @SerialName("name")
    val name: String = "",
    @SerialName("enabled")
    val enabled: Boolean = false,
    @SerialName("mlPerSec")
    val mlPerSec: Double = 0.0,
    @SerialName("schedules")
    val schedules: List<MarineDoseSchedule> = emptyList(),
)

@Serializable
data class MarineDoseSchedule(
    @SerialName("enabled")
    val enabled: Boolean = false,
    @SerialName("hour")
    val hour: Int = 12,
    @SerialName("minute")
    val minute: Int = 0,
    @SerialName("ml")
    val ml: Double = 1.0,
)

data class PumpConfigUpdate(
    val pumpIndex: Int,
    val name: String,
    val enabled: Boolean,
    val mlPerSec: Double,
    val schedules: List<ScheduleConfigUpdate>,
) {
    companion object {
        fun fromStatusPump(pump: MarineDosePump): PumpConfigUpdate =
            PumpConfigUpdate(
                pumpIndex = pump.id,
                name = pump.name,
                enabled = pump.enabled,
                mlPerSec = pump.mlPerSec,
                schedules = pump.schedules.map {
                    ScheduleConfigUpdate(
                        enabled = it.enabled,
                        hour = it.hour,
                        minute = it.minute,
                        ml = it.ml,
                    )
                },
            )
    }
}

data class ScheduleConfigUpdate(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val ml: Double,
)

