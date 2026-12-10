// Struktur data Circular Doubly Linked List untuk mengelola playlist musik

public class CircularDoublyPlaylist {

    private SongNode first;
    private SongNode last;
    private SongNode current;
    private int count;
    private final AudioPlayer audioPlayer;

    public CircularDoublyPlaylist() {
        this(new AudioPlayer());
    }

    public CircularDoublyPlaylist(AudioPlayer audioPlayer) {
        this.first = null;
        this.last = null;
        this.current = null;
        this.count = 0;
        this.audioPlayer = audioPlayer;
    }

    public boolean isEmpty() {
        return first == null;
    }

    public int size() {
        return count;
    }

    public SongNode getFirst() {
        return first;
    }

    public SongNode getLast() {
        return last;
    }

    public SongNode getCurrent() {
        return current;
    }

    public AudioPlayer getAudioPlayer() {
        return audioPlayer;
    }

    private void initSingleNode(SongNode newNode) {
        first = last = current = newNode;
        newNode.next = newNode;
        newNode.prev = newNode;
        count = 1;
    }

    // Menambahkan lagu di awal playlist
    public void insertFirst(String title, String artist, String duration) {
        insertFirst(title, artist, duration, null);
    }

    public void insertFirst(String title, String artist, String duration, String filePath) {
        SongNode newNode = new SongNode(title, artist, duration, filePath);
        if (isEmpty()) {
            initSingleNode(newNode);
        } else {
            newNode.next = first;
            newNode.prev = last;
            first.prev = newNode;
            last.next = newNode;
            first = newNode;
            count++;
        }
        System.out.println("[Berhasil] Lagu \"" + title + "\" ditambahkan di awal playlist.");
    }

    // Menambahkan lagu di akhir playlist
    public void insertLast(String title, String artist, String duration) {
        insertLast(title, artist, duration, null);
    }

    public void insertLast(String title, String artist, String duration, String filePath) {
        SongNode newNode = new SongNode(title, artist, duration, filePath);
        if (isEmpty()) {
            initSingleNode(newNode);
        } else {
            newNode.prev = last;
            newNode.next = first;
            last.next = newNode;
            first.prev = newNode;
            last = newNode;
            count++;
        }
        System.out.println("[Berhasil] Lagu \"" + title + "\" ditambahkan di akhir playlist.");
    }

    // Menyisipkan lagu baru setelah lagu dengan judul keyTitle
    public boolean insertAfter(String keyTitle, String title, String artist, String duration) {
        return insertAfter(keyTitle, title, artist, duration, null);
    }

    public boolean insertAfter(String keyTitle, String title, String artist, String duration, String filePath) {
        if (isEmpty()) {
            System.out.println("[Gagal] Playlist masih kosong, tidak ada lagu \"" + keyTitle + "\".");
            return false;
        }

        SongNode target = findNodeSilent(keyTitle);
        if (target == null) {
            System.out.println("[Gagal] Lagu referensi \"" + keyTitle + "\" tidak ditemukan.");
            return false;
        }

        SongNode newNode = new SongNode(title, artist, duration, filePath);
        newNode.next = target.next;
        newNode.prev = target;
        target.next.prev = newNode;
        target.next = newNode;

        if (target == last) {
            last = newNode;
        }
        count++;
        System.out.println("[Berhasil] Lagu \"" + title + "\" ditambahkan setelah \"" + target.title + "\".");
        return true;
    }

    // Menghapus lagu pertama
    public SongNode deleteFirst() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return null;
        }
        SongNode removed = first;
        unlinkNode(removed);
        System.out.println("[Berhasil] Lagu pertama \"" + removed.title + "\" dihapus.");
        return removed;
    }

    // Menghapus lagu terakhir
    public SongNode deleteLast() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return null;
        }
        SongNode removed = last;
        unlinkNode(removed);
        System.out.println("[Berhasil] Lagu terakhir \"" + removed.title + "\" dihapus.");
        return removed;
    }

    // Menghapus lagu berdasarkan judul
    public boolean deleteKey(String keyTitle) {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return false;
        }

        SongNode target = findNodeSilent(keyTitle);
        if (target == null) {
            System.out.println("[Gagal] Lagu \"" + keyTitle + "\" tidak ditemukan.");
            return false;
        }

        unlinkNode(target);
        System.out.println("[Berhasil] Lagu \"" + target.title + "\" berhasil dihapus.");
        return true;
    }

    private void unlinkNode(SongNode target) {
        if (first == last) {
            audioPlayer.stop();
            first = last = current = null;
            count = 0;
            return;
        }

        if (target == current) {
            audioPlayer.stop();
            current = (target == last && target != first) ? target.prev : target.next;
            if (current == target) {
                current = target.next;
            }
        }

        target.prev.next = target.next;
        target.next.prev = target.prev;

        if (target == first) {
            first = target.next;
        }
        if (target == last) {
            last = target.prev;
        }
        target.next = null;
        target.prev = null;
        count--;
    }

    private SongNode findNodeSilent(String keyTitle) {
        if (isEmpty() || keyTitle == null || keyTitle.trim().isEmpty()) {
            return null;
        }
        String query = keyTitle.trim();
        SongNode temp = first;
        do {
            if (temp.title.equalsIgnoreCase(query)) {
                return temp;
            }
            temp = temp.next;
        } while (temp != first);
        return null;
    }

    // Mencari lagu berdasarkan judul dan menampilkan hasilnya
    public SongNode find(String keyTitle) {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return null;
        }
        SongNode found = findNodeSilent(keyTitle);
        if (found != null) {
            String audioInfo = found.hasAudioFile() ? " [Audio: " + found.filePath + "]" : " [Tanpa Audio]";
            System.out.println("[Ditemukan] " + found.getInfo() + audioInfo);
        } else {
            System.out.println("[Tidak Ditemukan] Lagu \"" + keyTitle + "\" tidak ada dalam playlist.");
        }
        return found;
    }

    public String getCurrentSongInfo() {
        if (current == null) {
            return "Belum ada lagu diputar";
        }
        return current.getInfo();
    }

    public void play() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }
        playCurrentNode("Sedang memutar: ");
    }

    public boolean playSong(SongNode target) {
        if (isEmpty() || target == null) {
            return false;
        }
        current = target;
        playCurrentNode("Sedang memutar: ");
        return true;
    }

    public void pauseOrResume() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }
        if (audioPlayer.pauseOrResume()) {
            String state = audioPlayer.isPaused() ? "Dijeda (Paused): " : "Dilanjutkan (Playing): ";
            System.out.println(state + current.getInfo());
        }
    }

    public void stopAudio() {
        audioPlayer.stop();
        System.out.println("[Player] Pemutaran dihentikan.");
    }

    public void nextSong() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }
        current = current.next;
        playCurrentNode("Next -> Sedang memutar: ");
        if (current == first && first != last) {
            System.out.println("   (Circular: kembali ke lagu pertama)");
        }
    }

    public void prevSong() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }
        current = current.prev;
        playCurrentNode("Prev -> Sedang memutar: ");
        if (current == last && first != last) {
            System.out.println("   (Circular: melompat ke lagu terakhir)");
        }
    }

    private void playCurrentNode(String prefix) {
        System.out.println(prefix + current.getInfo());
        if (current.hasAudioFile()) {
            boolean started = audioPlayer.play(current.filePath);
            if (started) {
                System.out.println("   [Audio aktif via " + audioPlayer.getBackendName() + ": " + current.filePath + "]");
            }
        } else {
            audioPlayer.stop();
            System.out.println("   [Info: Lagu ini belum terhubung ke file audio]");
        }
    }

    // Menampilkan seluruh lagu dari first ke last menggunakan do-while
    public void displayForward() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }
        System.out.println("--- Daftar Playlist (Maju) ---");
        SongNode temp = first;
        int nomor = 1;
        do {
            String marker = (temp == current) ? " <-- [Now Playing]" : "";
            String audioTag = temp.hasAudioFile() ? " [Audio]" : "";
            System.out.println(nomor + ". " + temp.getInfo() + audioTag + marker);
            temp = temp.next;
            nomor++;
        } while (temp != first);
    }

    // Menampilkan seluruh lagu dari last ke first menggunakan do-while
    public void displayBackward() {
        if (isEmpty()) {
            System.out.println("Playlist masih kosong.");
            return;
        }
        System.out.println("--- Daftar Playlist (Mundur) ---");
        SongNode temp = last;
        int nomor = 1;
        do {
            String marker = (temp == current) ? " <-- [Now Playing]" : "";
            String audioTag = temp.hasAudioFile() ? " [Audio]" : "";
            System.out.println(nomor + ". " + temp.getInfo() + audioTag + marker);
            temp = temp.prev;
            nomor++;
        } while (temp != last);
    }

    public void shutdown() {
        audioPlayer.stop();
    }
}
