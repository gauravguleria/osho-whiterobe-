package in.whiterobe.meditation;
public final class AppearanceTest {
    static void expect(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        expect(!Appearance.dark("light",true),"Light ignores system");
        expect(Appearance.dark("dark",false),"Dark ignores system");
        expect(Appearance.dark("system",true),"System night");
        expect(!Appearance.dark("system",false),"System day");
        expect(Appearance.index("invalid")==2,"Invalid preference follows system");
        Appearance light=new Appearance(false),dark=new Appearance(true);
        expect(light.background==0xfffaf9f5&&dark.background==0xff121411,"Stitch backgrounds");
        expect(light.primary==0xff264227&&dark.primary==0xffaecfa9,"Stitch primary accents");
        expect(light.text!=light.background&&dark.text!=dark.background,"Text contrast");
        for(String locale:new String[]{"hi","ru"})for(String label:Appearance.LABELS)expect(!UiText.tr(locale,label).equals(label),"Theme translation "+locale+" "+label);
        System.out.println("14 theme preference, palette and translation checks passed.");
    }
}
