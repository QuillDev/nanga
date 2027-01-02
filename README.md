# nanga

A manga reader in Blood, built on [Nako Native](https://github.com/QuillDev/nako-native). It searches every source at once. MangaDex and Pepper & Carrot are built in, and Mangayomi's JavaScript manga extensions add more.

It runs on Linux x86-64 and arm64 Android. Each extension runs in a locked down process that is written for those two.

```sh
git submodule update --init --recursive
bash quickjs/fetch.sh
blood pkg fetch
blood build nanga.desktop.main -o build/nanga
build/nanga
```

For Android, `bash android/build.sh` builds a debug APK. It needs the Android SDK, the NDK and JDK 21.

For the browser, `bash web/build.sh` builds the page and its server into `build/web`. Run `NANGA_KEY=<32 or more random characters> build/web/nanga-server 8846 build/web/site build/web/extensions`. It listens on this machine only, so put an https proxy that sets `X-Forwarded-For` in front of it. Set `NANGA_DENY` to the machine's own public addresses, separated by commas. The library stays in the browser, and only the extensions in `extensions/` run. Downloading chapters needs the app.

The app needs no server. To share a library and progress between devices, run the same server with `NANGA_SYNC_FILE` set to a file it can write and `NANGA_SYNC_CODE` to 16 or more random characters, then enter its https address and that code in the app's settings. One code is one reader. The AniList sign-in is never sent to it.

`extensions/` is the repository the app starts with. Its extensions come from [m2k3a/mangayomi-extensions](https://github.com/m2k3a/mangayomi-extensions) (Apache-2.0). WEBTOON's chapter list was changed to follow the site.
