# Music Playlist CLI (Circular Doubly Linked List)

Aplikasi pemutar playlist musik berbasis **Circular Doubly Linked List (CDLL)** di Java dengan antarmuka **CLI interaktif** serta pemutaran audio nyata di terminal.

## Fitur Utama
- **Struktur Data Circular Doubly Linked List (`CircularDoublyPlaylist` & `SongNode`)**:
  - `insertFirst`, `insertLast`, `insertAfter` (menyisipkan lagu di awal, akhir, atau setelah judul tertentu).
  - `deleteFirst`, `deleteLast`, `deleteKey` (menangani edge-case playlist kosong, 1 node, penghapusan lagu yang sedang aktif, dan relink pointer circular `first`/`last`).
  - `play`, `nextSong`, `prevSong` dengan navigasi melingkar (`last.next == first` dan `first.prev == last`).
  - `displayForward`, `displayBackward` menggunakan traversal circular `do-while`.
  - `find` untuk pencarian lagu berdasarkan judul (case-insensitive).
- **Pemutar Audio CLI (`AudioPlayer`)**:
  - Mendukung format `.mp3`, `.wav`, `.flac`, `.ogg`, `.m4a`, `.aac`, `.opus` melalui `mpv` (dengan kontrol **Pause/Resume** via IPC socket), `ffplay`, atau `mpg123`.
  - Fallback otomatis ke API bawaan Java (`javax.sound.sampled.Clip`) untuk file `.wav` tanpa dependensi eksternal.
  - Dilengkapi 3 lagu demo bawaan di folder `audio/` dan fitur import seluruh file audio dari folder lokal.
- **Menu CLI Interaktif (`MusicPlaylistApp`)**:
  - Menu `0-5` sesuai rancangan pada `Flowchart_Playlist_CDLL.drawio`.

## Cara Compile & Menjalankan di CLI

```bash
# Compile seluruh source code ke build/classes
javac -d build/classes src/*.java

# Jalankan aplikasi CLI interaktif
java -cp build/classes MusicPlaylistApp
```

## Menjalankan Unit Test

```bash
javac -d build/test/classes -cp build/classes test/PlaylistTest.java
java -cp build/classes:build/test/classes PlaylistTest
```

## Struktur Proyek
- `src/SongNode.java` — Node lagu (judul, artis, durasi, path file audio, pointer `next` & `prev`).
- `src/AudioPlayer.java` — Pengelola pemutaran audio CLI (`mpv` / `ffplay` / `mpg123` / `Java Clip`).
- `src/CircularDoublyPlaylist.java` — Implementasi Circular Doubly Linked List dan kontrol playlist.
- `src/MusicPlaylistApp.java` — Aplikasi utama CLI interaktif.
- `src/TestProgress.java` — Uji dasar navigasi circular.
- `test/PlaylistTest.java` — Pengujian unit lengkap dan smoke test audio.
- `audio/` — Koleksi lagu demo `.wav` siap putar.
- `Flowchart_Playlist_CDLL.drawio` — Diagram alir dan class diagram perancangan sistem.
