package in.whiterobe.meditation;

import java.net.URI;

/** URI ownership test for a particular managed collection, independent of Android. */
final class CollectionReference {
    private CollectionReference(){}

    static boolean matches(String value,String authority,String rootId){
        if(value==null||!value.startsWith("content://")||authority==null||rootId==null)return false;
        try{
            URI uri=URI.create(value);
            if(!"content".equals(uri.getScheme())||!authority.equals(uri.getAuthority()))return false;
            String path=uri.getPath();
            if(path==null)return false;
            String[] parts=path.split("/",-1);
            // Includes a root tree URI, child document, and children URI for
            // the same tree. Never matches a prefix or another authority.
            return parts.length>=3&&parts[0].isEmpty()&&"tree".equals(parts[1])&&rootId.equals(parts[2]);
        }catch(IllegalArgumentException e){return false;}
    }
}
