package in.whiterobe.meditation;
public final class UiTextTest {
    public static void main(String[] args){
        if(UiText.LANGUAGE_CODES.length!=UiText.LANGUAGE_NAMES.length)throw new AssertionError("Language registry mismatch");
        if(UiText.languageIndex("ru")!=2||!UiText.supported("xx").equals("en"))throw new AssertionError("Language fallback");
        if(!UiText.LANGUAGE_NAMES[UiText.languageIndex("ru")].equals("Русский (Russian)"))throw new AssertionError("Russian bilingual language label");
        String[] core={"Home","Library","History","Settings","Choose language","Start meditation","Audio position","Daily closing rotation","Edit rotation","Remove","Pause","Resume","Stop","Choose folder","Customize today","View release","View the signed update on the official GitHub release page.","Today","Appearance","Choose music folder","Today's session","Continue setup","Return to session","Skip current audio?","More languages","Show background portrait"};
        int checks=4;
        for(String code:new String[]{"hi","ru"})for(String label:core){
            if(UiText.tr(code,label).equals(label)||UiText.tr(code,label).isEmpty())throw new AssertionError("Missing "+code+" "+label);checks++;
        }
        if(!UiText.tr("ru","audio-1.mp3").equals("audio-1.mp3"))throw new AssertionError("File name changed");
        checks++;
        System.out.println(checks+" language coverage/fallback checks passed.");
    }
}
