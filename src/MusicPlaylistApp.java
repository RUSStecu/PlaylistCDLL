import java.util.Scanner;

// Aplikasi CLI untuk pemutar musik berbasis Circular Doubly Linked List
public class MusicPlaylistApp {

    private final CircularDoublyPlaylist playlist;
    private final Scanner scanner;

    public MusicPlaylistApp() {
        this.playlist = new CircularDoublyPlaylist();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        MusicPlaylistApp app = new MusicPlaylistApp();
        app.run();
    }

    private void run() {
        System.out.println("====================================================");
        System.out.println("     MUSIC PLAYLIST (CIRCULAR DOUBLY LINKED LIST)   ");
        System.out.println("====================================================");
        seedDefaultSongs();

        int pilihan;
        do {
            showMenu();
            pilihan = readInt("Pilih menu [0-5]: ");
            if (pilihan == Integer.MIN_VALUE) {
                pilihan = 0;
            }
            handleInput(pilihan);
        } while (pilihan != 0);

        scanner.close();
    }

    private void seedDefaultSongs() {
        playlist.insertLast("Lagu 1", "Artis A", "03:20");
        playlist.insertLast("Lagu 2", "Artis B", "04:05");
        playlist.insertLast("Lagu 3", "Artis C", "02:50");
    }

    private void showMenu() {
        System.out.println("\n----------------------------------------------------");
        System.out.println("Now Playing : " + playlist.getCurrentSongInfo());
        System.out.println("Total Lagu  : " + playlist.size());
        System.out.println("----------------------------------------------------");
        System.out.println("1. Tambah Lagu");
        System.out.println("2. Hapus Lagu");
        System.out.println("3. Kontrol Player (Play / Next / Previous)");
        System.out.println("4. Tampilkan Playlist (Maju / Mundur)");
        System.out.println("5. Cari Lagu");
        System.out.println("0. Keluar");
        System.out.println("----------------------------------------------------");
    }

    private void handleInput(int pilihan) {
        switch (pilihan) {
            case 1 -> handleTambahLagu();
            case 2 -> handleHapusLagu();
            case 3 -> handleKontrolPlayer();
            case 4 -> handleTampilkanPlaylist();
            case 5 -> handleCariLagu();
            case 0 -> System.out.println("Terima kasih! Pemutar musik ditutup.");
            default -> System.out.println("[Error] Pilihan tidak valid. Silakan pilih angka 0-5.");
        }
    }

    private void handleTambahLagu() {
        System.out.println("\n--- Menu Tambah Lagu ---");
        System.out.println("1. Tambah di Awal (insertFirst)");
        System.out.println("2. Tambah di Akhir (insertLast)");
        System.out.println("3. Tambah Setelah Lagu Tertentu (insertAfter)");
        System.out.println("0. Kembali");

        int mode = readInt("Pilih mode tambah [0-3]: ");
        if (mode == 0 || mode == Integer.MIN_VALUE) {
            return;
        }
        if (mode < 1 || mode > 3) {
            System.out.println("[Error] Mode tambah tidak valid.");
            return;
        }

        String keyTitle = null;
        if (mode == 3) {
            if (playlist.isEmpty()) {
                System.out.println("[Gagal] Playlist masih kosong, tidak ada lagu referensi.");
                return;
            }
            keyTitle = readNonEmptyString("Masukkan judul lagu referensi: ");
        }

        String title = readNonEmptyString("Judul lagu : ");
        String artist = readNonEmptyString("Artis      : ");
        String duration = readNonEmptyString("Durasi (contoh 03:30): ");

        switch (mode) {
            case 1 -> playlist.insertFirst(title, artist, duration);
            case 2 -> playlist.insertLast(title, artist, duration);
            case 3 -> playlist.insertAfter(keyTitle, title, artist, duration);
        }
    }

    private void handleHapusLagu() {
        if (playlist.isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }

        System.out.println("\n--- Menu Hapus Lagu ---");
        System.out.println("1. Hapus Lagu Pertama (deleteFirst)");
        System.out.println("2. Hapus Lagu Terakhir (deleteLast)");
        System.out.println("3. Hapus Berdasarkan Judul (deleteKey)");
        System.out.println("0. Kembali");

        int mode = readInt("Pilih mode hapus [0-3]: ");
        switch (mode) {
            case 1 -> playlist.deleteFirst();
            case 2 -> playlist.deleteLast();
            case 3 -> {
                String key = readNonEmptyString("Masukkan judul lagu yang akan dihapus: ");
                playlist.deleteKey(key);
            }
            case 0, Integer.MIN_VALUE -> { }
            default -> System.out.println("[Error] Pilihan mode hapus tidak valid.");
        }
    }

    private void handleKontrolPlayer() {
        if (playlist.isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }

        System.out.println("\n--- Kontrol Player ---");
        System.out.println("1. Play (Putar Lagu Aktif)");
        System.out.println("2. Next (Lagu Berikutnya)");
        System.out.println("3. Previous (Lagu Sebelumnya)");
        System.out.println("0. Kembali");

        int aksi = readInt("Pilih aksi [0-3]: ");
        switch (aksi) {
            case 1 -> playlist.play();
            case 2 -> playlist.nextSong();
            case 3 -> playlist.prevSong();
            case 0, Integer.MIN_VALUE -> { }
            default -> System.out.println("[Error] Aksi player tidak valid.");
        }
    }

    private void handleTampilkanPlaylist() {
        if (playlist.isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }

        System.out.println("\n--- Tampilkan Playlist ---");
        System.out.println("1. Arah Maju (first -> last)");
        System.out.println("2. Arah Mundur (last -> first)");
        System.out.println("0. Kembali");

        int arah = readInt("Pilih arah tampil [0-2]: ");
        switch (arah) {
            case 1 -> playlist.displayForward();
            case 2 -> playlist.displayBackward();
            case 0, Integer.MIN_VALUE -> { }
            default -> System.out.println("[Error] Pilihan arah tidak valid.");
        }
    }

    private void handleCariLagu() {
        if (playlist.isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }
        String query = readNonEmptyString("Masukkan judul lagu yang dicari: ");
        SongNode found = playlist.find(query);
        if (found != null) {
            System.out.print("Putar lagu ini sekarang? (y/n): ");
            if (scanner.hasNextLine() && scanner.nextLine().trim().equalsIgnoreCase("y")) {
                playlist.playSong(found);
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "";
            }
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("[Error] Input tidak boleh kosong.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return Integer.MIN_VALUE;
            }
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Masukkan angka yang valid.");
            }
        }
    }
}
