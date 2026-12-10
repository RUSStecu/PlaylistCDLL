import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

// Aplikasi CLI interaktif untuk pemutar musik berbasis Circular Doubly Linked List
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
        printBanner();
        offerDemoLoad();

        int pilihan;
        do {
            showMenu();
            pilihan = readInt("Pilih menu [0-5]: ");
            if (pilihan == Integer.MIN_VALUE) {
                pilihan = 0;
            }
            handleInput(pilihan);
        } while (pilihan != 0);

        playlist.shutdown();
        scanner.close();
    }

    private void printBanner() {
        System.out.println("====================================================");
        System.out.println("      MUSIC PLAYLIST PLAYER (CDLL + CLI AUDIO)      ");
        System.out.println("====================================================");
    }

    private void offerDemoLoad() {
        System.out.print("Muat 3 lagu demo ber-audio dari folder audio/? (y/n): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String jawab = scanner.nextLine().trim();
        if (jawab.equalsIgnoreCase("y") || jawab.equalsIgnoreCase("ya")) {
            loadDemoTracks();
        }
    }

    private void showMenu() {
        System.out.println("\n----------------------------------------------------");
        System.out.println("Now Playing : " + playlist.getCurrentSongInfo());
        System.out.println("Status Audio: " + playlist.getAudioPlayer().getStatusLabel()
                + " | Total Lagu: " + playlist.size());
        System.out.println("----------------------------------------------------");
        System.out.println("1. Tambah Lagu");
        System.out.println("2. Hapus Lagu");
        System.out.println("3. Kontrol Player (Play / Next / Prev / Pause / Stop)");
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
        System.out.println("4. Muat 3 Lagu Demo Bawaan (audio/)");
        System.out.println("5. Import Semua File Audio dari Folder (.mp3/.wav/dll)");
        System.out.println("0. Kembali");

        int mode = readInt("Pilih mode tambah [0-5]: ");
        if (mode == 0 || mode == Integer.MIN_VALUE) {
            return;
        }
        if (mode == 4) {
            loadDemoTracks();
            return;
        }
        if (mode == 5) {
            importAudioFolder();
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
        String filePath = readOptionalAudioPath();

        switch (mode) {
            case 1 -> playlist.insertFirst(title, artist, duration, filePath);
            case 2 -> playlist.insertLast(title, artist, duration, filePath);
            case 3 -> playlist.insertAfter(keyTitle, title, artist, duration, filePath);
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
        System.out.println("4. Pause / Resume Audio");
        System.out.println("5. Stop Audio");
        System.out.println("0. Kembali");

        int aksi = readInt("Pilih aksi [0-5]: ");
        switch (aksi) {
            case 1 -> playlist.play();
            case 2 -> playlist.nextSong();
            case 3 -> playlist.prevSong();
            case 4 -> playlist.pauseOrResume();
            case 5 -> playlist.stopAudio();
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

    private void loadDemoTracks() {
        File audioDir = resolveAudioDirectory();
        String base = (audioDir != null) ? audioDir.getPath() + File.separator : "audio" + File.separator;
        playlist.insertLast("Senja Lo-Fi", "Studio Demo", "00:10", base + "senja_lofi.wav");
        playlist.insertLast("Arcade Pulse", "Chip Synth", "00:07", base + "arcade_pulse.wav");
        playlist.insertLast("Sunrise Chords", "Morning Keys", "00:10", base + "sunrise_chords.wav");
    }

    private void importAudioFolder() {
        System.out.print("Masukkan path folder musik (kosongkan untuk folder audio/): ");
        String input = scanner.hasNextLine() ? stripQuotes(scanner.nextLine().trim()) : "";
        File dir = input.isEmpty() ? resolveAudioDirectory() : new File(input);
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            System.out.println("[Error] Folder tidak ditemukan.");
            return;
        }

        File[] files = dir.listFiles((d, name) -> isSupportedAudioName(name));
        if (files == null || files.length == 0) {
            System.out.println("[Info] Tidak ada file audio (.mp3/.wav/.flac/.ogg/.m4a) di folder tersebut.");
            return;
        }

        Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        int added = 0;
        for (File f : files) {
            String title = stripExtension(f.getName());
            playlist.insertLast(title, "Local File", "--:--", f.getAbsolutePath());
            added++;
        }
        System.out.println("[Berhasil] " + added + " file audio berhasil diimpor dari " + dir.getPath());
    }

    private File resolveAudioDirectory() {
        File local = new File("audio");
        if (local.exists() && local.isDirectory()) {
            return local;
        }
        File parent = new File("../audio");
        if (parent.exists() && parent.isDirectory()) {
            return parent;
        }
        return null;
    }

    private boolean isSupportedAudioName(String name) {
        String lower = name.toLowerCase();
        return lower.endsWith(".mp3")
                || lower.endsWith(".wav")
                || lower.endsWith(".flac")
                || lower.endsWith(".ogg")
                || lower.endsWith(".m4a")
                || lower.endsWith(".aac")
                || lower.endsWith(".opus");
    }

    private String stripExtension(String fileName) {
        int idx = fileName.lastIndexOf('.');
        return (idx > 0) ? fileName.substring(0, idx) : fileName;
    }

    private String readOptionalAudioPath() {
        while (true) {
            System.out.print("Path file audio (.mp3/.wav, Enter jika tidak ada): ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String raw = stripQuotes(scanner.nextLine().trim());
            if (raw.isEmpty()) {
                return null;
            }
            File f = new File(raw);
            if (f.exists() && f.isFile()) {
                return f.getAbsolutePath();
            }
            System.out.println("[Peringatan] File tidak ditemukan di: " + raw);
            System.out.print("Tetap simpan tanpa file yang valid, atau coba lagi? (coba/lewati): ");
            if (scanner.hasNextLine() && scanner.nextLine().trim().equalsIgnoreCase("lewati")) {
                return null;
            }
        }
    }

    private String stripQuotes(String text) {
        if ((text.startsWith("\"") && text.endsWith("\""))
                || (text.startsWith("'") && text.endsWith("'"))) {
            if (text.length() >= 2) {
                return text.substring(1, text.length() - 1).trim();
            }
        }
        return text;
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
