# HomePlay Cinema

🇧🇷 [Português](README.md) · 🇺🇸 English

HomePlay Cinema streams the movie and TV library stored on your computer to your living-room TV over your local network using **DLNA/UPnP** — no cloud, no account, no subscription.

## How it works

- **Android TV 1.3-dlna** client; the laptop publishes a `HomePlay` folder through Windows Media Player (Windows media streaming).
- The TV discovers a MediaServer via **SSDP (UDP 1900)**, checks its IPv4 address, browses the **UPnP ContentDirectory** and plays over HTTP (TCP 10243 in the tested setup).
- It reuses the cached server description and retries discovery after a failure. No custom Python server required.
- Local SRT subtitles (matching the MP4 basename, optional language suffix) are bundled into the APK at build time, up to 2 MiB per compatible subtitle.

> Safety: on a trusted private LAN, authorize only the intended TV and library in Windows media streaming and check what the server actually exposes — the app filter is not an access control for other files. Never publish the built APK: it may contain file titles and subtitles.

## Running it

Requirements: Windows 11, Python 3.10+ (standard library), JDK 17, Android SDK Platform 35, Build-Tools 35.0.0, Platform-Tools (ADB), and an Android TV API 26+ device with authorized debugging. No Gradle required.

Full setup (environment variables, local key creation, `config.local.json` from `config.example.json`) is in [NOTES.md](NOTES.md#english). In short:

```powershell
python verify.py
python test_dlna.py
python build.py
python test_srt.py private/Cinema-dlna.apk
adb devices
adb install -r private/Cinema-dlna.apk
adb shell am start -n org.example.homeplay.cinema.dlna/.MainActivity
```

Set `server_ip` in `config.local.json` to the PC IPv4 (`192.0.2.10` is an example only) and `media_dir` to the published `HomePlay` folder using `/` separators. Rebuild after changing subtitles, the index, or the IP.

## Why DLNA?

The previous version connected over raw TCP to a fixed address and broke whenever the notebook showed up as unavailable after a reboot. With DLNA, discovery is automatic. The full story, with the connection problems documented, lives in the [homeplay-cinema-legacy](https://github.com/Lucasvdlk10/homeplay-cinema-legacy) repository.

## Layout

- Root: `MainActivity.java`, controls, theme, video sizing and Java tests; `AndroidManifest.xml`, `settings.py`, `config.example.json` and `build.py` (javac, D8, AAPT2, zipalign and apksigner).
- `Dlna.java`: discovery, catalog and URLs. `library.py`, `verify.py`, `test_dlna.py`, `test_srt.py`: index and validation.
- `res/`: styles, dialog, icon and banner (XML vector drawables in this public export; the original PNG artwork is not included).
- `private/` and `config.local.json`: created locally, Git-ignored. Never publish this directory, local settings, media, build products or credentials.

## License

[MIT](LICENSE)
