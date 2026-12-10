// Menyimpan judul, artis, durasi, serta pointer next dan prev

public class SongNode {
    public String title;
    public String artist;
    public String duration;
    public SongNode next;
    public SongNode prev;

    public SongNode(String title, String artist, String duration) {
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.next = null;
        this.prev = null;
    }

    // Mengembalikan ringkasan info lagu dalam format mudah dibaca
    public String getInfo() {
        return title + " - " + artist + " (" + duration + ")";
    }
}
