package in.whiterobe.meditation;

public final class CollectionReferenceTest {
    private static int checks=0;
    private static void check(boolean result,String label){
        if(!result)throw new AssertionError(label);
        checks++;
    }
    public static void main(String[] args){
        String authority="in.whiterobe.meditation.debug.audio";
        String root="celebration:"+"a".repeat(64);
        String tree="content://"+authority+"/tree/"+root.replace(":","%3A");
        check(CollectionReference.matches(tree,authority,root),"tree URI");
        check(CollectionReference.matches(tree+"/document/"+root.replace(":","%3A")+"%3Atrack",authority,root),"track URI");
        check(CollectionReference.matches(tree+"/document/"+root.replace(":","%3A")+"/children",authority,root),"child listing");
        check(CollectionReference.matches(tree.replace("%3A",":"),authority,root),"unencoded colon variant");
        check(!CollectionReference.matches(tree+"b",authority,root),"exact collection ID");
        check(!CollectionReference.matches(tree.replace("celebration","gathering"),authority,root),"different category");
        check(!CollectionReference.matches(tree.replace(authority,authority+".other"),authority,root),"different authority");
        check(!CollectionReference.matches(tree.replace("content://","file://"),authority,root),"reject file URI");
        check(!CollectionReference.matches(tree.replace("/tree/","/document/"),authority,root),"reject non-tree URI");
        check(!CollectionReference.matches(tree.replace("%3A","%zz"),authority,root),"reject malformed URI");
        check(!CollectionReference.matches("Some filename "+tree,authority,root),"ignore text containing URI");
        check(!CollectionReference.matches(null,authority,root),"null");
        System.out.println(checks+" managed collection reference checks passed.");
    }
}
