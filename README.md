# nanga

A manga reader in Blood, built on [Nako Native](https://github.com/QuillDev/nako-native). It searches every source at once. MangaDex and Pepper & Carrot are built in, and Mangayomi's JavaScript manga extensions add more.

Linux x86-64 only for now, since each extension runs in a locked down process that is written for it.

```sh
git submodule update --init --recursive
bash quickjs/fetch.sh
blood pkg fetch
blood build nanga.desktop.main -o build/nanga
build/nanga
```

`extensions/` is the repository the app starts with. Its extensions come from [m2k3a/mangayomi-extensions](https://github.com/m2k3a/mangayomi-extensions) (Apache-2.0). WEBTOON's chapter list was changed to follow the site.
