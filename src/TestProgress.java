public class TestProgress {
    public static void main(String[] args) {
        CircularDoublyPlaylist playlist = new CircularDoublyPlaylist();
        playlist.insertFirst("Lagu 1", "Artis A", "03:20");
        playlist.insertLast("Lagu 2", "Artis B", "04:05");
        playlist.insertLast("Lagu 3", "Artis C", "02:50");

        playlist.displayForward();
        playlist.play();
        playlist.nextSong();
        playlist.nextSong();
        playlist.nextSong(); // membuktikan circular kembali ke Lagu 1
    }
}