# Mod Batu Warna (Fabric, Minecraft 1.21.11)

## Resep (crafting table)

    [      ] [ A    ] [      ]
    [ B    ] [ Cobblestone ] [ B    ]
    [      ] [ A    ] [      ]

A = atas & bawah, B = kiri & kanan, tengah = cobblestone.

| Batu   | A (atas & bawah)    | B (kiri & kanan) | Klik kanan                         | Jeda     |
|--------|---------------------|------------------|------------------------------------|----------|
| Merah  | Red Dye             | Gunpowder        | Bola api seperti Ghast             | 0,5 dtk  |
| Putih  | White Dye           | Feather          | Maju 5 blok, 10 blok saat melompat | tidak ada|
| Biru   | Blue Dye            | Snowball         | Kurung mob dalam es 5 dtk, radius 7| 8 dtk    |
| Hijau  | Daun (jenis apa saja) | Apple          | Pulih 4 hati, hapus racun & api    | 15 dtk   |
| Kuning | Yellow Dye          | Copper Ingot     | Petir ke arah bidikan (48 blok)    | 3 dtk    |
| Ungu   | Purple Dye          | Ender Pearl      | Teleport ke blok bidikan (32 blok) | 2 dtk    |
| Hitam  | Black Dye           | Iron Ingot       | Tarik mob radius 12, jadi lemah    | 5 dtk    |
| Oranye | Orange Dye          | Leather          | Meluncur ke atas, turun pelan      | 2 dtk    |
| Pink   | Pink Dye            | Gold Ingot       | Tahan damage + hati tambahan 10 dtk| 30 dtk   |
| Toska  | Lapis Lazuli        | Ikan (apa saja)  | Napas air, renang cepat, 60 dtk    | 10 dtk   |
| Cokelat| Batang kayu         | Flint            | Menambang cepat 30 dtk             | 10 dtk   |
| Abu-abu| Gray Dye            | Glass            | Tak terlihat + cepat 20 dtk        | 30 dtk   |
| Hijau muda | Wheat Seeds     | Spider Eye       | Racuni mob radius 6                | 10 dtk   |
| Biru muda | Light Blue Dye   | Paper            | Dorong mob menjauh                 | 3 dtk    |
| Krem   | Wheat               | Bread            | Penuhkan bar makan                 | 30 dtk   |

Batu tidak habis dipakai. Juga ada di tab Creative "Batu Warna" dan "Tools & Utilities".

Catatan:
- Bola api merah meledak dan bisa merusak blok (mengikuti aturan mobGriefing).
- Batu putih berhenti di depan tembok. Tidak mengurangi lapar. Hati-hati di tepi jurang.

## Daftar enchantment di anvil
1. Buka anvil, taruh item di slot paling kiri.
2. Di sebelah kiri muncul daftar enchantment yang cocok. Klik namanya.
3. Klik level yang diinginkan. Enchantment langsung terpasang pada item itu.

Gratis, baik di Survival maupun Creative.
Semua kombinasi boleh, termasuk yang di game biasa bertentangan (Sharpness + Smite, Mending + Infinity).
Kalau mau memakai biaya XP, ubah `XP_PER_LEVEL` di `AnvilEnchant.java` (contoh: 2).

## Cara membuat file .jar (tanpa install apa-apa, lewat GitHub)
1. Ekstrak ZIP ini.
2. Buat akun di github.com, lalu buat repository baru.
3. Pilih "uploading an existing file", seret SEMUA isi folder `batuwarna`
   (bukan file ZIP-nya), lalu klik "Commit changes".
4. Pastikan file `.github/workflows/build.yml` ikut terupload. Folder berawalan titik
   kadang tersembunyi. Kalau tidak ada: "Add file" > "Create new file", ketik nama
   `.github/workflows/build.yml`, salin isinya, commit.
5. Buka tab "Actions". Tunggu sampai centang hijau (jika belum jalan: pilih
   "Build mod" > "Run workflow").
6. Klik hasil build, unduh "batuwarna-jar" di bagian Artifacts, lalu ekstrak.

Alternatif di PC: buka folder di IntelliJ IDEA (JDK 21), jalankan task Gradle `build`.
Hasilnya di `build/libs/`.

## Cara pasang
1. Install Fabric Loader (0.18.1 atau lebih baru) untuk 1.21.11.
2. Masukkan Fabric API (versi 1.21.11) dan `batuwarna-1.5.0.jar` ke folder `mods`.
3. Untuk multiplayer, pasang mod di server dan di semua pemain.
