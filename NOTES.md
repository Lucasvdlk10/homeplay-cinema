# HomePlay Cinema — DLNA 1.3

## Português

Cliente Android TV 1.3-dlna (13). O notebook publica a pasta `HomePlay` no Windows Media Player. A TV procura um MediaServer por SSDP (UDP 1900), confere o IPv4, consulta o catálogo UPnP ContentDirectory/Browse e reproduz por HTTP (TCP 10243 no ambiente testado). Reutiliza a descrição em cache e volta a procurar após falha. Não precisa do servidor Python nem da sessão da 1.2.

Na rede privada, autorize apenas a TV e a biblioteca desejada no compartilhamento de mídia do Windows. Confira o que o servidor publica: o filtro do app não protege os outros arquivos da biblioteca. Mantenha o IPv4 do servidor estável. Em `config.local.json`, troque `server_ip` pelo IPv4 do PC. `192.0.2.10` é só exemplo. Use `media_dir` apontando para a pasta `HomePlay` publicada, com barras `/`. Sem arquivos locais, o build cria um índice vazio e o cliente ainda procura a pasta `HomePlay` no servidor.

`library.py` gera `private/Library.java` a cada build. Liga os MP4 ao catálogo por tamanho único; arquivos com tamanhos idênticos interrompem a geração. Para SRT local, use o mesmo nome-base do MP4 e, se necessário, um sufixo de idioma. O build inclui no APK as legendas compatíveis de até 2 MiB com um único MP4 correspondente. Recompile após alterar legendas, índice ou IP. Não publique o APK: pode conter nomes e legendas.

### Preparação no Windows

Windows 11, Python 3.10+ (biblioteca padrão), JDK 17, Android SDK Platform 35, Build-Tools 35.0.0 e Platform-Tools (ADB), Android TV API 26+ com depuração autorizada. Não requer Gradle.

PowerShell na raiz extraída. Ajuste os dois caminhos do SDK/JDK e mantenha as três variáveis a cada nova sessão. Execute a criação da chave apenas na primeira vez. Digite a senha local nos prompts do keytool e do build; não a salve no código.

```powershell
$env:JAVA_HOME = 'C:\Tools\jdk-17'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
python --version
javac -version
New-Item -ItemType Directory -Force private\HomePlay | Out-Null
if (!(Test-Path config.local.json)) { Copy-Item config.example.json config.local.json }
notepad config.local.json
keytool -genkeypair -keystore private/dev.p12 -storetype PKCS12 -alias cinema -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=HomePlay Dev"
```

### Testar, compilar e executar

Use uma única TV de teste já autorizada em `adb devices`. O pacote público `org.example.homeplay.cinema.dlna` é separado da instalação original. Execute os comandos ADB apenas se quiser instalar na TV de teste.

```powershell
python verify.py
python test_dlna.py
python build.py
python test_srt.py private/Cinema-dlna.apk
adb devices
adb install -r private/Cinema-dlna.apk
adb shell am start -n org.example.homeplay.cinema.dlna/.MainActivity
```

Com a configuração de exemplo, `SRT: 0` é esperado e não valida uma faixa real. Na TV, confirme listagem, reprodução, busca e recuperação após indisponibilidade.

### Estrutura

- Raiz: `MainActivity.java`, controles, tema, dimensionamento e testes Java; `AndroidManifest.xml`, `settings.py`, `config.example.json` e `build.py` (javac, D8, AAPT2, zipalign e apksigner).
- `Dlna.java`: descoberta, catálogo e URLs. `library.py`, `verify.py`, `test_dlna.py`, `test_srt.py`: índice e validação.
- `res/`: temas, diálogo, ícone e banner (drawables vetoriais XML nesta exportação pública; a arte PNG original não foi incluída).
- `private/` e `config.local.json`: gerados localmente, ignorados pelo Git. Nunca publique essa pasta, a configuração local, mídias, artefatos ou credenciais.

## English

Android TV client 1.3-dlna (13). The laptop publishes a `HomePlay` folder using Windows Media Player. The TV discovers a MediaServer by SSDP (UDP 1900), checks its IPv4 address, browses the UPnP ContentDirectory and plays HTTP media (TCP 10243 in the tested setup). It reuses the cached description and retries after failure. No Python server or legacy session is required.

On a trusted private LAN, authorize only the intended TV and library in Windows media streaming. Check what the server actually exposes: the app filter is not an access control for other files. Keep the host IPv4 stable. Set `server_ip` in `config.local.json` to the PC IPv4; `192.0.2.10` is an example only. Set `media_dir` to the published `HomePlay` folder using `/` separators. With no local files the build creates an empty index and the client can still browse the server's `HomePlay` folder.

Each build runs `library.py` to generate `private/Library.java`. Local MP4 files match by unique byte size; duplicate sizes stop generation. For local SRT, match the MP4 basename with an optional language suffix. The APK bundles compatible subtitles up to 2 MiB with a single matching MP4. Rebuild for changed subtitles, index or IP. Never publish these APKs: they may contain titles and subtitles.

### Windows setup

Windows 11, Python 3.10+ (standard library), JDK 17, Android SDK Platform 35, Build-Tools 35.0.0, Platform-Tools (ADB), Android TV API 26+ with authorized debugging. No Gradle required.

Run PowerShell at the extracted root. Adjust the two SDK/JDK paths and set the three environment variables in each new shell. Create the key only once. Supply your own local password at the keytool and build prompts, never in source.

```powershell
$env:JAVA_HOME = 'C:\Tools\jdk-17'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
python --version
javac -version
New-Item -ItemType Directory -Force private\HomePlay | Out-Null
if (!(Test-Path config.local.json)) { Copy-Item config.example.json config.local.json }
notepad config.local.json
keytool -genkeypair -keystore private/dev.p12 -storetype PKCS12 -alias cinema -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=HomePlay Dev"
```

### Test, build and run

Use a single authorized test TV shown by `adb devices`. The public package `org.example.homeplay.cinema.dlna` is separate from the original installation. Run ADB commands only when installing on that test TV.

```powershell
python verify.py
python test_dlna.py
python build.py
python test_srt.py private/Cinema-dlna.apk
adb devices
adb install -r private/Cinema-dlna.apk
adb shell am start -n org.example.homeplay.cinema.dlna/.MainActivity
```

With the example configuration, `SRT: 0` is expected and does not verify an actual track. On TV check listing, playback, seeking and recovery after unavailability.

### Layout

- Root: `MainActivity.java`, controls, theme, video sizing and Java tests; `AndroidManifest.xml`, `settings.py`, `config.example.json` and `build.py` (javac, D8, AAPT2, zipalign and apksigner).
- `Dlna.java`: discovery, catalog and URLs. `library.py`, `verify.py`, `test_dlna.py`, `test_srt.py`: index and validation.
- `res/`: styles, dialog, icon and banner (XML vector drawables in this public export; the original PNG artwork is not included).
- `private/` and `config.local.json`: created locally, Git-ignored. Never publish this directory, local settings, media, build products or credentials.
