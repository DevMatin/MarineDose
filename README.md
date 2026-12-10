# MarineDose

MarineDose is an ESP32 aquarium dosing controller with a local web interface and a native Android app. One firmware drives 2, 4, or 8 calibrated peristaltic pumps through external MOSFET driver circuits and updates itself over Wi-Fi.

## Features

- Pump channels 2 / 4 / 8, selectable per device under Settings → Pump Channels (default 4)
- Daily schedules (8 slots per pump), manual doses, priming, and 60-second calibration
- Over-the-air firmware updates from GitHub Releases with HTTPS, SHA-256, and hardware checks
- Settings (Wi-Fi, channels, calibration, schedules) are stored in NVS and survive updates
- Android app with the same controls, including channel selection and firmware updates

## Repository layout

```text
.github/workflows/firmware-release.yml   Tag build: firmware .bin + firmware-manifest.json
source/arduino/MarineDose/               ESP32 sketch (MarineDose.ino, ota_roots.h)
source/android/                          Android app + API contract module
docs/assets/images/                      Wiring diagrams
```

## Wiring

![Multi-channel wiring](docs/assets/images/multi-channel-repeat.svg)

Each channel uses a logic-level N-MOSFET low-side driver: GPIO through a 100 Ω gate resistor, 10 kΩ gate-to-source pull-down, flyback diode across the pump (stripe to +12 V), and a common ground between ESP32, buck converter, MOSFET source, and pump supply.

| Channel | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| GPIO | 25 | 26 | 27 | 14 | 32 | 33 | 18 | 19 |

## First install (USB, once)

1. Download `MarineDose-<version>-usb-full.bin` from the [latest release](https://github.com/DevMatin/MarineDose/releases/latest) and flash it at offset `0x0`, or build from source (see [source/arduino/README.md](source/arduino/README.md)).
2. Join the `MarineDose-xxxxxx` Wi-Fi (password `12345678`) and open `http://192.168.4.1`.
3. Enter your Wi-Fi and timezone. The controller reboots and joins your network.
4. Open the controller IP, choose the channel count, then prime and calibrate every pump with water.
5. Create schedules only after calibration and a small manual test dose.

All later updates arrive over Wi-Fi.

## Firmware updates

The controller checks `releases/latest/download/firmware-manifest.json` about every 6 hours (and on demand). The web UI and app show the installed version, the available version, and the status.

- Install starts with **Install Update**. Automatic installation can be enabled under Settings → Firmware Updates.
- Updates install only while all pumps are stopped. Pump starts are locked during the update.
- The image must match the manifest size and SHA-256, be ESP32 firmware, and come from this repository's releases.
- A failed or interrupted download leaves the current firmware active.

### Publishing a release

```bash
git tag v1.1.0
git push origin v1.1.0
```

GitHub Actions compiles the sketch with the version from the tag and attaches `MarineDose-<version>.bin`, `MarineDose-<version>-usb-full.bin`, `firmware-manifest.json`, and `SHA256SUMS.txt` to the release.

## Android app

Build from [source/android](source/android/README.md). The app connects to the controller IP on the local network.

## Safety

Do not dose aquarium additives until each pump has been wired, primed, calibrated, and tested with water. Wrong wiring or schedule values can harm livestock.

## License

[MIT](LICENSE)
