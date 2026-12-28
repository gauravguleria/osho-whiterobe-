package in.whiterobe.meditation;

/** Storage accounting independent of Android. */
final class CollectionMath {
    static final long RESERVE = 16L * 1024 * 1024;

    private CollectionMath() {}

    static long add(long a, long b) {
        if (a < 0 || b < 0) throw new IllegalArgumentException("Negative size");
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    static long usable(long free) {
        return free <= RESERVE ? 0 : free - RESERVE;
    }

    static boolean fits(long free, long bytes) {
        return bytes >= 0 && bytes <= usable(free);
    }
}
