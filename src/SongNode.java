// Menyimpan judul, artis, durasi, path file audio, serta pointer next dan prev

public class SongNode {
    public String title;
    public String artist;
    public String duration;
    public String filePath;
    public SongNode next;
    public SongNode prev;

    public SongNode(String title, String artist, String duration) {
        this(title, artist, duration, null);
    }

    public SongNode(String title, String artist, String duration, String filePath) {
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.filePath = (filePath != null && !filePath.trim().isEmpty()) ? filePath.trim() : null;
        this.next = null;
        this.prev = null;
    }

    public boolean hasAudioFile() {
        return filePath != null && !filePath.trim().isEmpty();
    }

    // Mengembalikan ringkasan info lagu dalam format mudah dibaca
    public String getInfo() {
        return title + " - " + artist + " (" + duration + ")";
    }
}
