package in.whiterobe.meditation;

import java.util.*;

public class DiscourseProgressTest {
    public static void main(String[] args) {
        List<String> ids=Arrays.asList("01","02","03","04");
        Set<String> done=new HashSet<>();Map<String,Long> offsets=new HashMap<>();
        check(preferred(ids,"",done,offsets)==0);
        done.add("01");check(preferred(ids,"01",done,offsets)==1);
        offsets.put("02",15700L);check(preferred(ids,"02",done,offsets)==1);
        done.add("02");offsets.remove("02");check(preferred(ids,"02",done,offsets)==2);
        done.add("04");check(preferred(ids,"04",done,offsets)==2); // skipped talk remains available
        check(preferred(ids,"removed",done,offsets)==2);
        done.add("03");check(preferred(ids,"04",done,offsets)==0);
        offsets.put("03",1000L);check(preferred(ids,"03",done,offsets)==2); // resume replay
        offsets.remove("03");check(DiscourseProgress.preferredIndex(ids,"03",false,done::contains,id->0)==2); // completed talk replay paused at zero
        check(preferred(Collections.emptyList(),"",done,offsets)==0);
        check(DiscourseProgress.followingIndex(0,4)==1);
        check(DiscourseProgress.followingIndex(3,4)==-1);
        check(DiscourseProgress.followingIndex(0,0)==-1);
        check(DiscourseProgress.followingIndex(-1,4)==-1);
        System.out.println("14 standalone discourse progress checks passed.");
    }
    static int preferred(List<String> ids,String latest,Set<String> done,Map<String,Long> offsets){
        return DiscourseProgress.preferredIndex(ids,latest,done.contains(latest)&&offsets.getOrDefault(latest,0L)==0,done::contains,id->offsets.getOrDefault(id,0L));
    }
    static void check(boolean condition){if(!condition)throw new AssertionError("Discourse progress check failed");}
}
