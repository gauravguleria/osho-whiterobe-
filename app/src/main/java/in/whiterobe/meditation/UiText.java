package in.whiterobe.meditation;

import java.util.HashMap;
import java.util.Map;

/** Localized labels for the setup and everyday controls. File names are never translated. */
final class UiText {
    private static final Map<String,String> HINDI=new HashMap<>();
    static {
        String[][] pairs={
            {"Home","होम"},{"Library","संग्रह"},{"History","इतिहास"},{"Settings","सेटिंग्स"},
            {"Osho White Robe","ओशो व्हाइट रोब"},{"Evening meditation","संध्या ध्यान"},{"Today's meditation","आज का ध्यान"},
            {"Auto","स्वचालित"},{"Manual","मैनुअल"},{"Customize today","आज का क्रम बदलें"},{"Use Auto","स्वचालित मोड"},
            {"Start meditation","ध्यान शुरू करें"},{"Set up audio","ऑडियो सेट करें"},{"Preparing…","तैयारी हो रही है…"},
            {"Gathering music","स्वागत संगीत"},{"Celebration & silence","उत्सव और मौन"},{"Discourse & jokes","प्रवचन और चुटकुले"},
            {"Closing meditation","समापन ध्यान"},{"Music","संगीत"},{"Kirtan","कीर्तन"},{"Gibberish","गिबरिश"},
            {"Choose language","भाषा चुनें"},{"Welcome to White Robe","व्हाइट रोब में आपका स्वागत है"},
            {"Choose the language for your app.","ऐप की भाषा चुनें।"},
            {"Celebration music","उत्सव संगीत"},{"Osho discourse","ओशो प्रवचन"},
            {"Select the folder containing your music for dancing and silent meditation.","नृत्य और मौन ध्यान के संगीत का फ़ोल्डर चुनें।"},
            {"Choose a discourse series. The app remembers where you stop each day.","प्रवचन की श्रृंखला चुनें। ऐप हर दिन की स्थिति याद रखेगा।"},
            {"Choose one or more closing audio folders. You can change the rotation later.","समापन के एक या अधिक ऑडियो फ़ोल्डर चुनें। क्रम बाद में बदल सकते हैं।"},
            {"Optional music for people arriving before the meditation.","ध्यान से पहले आने वाले लोगों के लिए वैकल्पिक संगीत।"},
            {"Skip setup","सेटअप छोड़ें"},{"Skip this step","यह चरण छोड़ें"},{"Next","आगे"},{"Back","पीछे"},{"Finish","पूर्ण करें"},
            {"Choose folder","फ़ोल्डर चुनें"},{"Choose audio","ऑडियो चुनें"},{"Choose a single file","एक फ़ाइल चुनें"},
            {"Choose a folder","फ़ोल्डर चुनें"},{"Choose file","फ़ाइल चुनें"},{"Use folder rotation","फ़ोल्डर क्रम का उपयोग करें"},
            {"No audio selected","ऑडियो नहीं चुना गया"},{"Not set up yet","अभी सेट नहीं है"},{"Ready","तैयार"},
            {"Your audio library","आपका ऑडियो संग्रह"},{"Choose a section to change its audio.","ऑडियो बदलने के लिए एक भाग चुनें।"},
            {"Changes apply to today's session only.","बदलाव केवल आज के ध्यान पर लागू होंगे।"},
            {"Done","पूर्ण"},{"Save today's plan","आज का क्रम सहेजें"},{"Optional · Off","वैकल्पिक · बंद"},{"Off","बंद"},
            {"Include this stage","यह चरण शामिल करें"},{"Playback options","प्लेबैक विकल्प"},{"Change duration","समय बदलें"},
            {"Play full file","पूरी फ़ाइल चलाएँ"},{"Resume saved position","सहेजी गई स्थिति से चलाएँ"},{"Start from beginning","शुरुआत से चलाएँ"},
            {"Reset saved progress","सहेजी गई प्रगति रीसेट करें"},{"Add another audio","अन्य ऑडियो जोड़ें"},
            {"Silence","मौन"},{"Add silence","मौन जोड़ें"},{"Move up","ऊपर करें"},{"Move down","नीचे करें"},{"Remove","हटाएँ"},
            {"Closing order","समापन क्रम"},{"Rotate categories","श्रेणियों को बारी-बारी से चलाएँ"},{"Custom playlist","अपना प्लेलिस्ट"},
            {"Edit rotation","क्रम बदलें"},{"Add a category to the rotation.","क्रम में श्रेणी जोड़ें।"},
            {"Select at least one category.","कम से कम एक श्रेणी चुनें।"},{"Use a rotating schedule","बारी-बारी से चलाएँ"},
            {"Pause","रोकें"},{"Resume","फिर चलाएँ"},{"Stop","बंद करें"},{"Stop meditation?","ध्यान बंद करें?"},
            {"Discourse progress will be saved.","प्रवचन की प्रगति सहेजी जाएगी।"},{"Cancel","रद्द करें"},{"Save","सहेजें"},{"OK","ठीक है"},
            {"Selected","चुना गया"},{"From celebration into silence","उत्सव से मौन की ओर"},
            {"Playlists are stored on this device.","प्लेलिस्ट इसी डिवाइस पर रहती हैं।"},{"Play full file","पूरी फ़ाइल चलाएँ"},
            {"Language","भाषा"},{"Run setup again","सेटअप फिर शुरू करें"},{"Appearance","रूप"},
            {"Choose Osho portrait","ओशो का चित्र चुनें"},{"Restore default portrait","डिफ़ॉल्ट चित्र वापस लाएँ"},{"Photo credit","चित्र का श्रेय"},
            {"Meditation","ध्यान"},{"Application updates","ऐप अपडेट"},{"Check for updates","अपडेट जाँचें"},
            {"Automatically check on app launch","ऐप खुलने पर अपडेट जाँचें"},{"Official GitHub releases","आधिकारिक GitHub रिलीज़"},
            {"Troubleshooting","समस्या निवारण"},{"View / export logs","लॉग देखें / निर्यात करें"},{"Troubleshooting logs","समस्या निवारण लॉग"},
            {"Clear troubleshooting log","लॉग हटाएँ"},{"Report an issue","समस्या की रिपोर्ट करें"},{"Export","निर्यात करें"},{"Close","बंद करें"},
            {"Meditation history","ध्यान का इतिहास"},{"No meditation history yet.","अभी ध्यान का इतिहास नहीं है।"},
            {"Playback records and discourse positions are stored on this device.","प्लेबैक इतिहास और प्रवचन की स्थिति इसी डिवाइस पर रहती हैं।"},
            {"Manage audio & rotation","ऑडियो और क्रम प्रबंधित करें"},{"Save current profile","वर्तमान प्रोफ़ाइल सहेजें"},{"Load profile","प्रोफ़ाइल खोलें"},
            {"Open OshoWorld","ओशोवर्ल्ड खोलें"},{"Browse discourses on OshoWorld","ओशोवर्ल्ड पर प्रवचन देखें"},
            {"For authorized downloads, use the website and select the saved files here.","अनुमत डाउनलोड वेबसाइट से करें, फिर सहेजी गई फ़ाइलें यहाँ चुनें।"},
            {"All set","तैयार हैं"},{"Choose audio before starting.","ध्यान शुरू करने से पहले ऑडियो चुनें।"},
            {"Completed","पूर्ण"},{"Skipped","छोड़ा गया"},{"Playing","चल रहा है"},{"Paused","रुका हुआ"},
            {"Select audio","ऑडियो चुनें"},{"Change audio","ऑडियो बदलें"},{"Choose a folder for automatic rotation, or choose one file.","स्वचालित क्रम के लिए फ़ोल्डर चुनें या एक फ़ाइल चुनें।"},
            {"Enabled","चालू"},{"Today only","केवल आज"},{"Optional","वैकल्पिक"},{"Add music or silence","संगीत या मौन जोड़ें"},
            {"Choose a photo","चित्र चुनें"},{"English","English"},{"Hindi","हिन्दी"},{"Minutes","मिनट"},
            {"Use audio you have permission to play.","केवल वही ऑडियो उपयोग करें जिसे चलाने की अनुमति है।"},
            {"Start here","यहाँ से शुरू करें"},{"Step","चरण"},{"of","में से"},{"Change","बदलें"},
            {"Use today's selection only","केवल आज के लिए चुनें"},{"Audio","ऑडियो"},{"Full file","पूरी फ़ाइल"},
            {"Reset discourse progress?","प्रवचन की प्रगति रीसेट करें?"},{"The next play starts from the first file.","अगली बार पहली फ़ाइल से शुरू होगा।"},
            {"Reset","रीसेट करें"},{"Progress reset","प्रगति रीसेट हुई"},{"Playback duration","प्लेबैक की अवधि"},
            {"0 = full file. Silence requires at least 1 minute.","0 = पूरी फ़ाइल। मौन के लिए कम से कम 1 मिनट।"},
            {"Invalid duration","अमान्य अवधि"},{"Enter 0–600 minutes; silence needs at least 1.","0–600 मिनट लिखें; मौन के लिए कम से कम 1 मिनट।"},
            {"Use a portrait you own or have permission to use.","अपना या अनुमति प्राप्त चित्र उपयोग करें।"},
            {"Displayed session time; start playback manually when ready.","ध्यान का समय दिखाया जाता है; तैयार होने पर प्लेबैक शुरू करें।"},
            {"Diagnostics are local, limited to 500 events, and exclude audio filenames and file locations.","लॉग स्थानीय हैं, अधिकतम 500 घटनाएँ; फ़ाइल नाम और स्थान शामिल नहीं हैं।"},
            {"No profiles","कोई प्रोफ़ाइल नहीं"},{"Save a profile first.","पहले प्रोफ़ाइल सहेजें।"}
        };
        for(String[] p:pairs)HINDI.put(p[0],p[1]);
    }
    static String tr(String language,String label){
        if(label==null)return "";
        if(!"hi".equals(language))return label;
        return HINDI.getOrDefault(label,label);
    }
}
