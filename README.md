# Music Playlist CLI (Circular Doubly Linked List)

Aplikasi simulasi pemutar playlist musik berbasis **Circular Doubly Linked List (CDLL)** di Java dengan antarmuka **CLI interaktif**.

## Fitur Utama
- **Struktur Data Circular Doubly Linked List (`CircularDoublyPlaylist` & `SongNode`)**:
  - `insertFirst`, `insertLast`, `insertAfter` (menambahkan lagu di awal, akhir, atau setelah judul tertentu).
  - `deleteFirst`, `deleteLast`, `deleteKey` (menangani edge-case playlist kosong, 1 node, penghapusan lagu aktif, dan relink pointer circular `first`/`last`).
  - `play`, `nextSong`, `prevSong` dengan navigasi melingkar (`last.next == first` dan `first.prev == last`).
  - `displayForward`, `displayBackward` menggunakan traversal circular `do-while`.
  - `find` untuk pencarian lagu berdasarkan judul (case-insensitive).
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
- `src/SongNode.java` — Node lagu (judul, artis, durasi, pointer `next` & `prev`).
- `src/CircularDoublyPlaylist.java` — Implementasi Circular Doubly Linked List dan navigasi playlist.
- `src/MusicPlaylistApp.java` — Aplikasi utama CLI interaktif.
- `src/TestProgress.java` — Uji dasar navigasi circular.
- `test/PlaylistTest.java` — Pengujian unit lengkap struktur data CDLL.
- `Flowchart_Playlist_CDLL.drawio` — Diagram alir dan class diagram perancangan sistem.
