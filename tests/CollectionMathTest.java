package in.whiterobe.meditation;

public final class CollectionMathTest {
    private static int checks=0;
    private static void check(boolean result,String label){
        if(!result)throw new AssertionError(label);
        checks++;
    }
    public static void main(String[] args){
        long reserve=CollectionMath.RESERVE;
        check(CollectionMath.add(0,0)==0,"zero");
        check(CollectionMath.add(1,2)==3,"normal sum");
        check(CollectionMath.add(Long.MAX_VALUE-1,1)==Long.MAX_VALUE,"maximum exact");
        check(CollectionMath.add(Long.MAX_VALUE-1,2)==Long.MAX_VALUE,"overflow saturated");
        check(CollectionMath.usable(0)==0,"zero storage");
        check(CollectionMath.usable(reserve-1)==0,"reserve protected");
        check(CollectionMath.usable(reserve)==0,"exact reserve");
        check(CollectionMath.usable(reserve+1)==1,"one available byte");
        check(CollectionMath.fits(reserve+10,10),"fits exact");
        check(!CollectionMath.fits(reserve+10,11),"one byte short");
        check(!CollectionMath.fits(reserve+10,-1),"unknown must be guarded incrementally");
        check(!CollectionMath.fits(Long.MAX_VALUE,Long.MAX_VALUE),"large selection respects reserve");
        boolean rejected=false;try{CollectionMath.add(-1,0);}catch(IllegalArgumentException e){rejected=true;}
        check(rejected,"reject invalid negative size");
        System.out.println(checks+" offline storage accounting checks passed.");
    }
}
