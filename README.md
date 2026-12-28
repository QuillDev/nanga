# nanga

A manga reader in Blood, built on [Nako Native](https://github.com/QuillDev/nako-native). Sources: MangaDex and Pepper & Carrot.

```sh
git submodule update --init --recursive
blood pkg fetch
blood build nanga.desktop.main -o build/nanga
NANGA_FONTS=$PWD/desktop/fonts build/nanga
```

Left and right turn pages. Escape goes back.
