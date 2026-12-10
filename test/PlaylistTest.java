import java.io.File;
import java.util.ArrayList;
import java.util.List;

// Pengujian lengkap struktur data CircularDoublyPlaylist dan integrasi AudioPlayer
public class PlaylistTest {

    static class SpyAudioPlayer extends AudioPlayer {
        final List<String> playedFiles = new ArrayList<>();
        int stopCount = 0;
        boolean mockPlaying = false;
        boolean mockPaused = false;

        SpyAudioPlayer() {
            super(false);
        }

        @Override
        public synchronized boolean play(String filePath) {
            playedFiles.add(filePath);
            mockPlaying = true;
            mockPaused = false;
            return true;
        }

        @Override
        public synchronized boolean pauseOrResume() {
            if (!mockPlaying) {
                return false;
            }
            mockPaused = !mockPaused;
            return true;
        }

        @Override
        public synchronized void stop() {
            stopCount++;
            mockPlaying = false;
            mockPaused = false;
        }

        @Override
        public synchronized boolean isActive() {
            return mockPlaying;
        }

        @Override
        public synchronized boolean isPlaying() {
            return mockPlaying && !mockPaused;
        }

        @Override
        public synchronized boolean isPaused() {
            return mockPlaying && mockPaused;
        }
    }

    private static int passed = 0;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
        passed++;
    }

    private static void assertCircularInvariants(CircularDoublyPlaylist pl, String... expectedTitles) {
        check(pl.size() == expectedTitles.length, "size must match expected count");
        if (expectedTitles.length == 0) {
            check(pl.isEmpty(), "empty playlist should report isEmpty=true");
            check(pl.getFirst() == null && pl.getLast() == null && pl.getCurrent() == null,
                    "empty playlist pointers must all be null");
            return;
        }

        check(!pl.isEmpty(), "non-empty playlist should report isEmpty=false");
        check(pl.getFirst().prev == pl.getLast(), "first.prev must point to last");
        check(pl.getLast().next == pl.getFirst(), "last.next must point to first");

        SongNode fwd = pl.getFirst();
        for (int i = 0; i < expectedTitles.length; i++) {
            check(fwd.title.equals(expectedTitles[i]),
                    "forward index " + i + " expected " + expectedTitles[i] + " got " + fwd.title);
            check(fwd.next.prev == fwd, "next.prev symmetry broken at " + fwd.title);
            check(fwd.prev.next == fwd, "prev.next symmetry broken at " + fwd.title);
            fwd = fwd.next;
        }
        check(fwd == pl.getFirst(), "forward traversal must loop back to first");

        SongNode bwd = pl.getLast();
        for (int i = expectedTitles.length - 1; i >= 0; i--) {
            check(bwd.title.equals(expectedTitles[i]),
                    "backward index " + i + " expected " + expectedTitles[i] + " got " + bwd.title);
            bwd = bwd.prev;
        }
        check(bwd == pl.getLast(), "backward traversal must loop back to last");
    }

    public static void main(String[] args) throws Exception {
        testEmptyPlaylist();
        testInsertOperations();
        testNavigationAndCircularWrap();
        testDeleteOperationsAndEdgeCases();
        testFindCaseInsensitive();
        testAudioIntegrationWithSpy();
        testRealAudioPlayerSmoke();

        System.out.println("\n========================================");
        System.out.println("ALL TESTS PASSED! Total assertions: " + passed);
        System.out.println("========================================");
    }

    private static void testEmptyPlaylist() {
        SpyAudioPlayer spy = new SpyAudioPlayer();
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist(spy);
        assertCircularInvariants(pl);
        check(pl.deleteFirst() == null, "deleteFirst on empty returns null");
        check(pl.deleteLast() == null, "deleteLast on empty returns null");
        check(!pl.deleteKey("Any"), "deleteKey on empty returns false");
        check(!pl.insertAfter("Any", "X", "Y", "01:00"), "insertAfter on empty returns false");
        check(pl.find("Any") == null, "find on empty returns null");
        pl.play();
        pl.nextSong();
        pl.prevSong();
        pl.displayForward();
        pl.displayBackward();
        check(spy.playedFiles.isEmpty(), "empty playlist should not play audio");
    }

    private static void testInsertOperations() {
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist(new SpyAudioPlayer());
        pl.insertFirst("B", "Artist B", "03:00");
        assertCircularInvariants(pl, "B");
        check(pl.getCurrent().title.equals("B"), "first inserted node becomes current");

        pl.insertFirst("A", "Artist A", "02:30");
        assertCircularInvariants(pl, "A", "B");

        pl.insertLast("D", "Artist D", "04:00");
        assertCircularInvariants(pl, "A", "B", "D");

        check(pl.insertAfter("B", "C", "Artist C", "03:15"), "insertAfter middle succeeds");
        assertCircularInvariants(pl, "A", "B", "C", "D");

        check(pl.insertAfter("D", "E", "Artist E", "05:00"), "insertAfter last succeeds");
        assertCircularInvariants(pl, "A", "B", "C", "D", "E");
        check(pl.getLast().title.equals("E"), "insertAfter last must update last pointer");

        check(!pl.insertAfter("NO_SUCH_SONG", "Z", "Art", "01:00"), "insertAfter missing key returns false");
        assertCircularInvariants(pl, "A", "B", "C", "D", "E");
    }

    private static void testNavigationAndCircularWrap() {
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist(new SpyAudioPlayer());
        pl.insertLast("Lagu 1", "A", "01:00");
        pl.insertLast("Lagu 2", "B", "02:00");
        pl.insertLast("Lagu 3", "C", "03:00");

        check(pl.getCurrent().title.equals("Lagu 1"), "initial current is Lagu 1");
        pl.prevSong();
        check(pl.getCurrent().title.equals("Lagu 3"), "prev from first wraps to last");
        pl.nextSong();
        check(pl.getCurrent().title.equals("Lagu 1"), "next from last wraps to first");
        pl.nextSong();
        check(pl.getCurrent().title.equals("Lagu 2"), "next moves to Lagu 2");
        pl.prevSong();
        check(pl.getCurrent().title.equals("Lagu 1"), "prev moves back to Lagu 1");
    }

    private static void testDeleteOperationsAndEdgeCases() {
        SpyAudioPlayer spy = new SpyAudioPlayer();
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist(spy);
        pl.insertLast("S1", "A", "01:00");
        pl.insertLast("S2", "B", "02:00");
        pl.insertLast("S3", "C", "03:00");
        pl.insertLast("S4", "D", "04:00");

        // Delete middle
        check(pl.deleteKey("S2"), "delete middle S2");
        assertCircularInvariants(pl, "S1", "S3", "S4");

        // Delete current (S1 == first)
        check(pl.getCurrent().title.equals("S1"), "current is S1 before deleteFirst");
        SongNode removedFirst = pl.deleteFirst();
        check(removedFirst != null && removedFirst.title.equals("S1"), "deleteFirst returns S1");
        check(pl.getCurrent().title.equals("S3"), "current moves to S3 after deleting S1");
        assertCircularInvariants(pl, "S3", "S4");

        // Move current to last (S4) and deleteLast
        pl.nextSong();
        check(pl.getCurrent().title.equals("S4"), "current is S4");
        SongNode removedLast = pl.deleteLast();
        check(removedLast != null && removedLast.title.equals("S4"), "deleteLast returns S4");
        check(pl.getCurrent().title.equals("S3"), "current moves safely to S3 after deleting S4");
        assertCircularInvariants(pl, "S3");

        // Delete nonexistent key
        check(!pl.deleteKey("MISSING"), "deleteKey missing returns false");
        assertCircularInvariants(pl, "S3");

        // Delete single remaining node
        check(pl.deleteKey("s3"), "deleteKey case-insensitive on single remaining node");
        assertCircularInvariants(pl);
    }

    private static void testFindCaseInsensitive() {
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist(new SpyAudioPlayer());
        pl.insertLast("Senja Lo-Fi", "Demo", "00:10");
        pl.insertLast("Arcade Pulse", "Chip", "00:07");

        SongNode found = pl.find("  arcade pulse ");
        check(found != null && found.title.equals("Arcade Pulse"), "find matches case-insensitive trimmed");
        check(pl.find("Unknown") == null, "find returns null when missing");
    }

    private static void testAudioIntegrationWithSpy() {
        SpyAudioPlayer spy = new SpyAudioPlayer();
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist(spy);
        pl.insertLast("Track 1", "Art", "00:10", "audio/senja_lofi.wav");
        pl.insertLast("Track 2", "Art", "00:07", "audio/arcade_pulse.wav");
        pl.insertLast("Track 3 NoAudio", "Art", "01:00");

        pl.play();
        check(spy.playedFiles.size() == 1 && spy.playedFiles.get(0).equals("audio/senja_lofi.wav"),
                "play() triggers audio for Track 1");

        pl.pauseOrResume();
        check(spy.isPaused(), "pauseOrResume pauses active audio");
        pl.pauseOrResume();
        check(spy.isPlaying(), "second pauseOrResume resumes audio");

        pl.nextSong();
        check(spy.playedFiles.size() == 2 && spy.playedFiles.get(1).equals("audio/arcade_pulse.wav"),
                "nextSong() plays Track 2 audio");

        pl.nextSong();
        check(spy.playedFiles.size() == 2 && !spy.isActive(),
                "switching to song without audio stops previous audio");

        pl.prevSong();
        check(spy.playedFiles.size() == 3 && spy.playedFiles.get(2).equals("audio/arcade_pulse.wav"),
                "prevSong() resumes Track 2 audio");

        pl.deleteKey("Track 2");
        check(!spy.isActive(), "deleting currently playing song stops audio");
    }

    private static void testRealAudioPlayerSmoke() throws Exception {
        File sample = new File("audio/senja_lofi.wav");
        check(sample.exists(), "sample audio file audio/senja_lofi.wav must exist");

        AudioPlayer player = new AudioPlayer(true);
        boolean started = player.play(sample.getPath());
        check(started, "AudioPlayer should start playing sample WAV");
        Thread.sleep(450);
        check(player.isPlaying(), "AudioPlayer should report playing after 450ms");

        boolean pausedOk = player.pauseOrResume();
        check(pausedOk && player.isPaused(), "AudioPlayer should pause cleanly");

        boolean resumedOk = player.pauseOrResume();
        check(resumedOk && player.isPlaying(), "AudioPlayer should resume cleanly");

        player.stop();
        check(!player.isActive() && !player.isPlaying(), "AudioPlayer should stop cleanly");
    }
}
