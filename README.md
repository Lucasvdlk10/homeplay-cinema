# HomePlay Cinema

🇧🇷 Português · 🇺🇸 [English](README.en.md)

O HomePlay Cinema transmite a biblioteca de filmes e séries guardada no seu computador para a TV da sala, pela rede local, usando **DLNA/UPnP** — sem nuvem, sem conta, sem mensalidade.

## Como funciona

- Cliente **Android TV 1.3-dlna**; o notebook publica a pasta `HomePlay` pelo Windows Media Player (compartilhamento de mídia do Windows).
- A TV procura um MediaServer por **SSDP (UDP 1900)**, confere o IPv4, consulta o catálogo **UPnP ContentDirectory/Browse** e reproduz por HTTP (TCP 10243 no ambiente testado).
- Reutiliza a descrição do servidor em cache e volta a procurar após uma falha. Não precisa de servidor Python próprio.
- Legendas SRT locais (mesmo nome-base do MP4, sufixo de idioma opcional) são incluídas no APK no build, até 2 MiB por legenda compatível.

> Segurança: na rede privada, autorize apenas a TV e a biblioteca desejada no compartilhamento de mídia do Windows e confira o que o servidor publica — o filtro do app não protege os outros arquivos da biblioteca. Nunca publique o APK gerado: ele pode conter nomes de arquivos e legendas.

## Como rodar

Requisitos: Windows 11, Python 3.10+ (biblioteca padrão), JDK 17, Android SDK Platform 35, Build-Tools 35.0.0, Platform-Tools (ADB) e Android TV API 26+ com depuração autorizada. Não requer Gradle.

O passo a passo completo (preparação, variáveis de ambiente, criação da chave local, configuração em `config.local.json` a partir de `config.example.json`) está em [NOTES.md](NOTES.md#português). Resumo:

```powershell
python verify.py
python test_dlna.py
python build.py
python test_srt.py private/Cinema-dlna.apk
adb devices
adb install -r private/Cinema-dlna.apk
adb shell am start -n org.example.homeplay.cinema.dlna/.MainActivity
```

Em `config.local.json`, troque `server_ip` pelo IPv4 do PC (`192.0.2.10` é só exemplo) e `media_dir` pela pasta `HomePlay` publicada, com barras `/`. Recompile após alterar legendas, índice ou IP.

## Por que DLNA?

A versão anterior conectava por TCP direto num endereço fixo e quebrava quando o notebook aparecia indisponível após reiniciar. Com DLNA, a descoberta é automática. A história completa, com os problemas de conexão documentados, está no repositório [homeplay-cinema-legacy](https://github.com/Lucasvdlk10/homeplay-cinema-legacy).

## Estrutura

- Raiz: `MainActivity.java`, controles, tema, dimensionamento e testes Java; `AndroidManifest.xml`, `settings.py`, `config.example.json` e `build.py` (javac, D8, AAPT2, zipalign e apksigner).
- `Dlna.java`: descoberta, catálogo e URLs. `library.py`, `verify.py`, `test_dlna.py`, `test_srt.py`: índice e validação.
- `res/`: temas, diálogo, ícone e banner (drawables vetoriais XML nesta exportação pública; a arte PNG original não foi incluída).
- `private/` e `config.local.json`: gerados localmente, ignorados pelo Git. Nunca publique essa pasta, a configuração local, mídias, artefatos ou credenciais.

## Licença

[MIT](LICENSE)
