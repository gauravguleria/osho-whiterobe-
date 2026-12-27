package in.whiterobe.meditation;

import java.util.List;
import java.util.Locale;

/** Pure, deterministic playlist utilities. */
public final class Rotation {
    private Rotation() {}
    public static int next(int previous, int count) {
        if (count < 1) throw new IllegalArgumentException("Empty source");
        return Math.floorMod(previous + 1, count);
    }
    public static int choose(List<String> ids, String previous) {
        if (ids.isEmpty()) throw new IllegalArgumentException("Empty source");
        return next(ids.indexOf(previous), ids.size());
    }
    public static int chooseForDay(List<String> ids,String previous,boolean alreadyPlayedToday) {
        if(alreadyPlayedToday&&ids.contains(previous))return ids.indexOf(previous);
        return choose(ids,previous);
    }
    /** Effective closing schedule contains only categories with configured audio. */
    public static java.util.List<Integer> configuredCategories(java.util.List<Integer> sequence,boolean[] available){
        java.util.List<Integer> result=new java.util.ArrayList<>();
        for(int category:sequence)if(category>=0&&category<available.length&&available[category])result.add(category);
        return result;
    }
    public static int closingCategory(java.util.List<Integer> sequence,int nextIndex,int override,boolean manual,boolean[] available){
        if(manual&&override>=0&&override<available.length&&available[override])return override;
        if(sequence.isEmpty())throw new IllegalArgumentException("Set a valid closing rotation.");
        return sequence.get(Math.floorMod(nextIndex,sequence.size()));
    }
    public static int compareNames(String a, String b) {
        // Natural order (2 before 10), without integer overflow.
        int i=0,j=0;
        while(i<a.length() && j<b.length()) {
            char x=a.charAt(i),y=b.charAt(j);
            if(x>='0'&&x<='9'&&y>='0'&&y<='9') {
                int ei=i,ej=j;
                while(ei<a.length()&&a.charAt(ei)>='0'&&a.charAt(ei)<='9') ei++;
                while(ej<b.length()&&b.charAt(ej)>='0'&&b.charAt(ej)<='9') ej++;
                String p=a.substring(i,ei).replaceFirst("^0+(?!$)","");
                String q=b.substring(j,ej).replaceFirst("^0+(?!$)","");
                int c=Integer.compare(p.length(),q.length()); if(c==0)c=p.compareTo(q);
                if(c!=0)return c; i=ei;j=ej;
            } else {
                int c=Character.compare(Character.toLowerCase(x),Character.toLowerCase(y));
                if(c!=0)return c; i++;j++;
            }
        }
        int c=Integer.compare(a.length()-i,b.length()-j);
        return c==0?a.compareTo(b):c;
    }
    public static int compareVersions(String a,String b) {
        String[] aa=version(a),bb=version(b);
        for(int i=0;i<3;i++){int c=Long.compare(Long.parseLong(aa[i]),Long.parseLong(bb[i]));if(c!=0)return c;}
        return 0;
    }
    private static String[] version(String v){
        if(v==null||!v.matches("v?[0-9]{1,9}\\.[0-9]{1,9}\\.[0-9]{1,9}"))throw new IllegalArgumentException("Invalid version");
        return v.replaceFirst("^v","").split("\\.");
    }
    public static long remaining(long budget, long used) { return Math.max(0L,budget-Math.max(0L,used)); }
    public static String clock(long ms) {
        long seconds=Math.max(0,ms)/1000; return String.format(Locale.ROOT,"%d:%02d",seconds/60,seconds%60);
    }
}
