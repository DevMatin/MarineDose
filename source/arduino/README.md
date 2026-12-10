# MarineDose ESP32 Firmware

Open `MarineDose/MarineDose.ino` in the Arduino IDE (keep `ota_roots.h` in the same folder).

## Board settings

- Board package: ESP32 Arduino core 3.x or 4.x (CI uses 4.0.0)
- Board: ESP32 Dev Module (classic ESP32)
- Partition scheme: **Default 4MB with spiffs** (two OTA app slots). Over-the-air updates require this scheme on the first USB flash.

arduino-cli:

```bash
arduino-cli compile --fqbn esp32:esp32:esp32:PartitionScheme=default source/arduino/MarineDose
```

Set the version with `--build-property "compiler.cpp.extra_flags=-DFW_VERSION_MAJOR=1 -DFW_VERSION_MINOR=1 -DFW_VERSION_PATCH=0"`. Without flags the firmware reports `1.0.0`.

## Pump channels

The firmware supports up to 8 outputs. The active count (2, 4, or 8, default **4**) is chosen at runtime under Settings → Pump Channels or via `GET /setPumpCount?n=2|4|8` and stored in NVS (`pump_n`).

| Channel | GPIO |
| --- | --- |
| 1 | 25 |
| 2 | 26 |
| 3 | 27 |
| 4 | 14 |
| 5 | 32 |
| 6 | 33 |
| 7 | 18 |
| 8 | 19 |

- Hidden channels stay LOW and are rejected for schedules, manual doses, priming, and calibration.
- The count can only change while all pumps are stopped.
- Reducing the count keeps names, calibration, and schedules of hidden channels but pauses their scheduled dosing. Re-enable it per pump after raising the count again.
- Devices upgraded from a fixed 8-channel build with schedules on channels 5–8 start with 8 channels.

## OTA updates

- Manifest: `https://github.com/DevMatin/MarineDose/releases/latest/download/firmware-manifest.json` with `version`, `hw` (`esp32`), `url`, `sha256`, `size`.
- TLS is verified against the root CAs in `ota_roots.h`. The firmware URL must point to this repository's releases.
- Checks run about every 6 hours once Wi-Fi and NTP time are available.
- Install only while pumps are idle; pump starts return HTTP 423 during the update.
- The image is written to the inactive OTA slot and activated only after size, header, and SHA-256 checks pass.
- Scheduled doses store their run day in NVS when they start, so a reboot does not repeat them.

## HTTP API additions

| Endpoint | Description |
| --- | --- |
| `GET /setPumpCount?n=2\|4\|8` | Change active channels |
| `GET /otaStatus` | Firmware/update status JSON |
| `GET /otaCheck` | Start an update check |
| `GET /otaInstall` | Install the available update |
| `GET /otaAuto?enabled=0\|1` | Toggle automatic install |

`GET /status` additionally returns `fwVersion`, `fwHw`, `pumpCount`, `maxPumps`, and `ota`.
