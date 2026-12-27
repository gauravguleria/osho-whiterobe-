import in.whiterobe.meditation.Rotation;
import java.util.*;
public class RotationTest {
    static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){
        eq(Rotation.choose(List.of("A","B","C"),""),0);
        eq(Rotation.choose(List.of("A","B","C"),"A"),1);
        eq(Rotation.choose(List.of("A","B","C"),"C"),0);
        eq(Rotation.choose(List.of("A","B","C"),"deleted"),0);
        eq(Rotation.next(0,1),0);
        eq(Rotation.chooseForDay(List.of("A","B","C"),"B",true),1);
        eq(Rotation.chooseForDay(List.of("A","B","C"),"B",false),2);
        eq(Rotation.chooseForDay(List.of("A","B","C"),"deleted",true),0);
        List<String> files=new ArrayList<>(List.of("Talk 10.mp3","Talk 2.mp3","Talk 1.mp3"));
        files.sort(Rotation::compareNames);
        eq(files,List.of("Talk 1.mp3","Talk 2.mp3","Talk 10.mp3"));
        eq(Rotation.compareVersions("v1.10.0","1.2.0"),1);
        eq(Rotation.compareVersions("1.0.0","v1.0.0"),0);
        eq(Rotation.compareVersions("1.0.0","2.0.0"),-1);
        try { Rotation.compareVersions("latest","1.0.0"); throw new AssertionError("invalid accepted"); } catch(IllegalArgumentException expected){}
        eq(Rotation.remaining(3000000,2999000),1000L);
        eq(Rotation.remaining(100,101),0L);
        eq(Rotation.clock(3000000),"50:00");
        boolean[] available={true,false,true};
        List<Integer> choices=Rotation.configuredCategories(List.of(0,1,2,0),available);
        eq(choices,List.of(0,2,0));
        eq(Rotation.closingCategory(choices,0,-1,false,available),0);
        eq(Rotation.closingCategory(choices,1,-1,false,available),2);
        eq(Rotation.closingCategory(choices,3,-1,false,available),0);
        eq(Rotation.closingCategory(choices,0,2,true,available),2);
        eq(Rotation.closingCategory(choices,0,2,false,available),0);
        eq(Rotation.closingCategory(choices,0,1,true,available),0);
        eq(Rotation.configuredCategories(List.of(0,1,2),new boolean[]{false,false,false}),List.of());
        System.out.println("25 playlist/version/closing checks passed.");
    }
}
