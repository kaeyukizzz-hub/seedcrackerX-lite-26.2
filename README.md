# SeedCrackerX Lite (FPS fix) - Minecraft 26.2

Fork dari [SeedCrackerX](https://github.com/19MisterX98/SeedcrackerX) v2.16.1 (commit b72a829, Minecraft 26.2),
karya KaptainWutax dan 19MisterX98, lisensi MIT (lihat `LICENSE`).

Perubahan: pool thread berprioritas rendah dan dibatasi sesuai core CPU, parallel stream tidak lagi
memakai semua core, dan render tidak lagi membangun ulang daftar kotak tiap frame.
Lihat `src/main/java/kaptainwutax/seedcrackerX/util/LowPriorityPool.java`.

## Build
Push ke GitHub, lalu buka tab **Actions** > run terbaru > unduh artifact `seedcrackerX-lite-26.2`.
Hapus SeedCrackerX asli dari folder `mods` (mod id-nya sama).
