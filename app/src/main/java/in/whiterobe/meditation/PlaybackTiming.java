package in.whiterobe.meditation;

/** Counts audio played, rather than audio skipped by an interactive seek. */
final class PlaybackTiming {
    private long played,anchor;
    void reset(){played=0;anchor=0;}
    void anchor(long position){anchor=Math.max(0,position);}
    long elapsed(long position){return played+Math.max(0,position-anchor);}
    void settle(long position){played=elapsed(position);anchor(position);}
    static long clampSeek(long requested,long length){
        // Never seek exactly to EOF; allow the player to finish naturally.
        return Math.max(0,Math.min(requested,Math.max(0,length-1)));
    }
}
