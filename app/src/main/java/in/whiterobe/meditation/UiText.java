package in.whiterobe.meditation;

import java.util.HashMap;
import java.util.Map;

/** Localized labels for the setup and everyday controls. File names are never translated. */
final class UiText {
    static final String[] LANGUAGE_CODES={"en","hi","ru"};
    static final String[] LANGUAGE_NAMES={"English","हिन्दी","Русский (Russian)"};
    private static final Map<String,String> HINDI=new HashMap<>(),RUSSIAN=new HashMap<>();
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
        HINDI.put("Enable saved audio entries","सहेजे गए ऑडियो चालू करें");
        HINDI.put("Automatic","स्वचालित");
        HINDI.put("Celebration starts","उत्सव शुरू");
        HINDI.put("min","मिनट");
        HINDI.put("Audio position","ऑडियो की स्थिति");
        HINDI.put("Back 15 seconds","15 सेकंड पीछे");
        HINDI.put("Stage time","चरण का समय");
        HINDI.put("Your next session is ready to configure.","अगला ध्यान तैयार करें।");
        HINDI.put("Seeking","स्थिति बदल रही है");
        HINDI.put("Loading audio","ऑडियो लोड हो रहा है");
        HINDI.put("Preparing","तैयारी");
        HINDI.put("Preparing session","ध्यान की तैयारी");
        HINDI.put("Session complete","ध्यान पूर्ण");
        HINDI.put("Stopped by user","ध्यान बंद किया");
        HINDI.put("Audio focus unavailable · tap Resume","ऑडियो उपलब्ध नहीं · फिर चलाएँ");
        HINDI.put("Playback error. See diagnostics.","प्लेबैक त्रुटि। लॉग देखें।");
        HINDI.put("Playback service interrupted","प्लेबैक बाधित हुआ");
        HINDI.put("Daily closing rotation","दैनिक समापन क्रम");
        HINDI.put("One closing activity per session.","प्रति ध्यान एक समापन गतिविधि।");
        HINDI.put("Add audio folders below to begin.","शुरू करने के लिए नीचे फ़ोल्डर जोड़ें।");
        HINDI.put("Day","दिन");
        HINDI.put("Today's closing","आज का समापन");
        HINDI.put("Follow daily rotation","दैनिक क्रम का उपयोग करें");
        HINDI.put("Closing audio folders","समापन ऑडियो फ़ोल्डर");
        HINDI.put("Advanced closing options","समापन के उन्नत विकल्प");
        HINDI.put("Remove audio from playlist?","प्लेलिस्ट से ऑडियो हटाएँ?");
        HINDI.put("The original audio file or folder will not be deleted.","मूल ऑडियो फ़ाइल या फ़ोल्डर नहीं मिटेगा।");
        HINDI.put("Portrait of Osho","ओशो का चित्र");
        HINDI.put("Choose built-in portrait","ऐप का चित्र चुनें");
        HINDI.put("Photo sources","चित्र के स्रोत");
        HINDI.put("Show background portrait","पृष्ठभूमि में ओशो का चित्र दिखाएँ");
        RUSSIAN.put("Show background portrait","Показывать портрет на фоне");
        HINDI.put("Default portrait restored","डिफ़ॉल्ट चित्र वापस आया");
        HINDI.put("You can continue and choose a folder later.","आप आगे बढ़कर फ़ोल्डर बाद में चुन सकते हैं।");
        HINDI.put("Storage error","संग्रहण त्रुटि");
        HINDI.put("Could not prepare session.","ध्यान तैयार नहीं हो सका।");
        HINDI.put("Playback could not start","प्लेबैक शुरू नहीं हुआ");
        HINDI.put("Open the app and try again.","ऐप खोलें और फिर प्रयास करें।");
        HINDI.put("Check your playlist","प्लेलिस्ट जाँचें");
        HINDI.put("Picker unavailable","फ़ाइल चयन उपलब्ध नहीं");
        HINDI.put("A document provider is required.","दस्तावेज़ प्रदाता आवश्यक है।");
        HINDI.put("Could not access document","दस्तावेज़ नहीं खुला");
        HINDI.put("Choose a local file or folder with persistent read permission.","स्थायी पढ़ने की अनुमति वाला स्थानीय फ़ाइल या फ़ोल्डर चुनें।");
        HINDI.put("Profile name","प्रोफ़ाइल का नाम");
        HINDI.put("Save your current library and settings.","संग्रह और सेटिंग्स सहेजें।");
        HINDI.put("Profile saved","प्रोफ़ाइल सहेजी गई");
        HINDI.put("Clear diagnostic log?","डायग्नोस्टिक लॉग हटाएँ?");
        HINDI.put("Clear","हटाएँ");
        HINDI.put("Log cleared","लॉग हटाया गया");
        HINDI.put("Meditation in progress","ध्यान चल रहा है");
        HINDI.put("Load profiles after the session.","ध्यान के बाद प्रोफ़ाइल खोलें।");
        HINDI.put("Unable to open link","लिंक नहीं खुला");
        HINDI.put("No browser available.","ब्राउज़र उपलब्ध नहीं है।");
        HINDI.put("Please try again.","कृपया फिर प्रयास करें।");
        HINDI.put("Diagnostics exported","लॉग निर्यात हुए");
        HINDI.put("Duration reached","समय पूरा हुआ");
        HINDI.put("Interrupted","बाधित");
        HINDI.put("Selected audio","चुना गया ऑडियो");
        HINDI.put("Celebration time","उत्सव का समय");
        HINDI.put("Version","संस्करण");
        HINDI.put("Update checks","अपडेट जाँच");
        HINDI.put("This is a test build. Install a signed release to enable in-app updates.","यह परीक्षण ऐप है। अपडेट के लिए हस्ताक्षरित रिलीज़ इंस्टॉल करें।");
        HINDI.put("Check for updates after the session.","ध्यान के बाद अपडेट जाँचें।");
        HINDI.put("Checking official releases…","आधिकारिक रिलीज़ जाँची जा रही हैं…");
        HINDI.put("Up to date","नवीनतम संस्करण");
        HINDI.put("Installed version","इंस्टॉल किया संस्करण");
        HINDI.put("Update available","अपडेट उपलब्ध");
        HINDI.put("Download the official signed APK? Your settings and discourse progress stay on this device.","आधिकारिक APK डाउनलोड करें? सेटिंग्स और प्रवचन की प्रगति डिवाइस में रहेगी।");
        HINDI.put("Later","बाद में");
        HINDI.put("Download update","अपडेट डाउनलोड करें");
        HINDI.put("No release yet","अभी रिलीज़ नहीं है");
        HINDI.put("The next signed GitHub release will appear here.","अगली हस्ताक्षरित रिलीज़ यहाँ दिखेगी।");
        HINDI.put("Update check failed","अपडेट जाँच विफल");
        HINDI.put("No update was installed. Check the internet and official releases. See Diagnostics for details.","अपडेट नहीं हुआ। इंटरनेट और आधिकारिक रिलीज़ जाँचें। लॉग देखें।");
        HINDI.put("Install after the session.","ध्यान के बाद इंस्टॉल करें।");
        HINDI.put("Downloading and verifying update…","अपडेट डाउनलोड और जाँच हो रही है…");
        HINDI.put("Update rejected","अपडेट अस्वीकृत");
        HINDI.put("The file could not be downloaded or verified. Nothing was installed.","फ़ाइल डाउनलोड या सत्यापित नहीं हुई। कुछ इंस्टॉल नहीं हुआ।");
        HINDI.put("Update verified","अपडेट सत्यापित");
        HINDI.put("Finish the meditation, then check for the update again.","ध्यान पूरा करें, फिर अपडेट जाँचें।");
        HINDI.put("Allow installation","इंस्टॉलेशन की अनुमति");
        HINDI.put("Android requires your permission to install an update from White Robe. Enable it only if you trust this app, then return and tap Check for updates again.","अपडेट इंस्टॉल करने के लिए Android की अनुमति चाहिए। ऐप पर भरोसा है तो अनुमति दें, लौटकर अपडेट जाँचें।");
        HINDI.put("Open settings","सेटिंग्स खोलें");
        HINDI.put("Install failed","इंस्टॉल विफल");
        HINDI.put("Open the official GitHub release page instead.","इसके बजाय आधिकारिक GitHub रिलीज़ खोलें।");
        RUSSIAN.put("Home","Главная");
        RUSSIAN.put("Library","Библиотека");
        RUSSIAN.put("History","История");
        RUSSIAN.put("Settings","Настройки");
        RUSSIAN.put("Osho White Robe","Ошо — Белые одежды");
        RUSSIAN.put("Evening meditation","Вечерняя медитация");
        RUSSIAN.put("Today's meditation","Сегодняшняя медитация");
        RUSSIAN.put("Auto","Авто");
        RUSSIAN.put("Manual","Вручную");
        RUSSIAN.put("Customize today","Настроить на сегодня");
        RUSSIAN.put("Use Auto","Автоматически");
        RUSSIAN.put("Start meditation","Начать медитацию");
        RUSSIAN.put("Set up audio","Настроить аудио");
        RUSSIAN.put("Preparing…","Подготовка…");
        RUSSIAN.put("Gathering music","Музыка для сбора");
        RUSSIAN.put("Celebration & silence","Празднование и тишина");
        RUSSIAN.put("Discourse & jokes","Беседы и шутки");
        RUSSIAN.put("Closing meditation","Завершающая медитация");
        RUSSIAN.put("Music","Музыка");
        RUSSIAN.put("Kirtan","Киртан");
        RUSSIAN.put("Gibberish","Джиббериш");
        RUSSIAN.put("Choose language","Выберите язык");
        RUSSIAN.put("Welcome to White Robe","Добро пожаловать в White Robe");
        RUSSIAN.put("Choose the language for your app.","Выберите язык приложения.");
        RUSSIAN.put("Celebration music","Музыка для празднования");
        RUSSIAN.put("Osho discourse","Беседа Ошо");
        RUSSIAN.put("Select the folder containing your music for dancing and silent meditation.","Выберите папку с музыкой для танца и тихой медитации.");
        RUSSIAN.put("Choose a discourse series. The app remembers where you stop each day.","Выберите серию бесед. Приложение запомнит, где вы остановились.");
        RUSSIAN.put("Choose one or more closing audio folders. You can change the rotation later.","Выберите папки завершающей медитации. Порядок можно изменить позже.");
        RUSSIAN.put("Optional music for people arriving before the meditation.","Необязательная музыка для участников перед медитацией.");
        RUSSIAN.put("Skip setup","Пропустить настройку");
        RUSSIAN.put("Skip this step","Пропустить этап");
        RUSSIAN.put("Next","Далее");
        RUSSIAN.put("Back","Назад");
        RUSSIAN.put("Finish","Завершить");
        RUSSIAN.put("Choose folder","Выбрать папку");
        RUSSIAN.put("Choose audio","Выбрать аудио");
        RUSSIAN.put("Choose a single file","Выбрать файл");
        RUSSIAN.put("Choose a folder","Выбрать папку");
        RUSSIAN.put("Choose file","Выбрать файл");
        RUSSIAN.put("Use folder rotation","Чередовать файлы папки");
        RUSSIAN.put("No audio selected","Аудио не выбрано");
        RUSSIAN.put("Not set up yet","Не настроено");
        RUSSIAN.put("Ready","Готово");
        RUSSIAN.put("Your audio library","Ваша аудиотека");
        RUSSIAN.put("Choose a section to change its audio.","Выберите этап для настройки аудио.");
        RUSSIAN.put("Changes apply to today's session only.","Изменения действуют только сегодня.");
        RUSSIAN.put("Done","Готово");
        RUSSIAN.put("Save today's plan","Сохранить план на сегодня");
        RUSSIAN.put("Optional · Off","Необязательно · Выкл.");
        RUSSIAN.put("Off","Выкл.");
        RUSSIAN.put("Include this stage","Включить этап");
        RUSSIAN.put("Playback options","Параметры аудио");
        RUSSIAN.put("Change duration","Изменить длительность");
        RUSSIAN.put("Play full file","Весь файл");
        RUSSIAN.put("Resume saved position","Продолжить с сохранённой позиции");
        RUSSIAN.put("Start from beginning","Начинать сначала");
        RUSSIAN.put("Reset saved progress","Сбросить позицию");
        RUSSIAN.put("Add another audio","Добавить аудио");
        RUSSIAN.put("Silence","Тишина");
        RUSSIAN.put("Add silence","Добавить тишину");
        RUSSIAN.put("Move up","Переместить вверх");
        RUSSIAN.put("Move down","Переместить вниз");
        RUSSIAN.put("Remove","Удалить из списка");
        RUSSIAN.put("Closing order","Порядок завершения");
        RUSSIAN.put("Rotate categories","Чередовать категории");
        RUSSIAN.put("Custom playlist","Свой список");
        RUSSIAN.put("Edit rotation","Изменить порядок");
        RUSSIAN.put("Add a category to the rotation.","Добавьте категорию в расписание.");
        RUSSIAN.put("Select at least one category.","Выберите хотя бы одну категорию.");
        RUSSIAN.put("Use a rotating schedule","Использовать чередование");
        RUSSIAN.put("Pause","Пауза");
        RUSSIAN.put("Resume","Продолжить");
        RUSSIAN.put("Stop","Остановить");
        RUSSIAN.put("Stop meditation?","Остановить медитацию?");
        RUSSIAN.put("Discourse progress will be saved.","Позиция беседы будет сохранена.");
        RUSSIAN.put("Cancel","Отмена");
        RUSSIAN.put("Save","Сохранить");
        RUSSIAN.put("OK","ОК");
        RUSSIAN.put("Selected","Выбрано");
        RUSSIAN.put("From celebration into silence","От празднования к тишине");
        RUSSIAN.put("Playlists are stored on this device.","Списки воспроизведения хранятся на устройстве.");
        RUSSIAN.put("Language","Язык");
        RUSSIAN.put("Run setup again","Повторить настройку");
        RUSSIAN.put("Appearance","Оформление");
        RUSSIAN.put("Choose Osho portrait","Выбрать портрет Ошо");
        RUSSIAN.put("Restore default portrait","Восстановить портрет");
        RUSSIAN.put("Photo credit","Авторство фото");
        RUSSIAN.put("Meditation","Медитация");
        RUSSIAN.put("Application updates","Обновления приложения");
        RUSSIAN.put("Check for updates","Проверить обновления");
        RUSSIAN.put("Automatically check on app launch","Проверять при запуске");
        RUSSIAN.put("Official GitHub releases","Официальные выпуски GitHub");
        RUSSIAN.put("Troubleshooting","Диагностика");
        RUSSIAN.put("View / export logs","Посмотреть / экспортировать журнал");
        RUSSIAN.put("Troubleshooting logs","Журнал диагностики");
        RUSSIAN.put("Clear troubleshooting log","Очистить журнал");
        RUSSIAN.put("Report an issue","Сообщить о проблеме");
        RUSSIAN.put("Export","Экспорт");
        RUSSIAN.put("Close","Закрыть");
        RUSSIAN.put("Meditation history","История медитаций");
        RUSSIAN.put("No meditation history yet.","Истории пока нет.");
        RUSSIAN.put("Playback records and discourse positions are stored on this device.","История и позиции бесед хранятся на устройстве.");
        RUSSIAN.put("Manage audio & rotation","Аудио и чередование");
        RUSSIAN.put("Save current profile","Сохранить профиль");
        RUSSIAN.put("Load profile","Загрузить профиль");
        RUSSIAN.put("Open OshoWorld","Открыть OshoWorld");
        RUSSIAN.put("Browse discourses on OshoWorld","Беседы на OshoWorld");
        RUSSIAN.put("For authorized downloads, use the website and select the saved files here.","Загрузите разрешённые аудио с сайта и выберите сохранённые файлы.");
        RUSSIAN.put("All set","Всё готово");
        RUSSIAN.put("Choose audio before starting.","Выберите аудио перед началом.");
        RUSSIAN.put("Completed","Завершено");
        RUSSIAN.put("Skipped","Пропущено");
        RUSSIAN.put("Playing","Воспроизведение");
        RUSSIAN.put("Paused","На паузе");
        RUSSIAN.put("Select audio","Выбрать аудио");
        RUSSIAN.put("Change audio","Сменить аудио");
        RUSSIAN.put("Choose a folder for automatic rotation, or choose one file.","Выберите папку для чередования или один файл.");
        RUSSIAN.put("Enabled","Вкл.");
        RUSSIAN.put("Today only","Только сегодня");
        RUSSIAN.put("Optional","Необязательно");
        RUSSIAN.put("Add music or silence","Добавить музыку или тишину");
        RUSSIAN.put("Choose a photo","Выбрать фото");
        RUSSIAN.put("English","English");
        RUSSIAN.put("Hindi","हिन्दी");
        RUSSIAN.put("Minutes","Минуты");
        RUSSIAN.put("Use audio you have permission to play.","Используйте только разрешённые аудиозаписи.");
        RUSSIAN.put("Start here","Начните здесь");
        RUSSIAN.put("Step","Шаг");
        RUSSIAN.put("of","из");
        RUSSIAN.put("Change","Изменить");
        RUSSIAN.put("Use today's selection only","Только на сегодня");
        RUSSIAN.put("Audio","Аудио");
        RUSSIAN.put("Full file","Весь файл");
        RUSSIAN.put("Reset discourse progress?","Сбросить позицию беседы?");
        RUSSIAN.put("The next play starts from the first file.","В следующий раз начнётся первый файл.");
        RUSSIAN.put("Reset","Сбросить");
        RUSSIAN.put("Progress reset","Позиция сброшена");
        RUSSIAN.put("Playback duration","Длительность аудио");
        RUSSIAN.put("0 = full file. Silence requires at least 1 minute.","0 — весь файл. Для тишины нужна хотя бы 1 минута.");
        RUSSIAN.put("Invalid duration","Неверная длительность");
        RUSSIAN.put("Enter 0–600 minutes; silence needs at least 1.","Введите 0–600 минут; для тишины — не менее 1.");
        RUSSIAN.put("Use a portrait you own or have permission to use.","Используйте свою фотографию или изображение с разрешением.");
        RUSSIAN.put("Displayed session time; start playback manually when ready.","Время отображается для справки; начните медитацию вручную.");
        RUSSIAN.put("Diagnostics are local, limited to 500 events, and exclude audio filenames and file locations.","Журнал локальный, до 500 событий; без имён файлов и путей.");
        RUSSIAN.put("No profiles","Нет профилей");
        RUSSIAN.put("Save a profile first.","Сначала сохраните профиль.");
        RUSSIAN.put("Enable saved audio entries","Включить сохранённые записи");
        RUSSIAN.put("Automatic","Авто");
        RUSSIAN.put("Celebration starts","Начало празднования");
        RUSSIAN.put("min","мин");
        RUSSIAN.put("Audio position","Позиция аудио");
        RUSSIAN.put("Back 15 seconds","Назад на 15 секунд");
        RUSSIAN.put("Stage time","Время этапа");
        RUSSIAN.put("Your next session is ready to configure.","Настройте следующий сеанс.");
        RUSSIAN.put("Seeking","Перемотка");
        RUSSIAN.put("Loading audio","Загрузка аудио");
        RUSSIAN.put("Preparing","Подготовка");
        RUSSIAN.put("Preparing session","Подготовка сеанса");
        RUSSIAN.put("Session complete","Медитация завершена");
        RUSSIAN.put("Stopped by user","Остановлено");
        RUSSIAN.put("Audio focus unavailable · tap Resume","Звук недоступен · нажмите «Продолжить»");
        RUSSIAN.put("Playback error. See diagnostics.","Ошибка воспроизведения. См. журнал.");
        RUSSIAN.put("Playback service interrupted","Воспроизведение прервано");
        RUSSIAN.put("Daily closing rotation","Ежедневное чередование");
        RUSSIAN.put("One closing activity per session.","Одно завершающее занятие за сеанс.");
        RUSSIAN.put("Add audio folders below to begin.","Чтобы начать, добавьте папки ниже.");
        RUSSIAN.put("Day","День");
        RUSSIAN.put("Today's closing","Завершение сегодня");
        RUSSIAN.put("Follow daily rotation","По расписанию");
        RUSSIAN.put("Closing audio folders","Папки завершающего аудио");
        RUSSIAN.put("Advanced closing options","Дополнительно");
        RUSSIAN.put("Remove audio from playlist?","Убрать аудио из списка?");
        RUSSIAN.put("The original audio file or folder will not be deleted.","Исходный файл или папка не будут удалены.");
        RUSSIAN.put("Portrait of Osho","Портрет Ошо");
        RUSSIAN.put("Choose built-in portrait","Выбрать встроенный портрет");
        RUSSIAN.put("Photo sources","Источники фотографий");
        RUSSIAN.put("Default portrait restored","Портрет по умолчанию восстановлен");
        RUSSIAN.put("You can continue and choose a folder later.","Можно продолжить и выбрать папку позже.");
        RUSSIAN.put("Storage error","Ошибка хранения");
        RUSSIAN.put("Could not prepare session.","Не удалось подготовить сеанс.");
        RUSSIAN.put("Playback could not start","Не удалось запустить аудио");
        RUSSIAN.put("Open the app and try again.","Откройте приложение и попробуйте снова.");
        RUSSIAN.put("Check your playlist","Проверьте список");
        RUSSIAN.put("Picker unavailable","Выбор файла недоступен");
        RUSSIAN.put("A document provider is required.","Необходим файловый менеджер.");
        RUSSIAN.put("Could not access document","Не удалось открыть документ");
        RUSSIAN.put("Choose a local file or folder with persistent read permission.","Выберите локальный файл или папку с разрешением на чтение.");
        RUSSIAN.put("Profile name","Имя профиля");
        RUSSIAN.put("Save your current library and settings.","Сохраните библиотеку и настройки.");
        RUSSIAN.put("Profile saved","Профиль сохранён");
        RUSSIAN.put("Clear diagnostic log?","Очистить журнал?");
        RUSSIAN.put("Clear","Очистить");
        RUSSIAN.put("Log cleared","Журнал очищен");
        RUSSIAN.put("Meditation in progress","Медитация идёт");
        RUSSIAN.put("Load profiles after the session.","Загрузите профиль после сеанса.");
        RUSSIAN.put("Unable to open link","Не удалось открыть ссылку");
        RUSSIAN.put("No browser available.","Браузер недоступен.");
        RUSSIAN.put("Please try again.","Попробуйте ещё раз.");
        RUSSIAN.put("Diagnostics exported","Журнал экспортирован");
        RUSSIAN.put("Duration reached","Время истекло");
        RUSSIAN.put("Interrupted","Прервано");
        RUSSIAN.put("Selected audio","Выбранное аудио");
        RUSSIAN.put("Celebration time","Время празднования");
        RUSSIAN.put("Version","Версия");
        RUSSIAN.put("Update checks","Проверка обновлений");
        RUSSIAN.put("This is a test build. Install a signed release to enable in-app updates.","Это тестовая сборка. Для обновлений установите подписанную версию.");
        RUSSIAN.put("Check for updates after the session.","Проверьте обновления после сеанса.");
        RUSSIAN.put("Checking official releases…","Проверка официальных выпусков…");
        RUSSIAN.put("Up to date","Установлена последняя версия");
        RUSSIAN.put("Installed version","Установленная версия");
        RUSSIAN.put("Update available","Доступно обновление");
        RUSSIAN.put("Download the official signed APK? Your settings and discourse progress stay on this device.","Загрузить официальный APK? Настройки и позиции бесед останутся на устройстве.");
        RUSSIAN.put("Later","Позже");
        RUSSIAN.put("Download update","Скачать обновление");
        RUSSIAN.put("No release yet","Выпусков пока нет");
        RUSSIAN.put("The next signed GitHub release will appear here.","Следующий подписанный выпуск появится здесь.");
        RUSSIAN.put("Update check failed","Не удалось проверить обновления");
        RUSSIAN.put("No update was installed. Check the internet and official releases. See Diagnostics for details.","Обновление не установлено. Проверьте интернет и официальные выпуски. См. журнал.");
        RUSSIAN.put("Install after the session.","Установите после сеанса.");
        RUSSIAN.put("Downloading and verifying update…","Загрузка и проверка обновления…");
        RUSSIAN.put("Update rejected","Обновление отклонено");
        RUSSIAN.put("The file could not be downloaded or verified. Nothing was installed.","Не удалось загрузить или проверить файл. Ничего не установлено.");
        RUSSIAN.put("Update verified","Обновление проверено");
        RUSSIAN.put("Finish the meditation, then check for the update again.","Завершите медитацию и проверьте обновление снова.");
        RUSSIAN.put("Allow installation","Разрешить установку");
        RUSSIAN.put("Android requires your permission to install an update from White Robe. Enable it only if you trust this app, then return and tap Check for updates again.","Android требует разрешение на установку обновления. Разрешите только если доверяете приложению, затем вернитесь и проверьте обновление.");
        RUSSIAN.put("Open settings","Открыть настройки");
        RUSSIAN.put("Install failed","Установка не удалась");
        RUSSIAN.put("Open the official GitHub release page instead.","Откройте официальный выпуск на GitHub.");
        HINDI.put("White Robe","व्हाइट रोब");
        RUSSIAN.put("White Robe","Уайт Роуб");
        HINDI.put("Today","आज");
        RUSSIAN.put("Today","Сегодня");
        HINDI.put("Evening White Robe","संध्या व्हाइट रोब");
        RUSSIAN.put("Evening White Robe","Вечерняя медитация");
        HINDI.put("Evening stages","संध्या ध्यान के चरण");
        RUSSIAN.put("Evening stages","Этапы вечера");
        HINDI.put("Evening meditation, held in stillness","संध्या ध्यान, मौन के साथ");
        RUSSIAN.put("Evening meditation, held in stillness","Вечерняя медитация в тишине");
        HINDI.put("Light","हल्का");
        RUSSIAN.put("Light","Светлая");
        HINDI.put("Dark","गहरा");
        RUSSIAN.put("Dark","Тёмная");
        HINDI.put("Follow system","सिस्टम के अनुसार");
        RUSSIAN.put("Follow system","Как в системе");
        HINDI.put("Toggle theme","थीम बदलें");
        RUSSIAN.put("Toggle theme","Сменить тему");
        HINDI.put("Today's session","आज का सत्र");
        RUSSIAN.put("Today's session","Сегодняшний сеанс");
        HINDI.put("Return to session","सत्र पर वापस जाएँ");
        RUSSIAN.put("Return to session","Вернуться к сеансу");
        HINDI.put("Back to Today","आज पर वापस जाएँ");
        RUSSIAN.put("Back to Today","Вернуться к сегодняшнему");
        HINDI.put("Meditation in progress","ध्यान चल रहा है");
        RUSSIAN.put("Meditation in progress","Медитация идёт");
        HINDI.put("Setup needed","सेटअप आवश्यक");
        RUSSIAN.put("Setup needed","Нужна настройка");
        HINDI.put("Continue setup","सेटअप जारी रखें");
        RUSSIAN.put("Continue setup","Продолжить настройку");
        HINDI.put("History & Settings","इतिहास और सेटिंग्स");RUSSIAN.put("History & Settings","История и настройки");
        HINDI.put("Recent sessions","पिछले ध्यान");RUSSIAN.put("Recent sessions","Недавние сеансы");
        HINDI.put("Add folder","फ़ोल्डर जोड़ें");RUSSIAN.put("Add folder","Добавить папку");
        HINDI.put("Add file","फ़ाइल जोड़ें");RUSSIAN.put("Add file","Добавить файл");
        HINDI.put("Audio sources","ऑडियो स्रोत");RUSSIAN.put("Audio sources","Источники аудио");
        HINDI.put("Back 10 seconds","10 सेकंड पीछे");RUSSIAN.put("Back 10 seconds","Назад на 10 секунд");
        HINDI.put("Auto transitions","स्वचालित बदलाव");RUSSIAN.put("Auto transitions","Автопереходы");
        HINDI.put("Auto mode · Cycles closing by day & continues discourse","स्वचालित मोड · रोज़ समापन बदलता है और प्रवचन जारी रहता है");RUSSIAN.put("Auto mode · Cycles closing by day & continues discourse","Автоматически · смена завершения по дням и продолжение беседы");
        HINDI.put("Celebration","उत्सव");RUSSIAN.put("Celebration","Празднование");
        HINDI.put("Stage checklist","चरणों की सूची");RUSSIAN.put("Stage checklist","Список этапов");
        HINDI.put("Track","ट्रैक");RUSSIAN.put("Track","Трек");
        HINDI.put("Auto mode","स्वचालित मोड");
        RUSSIAN.put("Auto mode","Автоматический режим");
        HINDI.put("Choose music folder","संगीत का फ़ोल्डर चुनें");
        RUSSIAN.put("Choose music folder","Выбрать папку с музыкой");
        HINDI.put("Choose discourse folder","प्रवचन का फ़ोल्डर चुनें");
        RUSSIAN.put("Choose discourse folder","Выбрать папку бесед");
        HINDI.put("Choose a folder of complete 20–30 minute celebration and silence recordings. Auto mode plays the next recording each day.","20–30 मिनट के उत्सव और मौन की रिकॉर्डिंग का फ़ोल्डर चुनें। हर दिन अगली रिकॉर्डिंग चलेगी।");
        RUSSIAN.put("Choose a folder of complete 20–30 minute celebration and silence recordings. Auto mode plays the next recording each day.","Выберите папку с записями празднования и тишины по 20–30 минут. Каждый день играет следующая запись.");
        HINDI.put("Selected folder","चुना गया फ़ोल्डर");
        RUSSIAN.put("Selected folder","Выбранная папка");
        HINDI.put("Optional · One closing activity per session.","वैकल्पिक · प्रति ध्यान एक समापन गतिविधि।");
        RUSSIAN.put("Optional · One closing activity per session.","Необязательно · одно завершающее занятие за сеанс.");
        HINDI.put("Your custom closing playlist is active. Keep it, or switch to daily rotation.","आपकी समापन प्लेलिस्ट सक्रिय है। इसे रखें या दैनिक क्रम चुनें।");
        RUSSIAN.put("Your custom closing playlist is active. Keep it, or switch to daily rotation.","Активен ваш список завершения. Оставьте его или включите ежедневное чередование.");
        HINDI.put("Switch to daily rotation","दैनिक क्रम चुनें");
        RUSSIAN.put("Switch to daily rotation","Включить ежедневное чередование");
        HINDI.put("Audio unreadable. Choose it again.","ऑडियो पढ़ा नहीं जा सका। फिर से चुनें।");
        RUSSIAN.put("Audio unreadable. Choose it again.","Не удалось прочитать аудио. Выберите его снова.");
        HINDI.put("Check audio source","ऑडियो स्रोत जाँचें");
        RUSSIAN.put("Check audio source","Проверьте источник аудио");
        HINDI.put("Celebration time is a reference. Start meditation manually.","उत्सव का समय केवल संदर्भ है। ध्यान स्वयं शुरू करें।");
        RUSSIAN.put("Celebration time is a reference. Start meditation manually.","Время празднования указано для справки. Запускайте медитацию вручную.");
        HINDI.put("Session changed","ध्यान का क्रम बदल गया");
        RUSSIAN.put("Session changed","Сеанс изменился");
        HINDI.put("Review today's updated playlist, then start again.","आज का नया क्रम देखें, फिर शुरू करें।");
        RUSSIAN.put("Review today's updated playlist, then start again.","Проверьте обновлённый список на сегодня и запустите снова.");
        HINDI.put("Recent playback","हाल का प्लेबैक");
        RUSSIAN.put("Recent playback","Недавнее воспроизведение");
        HINDI.put("Facilitate the evening White Robe meditation at your center or at home.","अपने केंद्र या घर पर संध्या व्हाइट रोब ध्यान करें।");
        RUSSIAN.put("Facilitate the evening White Robe meditation at your center or at home.","Проводите вечернюю медитацию «Уайт Роуб» в центре или дома.");
        HINDI.put("Optional stage · 10–15 min","वैकल्पिक चरण · 10–15 मिनट");
        RUSSIAN.put("Optional stage · 10–15 min","Необязательный этап · 10–15 мин");
        HINDI.put("Required stage · 20–30 min","आवश्यक चरण · 20–30 मिनट");
        RUSSIAN.put("Required stage · 20–30 min","Обязательный этап · 20–30 мин");
        HINDI.put("Required stage · 50–60 min daily","आवश्यक चरण · रोज़ 50–60 मिनट");
        RUSSIAN.put("Required stage · 50–60 min daily","Обязательный этап · 50–60 мин ежедневно");
        HINDI.put("Discourse options","प्रवचन विकल्प");
        RUSSIAN.put("Discourse options","Настройки беседы");
        HINDI.put("Local audio only · Works offline","केवल स्थानीय ऑडियो · ऑफ़लाइन चलता है");
        RUSSIAN.put("Local audio only · Works offline","Только локальное аудио · Работает офлайн");
        HINDI.put("Changes apply to today's session only. Auto mode stays unchanged for tomorrow.","बदलाव केवल आज के ध्यान के लिए हैं। कल का स्वचालित क्रम नहीं बदलेगा।");
        RUSSIAN.put("Changes apply to today's session only. Auto mode stays unchanged for tomorrow.","Изменения только на сегодня. Автоматический режим на завтра не изменится.");
        HINDI.put("Saved progress","सहेजी गई प्रगति");
        RUSSIAN.put("Saved progress","Сохранённый прогресс");
        HINDI.put("No saved discourse position yet.","प्रवचन की स्थिति अभी सहेजी नहीं गई है।");
        RUSSIAN.put("No saved discourse position yet.","Позиция беседы пока не сохранена.");
        HINDI.put("System","सिस्टम");
        RUSSIAN.put("System","Системная");
        HINDI.put("Recordings","रिकॉर्डिंग");
        RUSSIAN.put("Recordings","записей");
        HINDI.put("Auto-cycles daily","हर दिन स्वतः बदलता है");
        RUSSIAN.put("Auto-cycles daily","Автоматическая смена каждый день");
        HINDI.put("App language","ऐप की भाषा");
        RUSSIAN.put("App language","Язык приложения");
        HINDI.put("Begin setup","सेटअप शुरू करें");
        RUSSIAN.put("Begin setup","Начать настройку");
        HINDI.put("Finish setup","सेटअप पूरा करें");
        RUSSIAN.put("Finish setup","Завершить настройку");
        HINDI.put("Leave gathering music off for now","अभी स्वागत संगीत बंद रखें");
        RUSSIAN.put("Leave gathering music off for now","Пока без музыки для сбора");
        HINDI.put("Optional · 10–15 min","वैकल्पिक · 10–15 मिनट");
        RUSSIAN.put("Optional · 10–15 min","Необязательно · 10–15 мин");
        HINDI.put("20–30 min","20–30 मिनट");
        RUSSIAN.put("20–30 min","20–30 мин");
        HINDI.put("50–60 min daily","प्रतिदिन 50–60 मिनट");
        RUSSIAN.put("50–60 min daily","50–60 мин ежедневно");
        HINDI.put("Skip current audio?","वर्तमान ऑडियो छोड़ें?");
        RUSSIAN.put("Skip current audio?","Пропустить текущую запись?");
        HINDI.put("Reset to Auto mode","स्वचालित मोड पर लौटें");
        RUSSIAN.put("Reset to Auto mode","Вернуться к автоматическому режиму");
        HINDI.put("More languages","अधिक भाषाएँ");
        RUSSIAN.put("More languages","Другие языки");
        HINDI.put("More translations will be added in future updates.","आगामी अपडेट में और भाषाएँ जोड़ी जाएँगी।");
        RUSSIAN.put("More translations will be added in future updates.","В следующих обновлениях появятся другие переводы.");
        HINDI.put("Interrupted","बाधित");
        RUSSIAN.put("Interrupted","Прервано");

        HINDI.put("Required audio missing","आवश्यक ऑडियो उपलब्ध नहीं");
        RUSSIAN.put("Required audio missing","Нет необходимых аудиозаписей");
        HINDI.put("Up next","इसके बाद");
        RUSSIAN.put("Up next","Далее");

        HINDI.put("Apply for today","आज के लिए लागू करें");
        RUSSIAN.put("Apply for today","Применить на сегодня");
        HINDI.put("Skip this playlist entry?","यह प्लेलिस्ट प्रविष्टि छोड़ें?");
        RUSSIAN.put("Skip this playlist entry?","Пропустить этот элемент списка?");
        HINDI.put("Skip entry","प्रविष्टि छोड़ें");
        RUSSIAN.put("Skip entry","Пропустить элемент");
        HINDI.put("Checking folder…","फ़ोल्डर जाँचा जा रहा है…");
        RUSSIAN.put("Checking folder…","Проверка папки…");
        HINDI.put("No audio files found. Choose another folder.","ऑडियो फ़ाइलें नहीं मिलीं। दूसरा फ़ोल्डर चुनें।");
        RUSSIAN.put("No audio files found. Choose another folder.","Аудиофайлы не найдены. Выберите другую папку.");
        HINDI.put("Folder unreadable. Choose it again.","फ़ोल्डर पढ़ा नहीं जा सका। फिर से चुनें।");
        RUSSIAN.put("Folder unreadable. Choose it again.","Папка недоступна. Выберите её снова.");
        HINDI.put("Choose a folder to continue.","आगे बढ़ने के लिए फ़ोल्डर चुनें।");
        RUSSIAN.put("Choose a folder to continue.","Выберите папку, чтобы продолжить.");
        HINDI.put("Silence requires at least 1 minute.","मौन कम से कम 1 मिनट का होना चाहिए।");
        RUSSIAN.put("Silence requires at least 1 minute.","Для тишины нужна хотя бы 1 минута.");
        HINDI.put("Enter 1–600 minutes.","1–600 मिनट दर्ज करें।");
        RUSSIAN.put("Enter 1–600 minutes.","Введите 1–600 минут.");

        HINDI.put("Discourses","प्रवचन");
        RUSSIAN.put("Discourses","Беседы");
        HINDI.put("Listen to discourses","प्रवचन सुनें");
        RUSSIAN.put("Listen to discourses","Слушать беседы");
        HINDI.put("Return to player","प्लेयर पर लौटें");
        RUSSIAN.put("Return to player","К проигрывателю");
        HINDI.put("Listening to discourses","प्रवचन सुन रहे हैं");
        RUSSIAN.put("Listening to discourses","Прослушивание бесед");
        HINDI.put("Download options","डाउनलोड विकल्प");
        RUSSIAN.put("Download options","Варианты загрузки");
        HINDI.put("Save a local folder offline","स्थानीय फ़ोल्डर ऑफ़लाइन सहेजें");
        RUSSIAN.put("Save a local folder offline","Сохранить локальную папку");
        HINDI.put("Download talks from the official website, then select the saved folder or file. Direct in-app downloads are not available yet.","आधिकारिक वेबसाइट से प्रवचन डाउनलोड करें, फिर सहेजा फ़ोल्डर या फ़ाइल चुनें। ऐप में सीधे डाउनलोड अभी उपलब्ध नहीं है।");
        RUSSIAN.put("Download talks from the official website, then select the saved folder or file. Direct in-app downloads are not available yet.","Загрузите беседы с официального сайта, затем выберите сохранённую папку или файл. Прямая загрузка в приложении пока недоступна.");
        HINDI.put("Direct online music downloads are not available. Choose audio already on your device.","सीधे ऑनलाइन संगीत डाउनलोड उपलब्ध नहीं है। अपने डिवाइस का ऑडियो चुनें।");
        RUSSIAN.put("Direct online music downloads are not available. Choose audio already on your device.","Прямая загрузка музыки недоступна. Выберите аудио на устройстве.");
        HINDI.put("Available storage","उपलब्ध स्थान");
        RUSSIAN.put("Available storage","Свободное место");
        HINDI.put("Unknown size","अज्ञात आकार");
        RUSSIAN.put("Unknown size","Размер неизвестен");
        HINDI.put("Save offline","ऑफ़लाइन सहेजें");
        RUSSIAN.put("Save offline","Сохранить офлайн");
        HINDI.put("Saving offline…","ऑफ़लाइन सहेजा जा रहा है…");
        RUSSIAN.put("Saving offline…","Сохранение офлайн…");
        HINDI.put("Saved offline","ऑफ़लाइन सहेजा गया");
        RUSSIAN.put("Saved offline","Сохранено офлайн");
        HINDI.put("Use this folder","यह फ़ोल्डर उपयोग करें");
        RUSSIAN.put("Use this folder","Использовать папку");
        HINDI.put("Import failed","आयात विफल");
        RUSSIAN.put("Import failed","Ошибка импорта");
        HINDI.put("An import is already running","आयात पहले से चल रहा है");
        RUSSIAN.put("An import is already running","Импорт уже выполняется");
        HINDI.put("Listen anytime. Your progress is separate from White Robe meditation.","कभी भी सुनें। आपकी प्रगति व्हाइट रोब ध्यान से अलग है।");
        RUSSIAN.put("Listen anytime. Your progress is separate from White Robe meditation.","Слушайте в любое время. Прогресс не связан с медитацией White Robe.");
        HINDI.put("No discourse series yet","अभी कोई प्रवचन श्रृंखला नहीं");
        RUSSIAN.put("No discourse series yet","Пока нет серий бесед");
        HINDI.put("Continue listening","सुनना जारी रखें");
        RUSSIAN.put("Continue listening","Продолжить слушать");
        HINDI.put("Open series","श्रृंखला खोलें");
        RUSSIAN.put("Open series","Открыть серию");
        HINDI.put("Another playback is active. Stop it before starting a discourse.","एक और ऑडियो चल रहा है। प्रवचन शुरू करने से पहले उसे रोकें।");
        RUSSIAN.put("Another playback is active. Stop it before starting a discourse.","Другое воспроизведение активно. Остановите его перед началом беседы.");
        HINDI.put("Play again","फिर सुनें");
        RUSSIAN.put("Play again","Слушать снова");
        HINDI.put("Refresh series","श्रृंखला रीफ़्रेश करें");
        RUSSIAN.put("Refresh series","Обновить серию");
        HINDI.put("Remove series from library? Audio files will not be deleted.","श्रृंखला हटाएँ? ऑडियो फ़ाइलें नहीं मिटाई जाएँगी।");
        RUSSIAN.put("Remove series from library? Audio files will not be deleted.","Убрать серию из библиотеки? Аудиофайлы не будут удалены.");
        HINDI.put("Playback position","प्लेबैक स्थिति");
        RUSSIAN.put("Playback position","Позиция воспроизведения");
        HINDI.put("Previous","पिछला");
        RUSSIAN.put("Previous","Предыдущая");
        HINDI.put("Osho World","ओशो वर्ल्ड");
        RUSSIAN.put("Osho World","Osho World");
        HINDI.put("Free discourses are available on the official site. Download there, then add your local folder or file here.","आधिकारिक वेबसाइट पर निःशुल्क प्रवचन उपलब्ध हैं। वहाँ से डाउनलोड करें, फिर यहाँ फ़ोल्डर या फ़ाइल जोड़ें।");
        RUSSIAN.put("Free discourses are available on the official site. Download there, then add your local folder or file here.","Бесплатные беседы доступны на официальном сайте. Загрузите их там, затем добавьте местную папку или файл.");
        HINDI.put("Open OshoWorld","ओशोवर्ल्ड खोलें");
        RUSSIAN.put("Open OshoWorld","Открыть OshoWorld");
        HINDI.put("Series complete","श्रृंखला पूरी");
        RUSSIAN.put("Series complete","Серия завершена");
        HINDI.put("Saved offline collections","सहेजे गए ऑफ़लाइन संग्रह");
        RUSSIAN.put("Saved offline collections","Сохранённые офлайн-сборники");
        HINDI.put("No saved collections","कोई सहेजा संग्रह नहीं");
        RUSSIAN.put("No saved collections","Нет сохранённых сборников");
        HINDI.put("Select all","सभी चुनें");
        RUSSIAN.put("Select all","Выбрать все");
        HINDI.put("Clear selection","चयन साफ़ करें");
        RUSSIAN.put("Clear selection","Снять выделение");
        HINDI.put("Reuse meditation discourses","ध्यान के प्रवचन उपयोग करें");
        RUSSIAN.put("Reuse meditation discourses","Использовать беседы медитации");
        HINDI.put("No meditation discourses configured","ध्यान के प्रवचन कॉन्फ़िगर नहीं हैं");
        RUSSIAN.put("No meditation discourses configured","Беседы для медитации не настроены");
        HINDI.put("Import cancelled. Select the folder again.","आयात रद्द किया गया। फ़ोल्डर फिर चुनें।");
        RUSSIAN.put("Import cancelled. Select the folder again.","Импорт отменён. Выберите папку снова.");
        HINDI.put("Add from meditation","ध्यान से जोड़ें");
        RUSSIAN.put("Add from meditation","Добавить из медитации");
        HINDI.put("Saved offline series","सहेजी गई ऑफ़लाइन श्रृंखलाएँ");
        RUSSIAN.put("Saved offline series","Серии офлайн");
        HINDI.put("No saved offline series","कोई सहेजी गई ऑफ़लाइन श्रृंखला नहीं");
        RUSSIAN.put("No saved offline series","Нет сохранённых серий");
        HINDI.put("Add series","श्रृंखला जोड़ें");
        RUSSIAN.put("Add series","Добавить серию");
        HINDI.put("Saved series","सहेजी गई श्रृंखलाएँ");
        RUSSIAN.put("Saved series","Сохранённые серии");
        HINDI.put("Talk","प्रवचन");
        RUSSIAN.put("Talk","Беседа");
        HINDI.put("Play","चलाएँ");
        RUSSIAN.put("Play","Слушать");
        HINDI.put("Choose again","फिर चुनें");
        RUSSIAN.put("Choose again","Выбрать заново");
        HINDI.put("Meditation is in progress","ध्यान जारी है");
        RUSSIAN.put("Meditation is in progress","Идёт медитация");
        HINDI.put("Return to meditation","ध्यान पर लौटें");
        RUSSIAN.put("Return to meditation","Вернуться к медитации");
        HINDI.put("Playback stopped. Check the audio source and try again.","प्लेबैक रुक गया। ऑडियो स्रोत जाँचें और फिर प्रयास करें।");
        RUSSIAN.put("Playback stopped. Check the audio source and try again.","Воспроизведение остановилось. Проверьте источник аудио и попробуйте снова.");
        HINDI.put("Delete offline copy","ऑफ़लाइन प्रति मिटाएँ");
        RUSSIAN.put("Delete offline copy","Удалить офлайн-копию");
        HINDI.put("Delete this offline copy?","यह ऑफ़लाइन प्रति मिटाएँ?");
        RUSSIAN.put("Delete this offline copy?","Удалить эту офлайн-копию?");
        HINDI.put("This only removes the saved copy on this device. Your original files will remain.","इससे केवल इस डिवाइस पर सहेजी गई प्रति मिटेगी। मूल फ़ाइलें बनी रहेंगी।");
        RUSSIAN.put("This only removes the saved copy on this device. Your original files will remain.","Будет удалена только копия на этом устройстве. Исходные файлы останутся.");
        HINDI.put("Collection is in use","संग्रह उपयोग में है");
        RUSSIAN.put("Collection is in use","Сборник используется");
        HINDI.put("Remove this collection from meditation settings, saved profiles and the discourse library before deleting.","मिटाने से पहले इस संग्रह को ध्यान की सेटिंग, सहेजी गई प्रोफ़ाइल और प्रवचन लाइब्रेरी से हटाएँ।");
        RUSSIAN.put("Remove this collection from meditation settings, saved profiles and the discourse library before deleting.","Перед удалением уберите сборник из настроек медитации, сохранённых профилей и библиотеки бесед.");
        HINDI.put("Stop playback before deleting offline audio.","ऑफ़लाइन ऑडियो मिटाने से पहले प्लेबैक रोकें।");
        RUSSIAN.put("Stop playback before deleting offline audio.","Остановите воспроизведение перед удалением офлайн-аудио.");
        HINDI.put("Wait for the offline import to finish.","ऑफ़लाइन आयात पूरा होने तक प्रतीक्षा करें।");
        RUSSIAN.put("Wait for the offline import to finish.","Дождитесь завершения офлайн-импорта.");
        HINDI.put("Offline copy deleted","ऑफ़लाइन प्रति मिटा दी गई");
        RUSSIAN.put("Offline copy deleted","Офлайн-копия удалена");
        HINDI.put("Some storage could not be reclaimed. Cleanup will be retried.","कुछ स्टोरेज खाली नहीं हो सका। फिर सफ़ाई की जाएगी।");
        RUSSIAN.put("Some storage could not be reclaimed. Cleanup will be retried.","Не удалось освободить всё место. Очистка будет повторена.");
        HINDI.put("Could not delete offline copy","ऑफ़लाइन प्रति नहीं मिट सकी");
        RUSSIAN.put("Could not delete offline copy","Не удалось удалить офлайн-копию");
        HINDI.put("Delete","मिटाएँ");
        RUSSIAN.put("Delete","Удалить");
    }
    static int languageIndex(String language){for(int i=0;i<LANGUAGE_CODES.length;i++)if(LANGUAGE_CODES[i].equals(language))return i;return 0;}
    static String supported(String language){return LANGUAGE_CODES[languageIndex(language)];}
    static String tr(String language,String label){
        if(label==null)return "";if(label.startsWith("Closing · "))return tr(language,"Closing meditation")+" · "+tr(language,label.substring("Closing · ".length()));
        Map<String,String> dictionary="hi".equals(language)?HINDI:"ru".equals(language)?RUSSIAN:null;
        return dictionary==null?label:dictionary.getOrDefault(label,label);
    }
}
