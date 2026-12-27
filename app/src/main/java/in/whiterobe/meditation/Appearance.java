package in.whiterobe.meditation;

/** Palette and theme preference kept independent of Android for JVM regression tests. */
final class Appearance {
    static final String[] MODES={"light","dark","system"};
    static final String[] LABELS={"Light","Dark","Follow system"};
    static int index(String value){for(int i=0;i<MODES.length;i++)if(MODES[i].equals(value))return i;return 2;}
    static boolean dark(String value,boolean systemDark){int i=index(value);return i==1||(i==2&&systemDark);}
    final int background,surface,surfaceLow,surfaceSelected,secondary,onSecondary,highlight,onHighlight,warning,primary,onPrimary,text,muted,success,outline,accent,error;
    Appearance(boolean dark){
        background=dark?0xff121411:0xfffaf9f5;
        surface=dark?0xff1e201d:0xffeeeee9;
        surfaceLow=dark?0xff1a1c19:0xfff4f4ef;
        surfaceSelected=dark?0xff292a28:0xffffffff;
        secondary=dark?0xff3e4a3c:0xffd6e4d1;
        onSecondary=dark?0xffd9e6d4:0xff283327;
        highlight=dark?0xff3e4a3c:0xffd8fad2;
        onHighlight=dark?0xffd9e6d4:0xff264227;
        warning=dark?0xff4a2800:0xffffeddf;
        primary=dark?0xffaecfa9:0xff264227;
        onPrimary=dark?0xff1b361c:0xffffffff;
        text=dark?0xffe3e3de:0xff1a1c19;
        muted=dark?0xffc3c8be:0xff434841;
        success=dark?0xffaecfa9:0xff264227;
        outline=dark?0xff434841:0xffc3c8be;
        accent=dark?0xffffb86f:0xff5a3300;
        error=dark?0xffffb4ab:0xffba1a1a;
    }
}
