<p align="center">
  <img src="docs/banner.svg" alt="Nothing VPN" width="100%">
</p>

<p align="center">
  <a href="https://github.com/SyedTahseen/Nothing-VPN/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/SyedTahseen/Nothing-VPN?include_prereleases&style=flat-square"></a>
  <a href="https://github.com/SyedTahseen/Nothing-VPN/actions/workflows/android.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/SyedTahseen/Nothing-VPN/android.yml?style=flat-square&label=build"></a>
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square">
</p>

# Nothing VPN

A free, open-source VPN app for Android with a clean, minimal design.

Nothing VPN connects your phone to VPN servers you provide, such as a subscription link from your provider. It keeps your traffic private on public Wi-Fi and helps you reach blocked sites and apps.

## Features

- One-tap connect, with an option to pick the fastest server automatically
- Add servers by subscription link, pasted link, QR code or file
- Kill switch, ad and tracker blocking, custom DNS
- Choose which apps use the VPN (split tunneling)
- Usage history, home-screen widget and quick-settings tile
- Light, dark and OLED-black themes

Supported server types: VLESS, VMess, Trojan, Shadowsocks, Hysteria2, WireGuard and SOCKS.

## Install

1. Open the [Releases page](https://github.com/SyedTahseen/Nothing-VPN/releases) and download the latest `.apk`.
   - `arm64-v8a` suits most phones. Choose it if you are not sure.
   - `armeabi-v7a` is for older 32-bit phones.
   - `universal` works on both, but the file is larger.
2. Open the file on your phone and allow installing from unknown sources if Android asks.
3. Open Nothing VPN.

Requires Android 7.0 or newer.

## How to use

1. Tap **Add** and add a server. Paste a subscription or server link, scan a QR code, or import a file.
2. Choose a server, or leave it on **Fastest server**.
3. Tap **Connect** and allow the VPN permission when Android asks.

> **Note:** Free public servers are run by strangers. Don't use them for banking, passwords or anything sensitive. Use a server you trust.

## Build from source

You need JDK 21 and the Android SDK.

```bash
git clone https://github.com/SyedTahseen/Nothing-VPN.git
cd Nothing-VPN
./gradlew assembleDebug
```

The APK is created in `app/build/outputs/apk/`. Run the tests with `./gradlew testDebugUnitTest`.

Pushing a version tag such as `v1.1` builds and publishes a release automatically through GitHub Actions.

## Contributing

Found a bug or have an idea? [Open an issue](https://github.com/SyedTahseen/Nothing-VPN/issues), or fork the repo and send a pull request.

## Credits

Built with [Xray-core](https://github.com/XTLS/Xray-core) and [AndroidLibXrayLite](https://github.com/2dust/AndroidLibXrayLite). Map data from [Natural Earth](https://www.naturalearthdata.com/). Fonts: Geist and Doto, under the SIL Open Font License.

## Disclaimer

Nothing VPN is provided as is, without warranty. You are responsible for using it legally where you live. This project is not affiliated with Nothing Technology Limited.

<p align="center">
  <sub>Made with ❤️ and a red dot.</sub>
</p>