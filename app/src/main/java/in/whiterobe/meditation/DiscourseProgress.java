package in.whiterobe.meditation;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

/** Independent, deterministic series cursor selection. */
final class DiscourseProgress {
    private DiscourseProgress(){}
    static int preferredIndex(List<String> ids,String latest,boolean cursorFinished,Predicate<String> completed,ToLongFunction<String> offset){
        if(ids.isEmpty())return 0;
        int at=ids.indexOf(latest);
        if(at>=0){
            String cursor=ids.get(at);
            if(!cursorFinished||!completed.test(cursor)||offset.applyAsLong(cursor)>0)return at;
            for(int i=at+1;i<ids.size();i++)if(!completed.test(ids.get(i)))return i;
        }
        for(int i=0;i<ids.size();i++)if(!completed.test(ids.get(i)))return i;
        return 0;
    }
    static int followingIndex(int current,int size){return current>=0&&current<size-1?current+1:-1;}
}
