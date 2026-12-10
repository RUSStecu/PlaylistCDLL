// Pengujian lengkap struktur data CircularDoublyPlaylist
public class PlaylistTest {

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

    public static void main(String[] args) {
        testEmptyPlaylist();
        testInsertOperations();
        testNavigationAndCircularWrap();
        testDeleteOperationsAndEdgeCases();
        testFindCaseInsensitive();

        System.out.println("\n========================================");
        System.out.println("ALL TESTS PASSED! Total assertions: " + passed);
        System.out.println("========================================");
    }

    private static void testEmptyPlaylist() {
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist();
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
    }

    private static void testInsertOperations() {
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist();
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
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist();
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
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist();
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
        CircularDoublyPlaylist pl = new CircularDoublyPlaylist();
        pl.insertLast("Lagu Pertama", "Artis A", "03:20");
        pl.insertLast("Lagu Kedua", "Artis B", "04:05");

        SongNode found = pl.find("  lagu kedua ");
        check(found != null && found.title.equals("Lagu Kedua"), "find matches case-insensitive trimmed");
        check(pl.find("Unknown") == null, "find returns null when missing");

        check(pl.playSong(found), "playSong switches current to found song");
        check(pl.getCurrent().title.equals("Lagu Kedua"), "current is now Lagu Kedua");
    }
}
