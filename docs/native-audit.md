# Native privacy audit

## Native files and libraries inspected

- `app/src/main/oss32/` CMake and native sources.
- All `carplay/*.c`, `carplay/*.h`, and JNI bridge code under `app/src/main/oss32/carplay/`.
- Vendored sources under `carplay/third_party/monocypher/` and `carplay/third_party/libtommath/`.
- Native dependencies used by CMake: FDK-AAC v0.1.6, Monocypher, and libtommath.
- The generated release and debug `libcarplay_engine64.so` artifacts were considered for packaging.

## Diagnostic logging mechanisms found

- The Kotlin application logger and its session/HID file and Logcat logging have been removed.
- Native `on_log` JNI callbacks and `nativeSetLog` have been removed.
- Release native engine status callbacks are compiled out by `CP_RELEASE`; debug builds may keep development callbacks without adding them to release artifacts.
- The RTSP logger no longer writes to stderr when no callback is configured.
- `cp_desk.c` is an excluded host development executable and is not packaged into the Android APK.

## Diagnostic file-writing mechanisms found

- Removed Android session and HID log files and the associated Android URI provider.
- Removed the Android Auto and screen-encoder H264 dump outputs.
- Removed the DebugActivity ELD binary test read and share controls.
- `/dev/urandom` and libtommath's `/dev/urandom` reads remain as cryptographic randomness sources only.
- The vendored libtommath `mp_fwrite` API exists in source but is not used by an application file-writing path.

## Network destinations identified

- CarPlay control/media destinations use the peer host and peer-selected ports discovered over local CarPlay/Bluetooth/Wi-Fi protocols.
- Native UDP timing and RTCP/data sockets connect to the car host.
- Android NSD advertises and discovers `_airplay._tcp` and `_carplay-ctrl` services on the local network.
- Android Auto's in-process head-unit server listens on `127.0.0.1:5277`.
- Bluetooth RFCOMM and SDP use local device connections.
- The only external browser URL is `https://ko-fi.com/s/3467010fdf`, opened explicitly by the Android Auto token card to obtain a user-supplied certificate token. It is not telemetry or app reporting.
- CMake downloads FDK-AAC v0.1.6 from GitHub at build time; this is build infrastructure, not runtime app communication.

## Telemetry or external reporting

- No analytics, crash-reporting, remote logging, diagnostic upload, or telemetry implementation was found in the inspected application or native sources.
- No external HTTP/HTTPS client or upload endpoint is used by the native runtime.

## Changes made

- Deleted the Kotlin application logger implementation.
- Removed all repository references to the logger, Logs card, and support-email sharing.
- Removed the obsolete diagnostic URI provider and `file_paths.xml`.
- Removed DebugActivity log view, clear/share controls, H264 dumps, and ELD binary test.
- Removed the JNI native-log callback and native log toggle.
- Added release-only `CP_RELEASE` to the hardened native target and removed the RTSP stderr fallback.
- Moved `DebugActivity` into `src/debug`; release manifests and DEX/source sets do not contain it.
- Removed packet/hex dump formatting and the disabled `if (false && ...)` diagnostic branches.
- Updated README documentation.

## Remaining native logging and why it is necessary

- Host-only `cp_desk.c` stdout/stderr is not part of the Android APK and is for direct command-line development testing.
- C compiler diagnostics and essential protocol error returns remain for build/runtime correctness.

## Components not fully inspectable

- Opaque external binaries are not present in the inspected native library set; the fetched FDK-AAC source was source-built.
- The final APK contains `libandroidx.graphics.path.so` and `libcarplay_engine64.so`; the graphics path library is vendored by AndroidX and was not audited for unreviewed network behavior, but no app or source reference connects it to reporting.
