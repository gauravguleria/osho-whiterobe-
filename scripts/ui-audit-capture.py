"""Temporary, review-only capture. No app changes, real audio, credentials or user data."""
import json, os, pathlib, re, subprocess, tempfile, time, wave, xml.etree.ElementTree as ET
PKG="in.whiterobe.meditation.debug"
ACT=PKG+"/in.whiterobe.meditation.MainActivity"
OUT=pathlib.Path("audit-output")
OUT.mkdir(exist_ok=True)
manifest=[]
def adb(*cmd, data=None):
    return subprocess.run(["adb",*cmd],input=data,check=True,stdout=subprocess.PIPE,stderr=subprocess.PIPE).stdout
def shell(cmd,data=None):
    return adb("shell",cmd,data=data)
def tree():
    shell("uiautomator dump /sdcard/wr-audit-tree.xml")
    return ET.fromstring(adb("exec-out","cat","/sdcard/wr-audit-tree.xml"))
def tap(label, partial=False, optional=False):
    for attempt in range(5):
        try:
            for node in tree().iter("node"):
                vals=(node.get("text","").strip(),node.get("content-desc","").strip())
                if any((label in v if partial else label==v) for v in vals):
                    x,y,X,Y=map(int,re.findall(r"\d+",node.get("bounds","")))
                    if X>x and Y>y:
                        shell(f"input tap {(x+X)//2} {(y+Y)//2}")
                        time.sleep(0.8)
                        return True
        except (subprocess.SubprocessError,ET.ParseError,ValueError):
            pass
        time.sleep(.7)
    if optional:
        return False
    raise RuntimeError("Could not locate "+label)
def capture(name):
    time.sleep(.8)
    path=OUT/(name+".png")
    path.write_bytes(adb("exec-out","screencap","-p"))
    # This UI tree contains only synthetic test content.
    root=tree()
    (OUT/(name+".xml")).write_bytes(ET.tostring(root,encoding="utf-8"))
    manifest.append({"screen":name,"image":path.name,"texts":[n.get("text") or n.get("content-desc") for n in root.iter("node") if n.get("text") or n.get("content-desc")]})
    (OUT/"manifest.json").write_text(json.dumps(manifest,ensure_ascii=False,indent=2))
    print("Captured",name,flush=True)
def row(i, minutes, title="", resume=False):
    file="file:///data/user/0/"+PKG+"/files/demo-silence.wav" if title else ""
    return dict(id=f"demo-{i}",folder="",folderName="",file=file,fileName=title,minutes=minutes,resume=resume,silence=False)
def config(ready=False):
    stages=[]
    titles=["Gathering - Sample.wav","Celebration - Sample.wav","The Empty Boat - Talk 3.wav"]
    for i in range(4):
        stages.append(dict(enabled=(ready or i!=0),multiple=False,rows=[row(i,[10,0,50][i],titles[i] if ready else "",i==2)] if i!=3 else []))
    return dict(stages=stages,closing=[row(10+i,7,t+".wav" if ready else "") for i,t in enumerate(["Closing Music","Kirtan","Gibberish"])],rotation="Music,Kirtan,Gibberish",closingMode="Rotate",startTime="18:40",autoCheck=False)
def seed(ready=False,complete=False,lang="en",theme="light"):
    shell("am force-stop "+PKG)
    shell("run-as "+PKG+" mkdir -p shared_prefs")
    root=ET.Element("map")
    for k,v in {"config":json.dumps(config(ready)),"language":lang,"appearance":theme}.items():
        ET.SubElement(root,"string",name=k).text=v
    for k,v in {"guidedSetupComplete":complete,"wizardOrderV2":True}.items():
        ET.SubElement(root,"boolean",name=k,value=str(v).lower())
    ET.SubElement(root,"int",name="wizardStep",value="0")
    if ready:
        c=config(ready)["stages"][2]["rows"][0]
        key=c["id"]+"|"+c["folder"]+"|"+c["file"]
        ET.SubElement(root,"string",name="cursor:"+key).text=json.dumps(dict(file=c["file"],offset=17*60*1000))
    xml=ET.tostring(root,encoding="utf-8",xml_declaration=True)
    shell(f"run-as {PKG} sh -c 'cat > shared_prefs/white_robe.xml'",data=xml)
    shell("am start -W -n "+ACT)
    time.sleep(2)
def back():
    shell("input keyevent KEYCODE_BACK")
    time.sleep(.7)
def navigate(label):
    tap(label)
    time.sleep(1)
def follow_wizard():
    seed()
    capture("01-welcome")
    tap("Begin setup")
    capture("02-gathering")
    tap("Next")
    capture("03-celebration")
    tap("Choose music folder")
    capture("04-system-folder-picker")
    back()
    tap("Next")
    capture("05-discourse")
    tap("Next")
    capture("06-closing-setup")
    tap("Finish setup")
    capture("07-today-incomplete")
def ready_views():
    seed(True,True)
    capture("08-today-ready")
    navigate("Library")
    capture("09-library")
    tap("Celebration & silence")
    capture("10-celebration-editor")
    back()
    tap("Closing meditation")
    capture("11-closing-rotation")
    tap("Back")
    tap("Today")
    tap("Customize today")
    capture("12-customize-today")
    back()
    tap("Settings")
    capture("13-settings")
    back()
    tap("Start meditation")
    time.sleep(3)
    capture("14-player")
    if tap("Pause",optional=True):
        capture("15-player-paused")
    if tap("Toggle theme",optional=True):
        capture("16-player-dark")
    shell("am force-stop "+PKG)
def locale_views():
    for lang,theme in [("en","dark"),("hi","light"),("ru","light")]:
        seed(True,True,lang,theme)
        capture("17-today-"+lang+"-"+theme)
def attempt(name,func):
    try: func()
    except Exception as e:
        print(name,"capture interrupted:",type(e).__name__,str(e),flush=True)
        with (OUT/"capture-errors.txt").open("a") as f: f.write(name+": "+repr(e)+"\n")
        try: capture("error-"+name)
        except Exception: pass
if __name__=="__main__":
    adb("install","-r","app/build/outputs/apk/debug/app-debug.apk")
    shell("pm grant "+PKG+" android.permission.POST_NOTIFICATIONS")
    shell("wm size 780x1680")
    shell("wm density 320")
    shell("settings put system font_scale 1.0")
    shell("cmd uimode night no")
    shell("settings put global window_animation_scale 0")
    shell("settings put global transition_animation_scale 0")
    shell("settings put global animator_duration_scale 0")
    shell("input keyevent 82")
    # Silent PCM, 60 minutes, not an existing recording. Sparse source file.
    p=pathlib.Path(tempfile.gettempdir())/"wr-audit-silent.wav"
    with wave.open(str(p),"wb") as f:
        f.setparams((1,1,8000,0,"NONE","not compressed"))
        # 8-bit PCM silence is 128.
        block=bytes([128])*8000*60
        for _ in range(60): f.writeframesraw(block)
    shell("run-as "+PKG+" mkdir -p files")
    shell(f"run-as {PKG} sh -c 'cat > files/demo-silence.wav'",data=p.read_bytes())
    attempt("wizard",follow_wizard)
    attempt("ready",ready_views)
    attempt("locales",locale_views)
    if not manifest:
        raise SystemExit("No screen captures")
