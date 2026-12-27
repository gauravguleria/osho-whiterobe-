package in.whiterobe.meditation;
public final class PlaybackTimingTest {
    private static int checks=0;
    private static void eq(long expected,long actual){checks++;if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        PlaybackTiming t=new PlaybackTiming();t.reset();t.anchor(60000);
        eq(0,t.elapsed(60000));eq(10000,t.elapsed(70000));
        t.settle(70000);t.anchor(2400000); // forward seek from 1:10 to 40:00
        eq(10000,t.elapsed(2400000));eq(20000,t.elapsed(2410000));
        t.settle(2410000);t.anchor(30000); // backward seek
        eq(20000,t.elapsed(30000));eq(25000,t.elapsed(35000));
        t.settle(35000);t.anchor(0); // next discourse file
        eq(25000,t.elapsed(0));eq(30000,t.elapsed(5000));
        t.reset();t.anchor(0);eq(0,t.elapsed(0));
        eq(0,PlaybackTiming.clampSeek(-10,1000));
        eq(500,PlaybackTiming.clampSeek(500,1000));
        eq(999,PlaybackTiming.clampSeek(1000,1000));eq(0,PlaybackTiming.clampSeek(1000,0));
        System.out.println(checks+" seek/budget checks passed.");
    }
}
