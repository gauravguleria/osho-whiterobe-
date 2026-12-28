"""Candidate APK UI smoke on a disposable debug emulator, no user data."""
import pathlib, subprocess, time, re, json, xml.etree.ElementTree as ET
PKG="in.whiterobe.meditation.debug"
ACT=PKG+"/in.whiterobe.meditation.MainActivity"
OUT=pathlib.Path("startup-output")
OUT.mkdir(exist_ok=True)
errors=[]
def adb(*args, check=True):
    p=subprocess.run(["adb",*args],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,check=check)
    return p.stdout
def shell(*args,check=True):return adb("shell",*args,check=check)
def snapshot(name):
    adb("shell","uiautomator dump /sdcard/wr-smoke.xml",check=False)
    tree=adb("shell","cat /sdcard/wr-smoke.xml",check=False)
    (OUT/(name+".xml")).write_text(tree)
    with (OUT/(name+".png")).open("wb") as f:subprocess.run(["adb","exec-out","screencap","-p"],stdout=f,check=False)
    return tree
def logs(name):
    l=adb("logcat","-d","-b","crash","-v","threadtime",check=False)
    (OUT/(name+"-crash.txt")).write_text(l)
    print(name+" crash buffer:\n"+l[-16000:],flush=True)
    return l
def start(name):
    adb("logcat","-c",check=False)
    shell("am force-stop "+PKG)
    print(name+" launch:\n"+shell("am start -W -n "+ACT,check=False),flush=True)
    time.sleep(5)
    foreground=shell("dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity'",check=False)
    pid=shell("pidof "+PKG,check=False).strip()
    print(name+": PID="+pid+" foreground="+foreground,flush=True)
    xml=snapshot(name)
    crash=logs(name)
    if not pid or PKG not in foreground or "FATAL EXCEPTION" in crash and PKG in crash:
        errors.append(name);return False
    print("PASS "+name,flush=True)
    return True
def tap(label):
    xml=snapshot("before-"+label.replace(" ","-").lower())
    try:
        for node in ET.fromstring(xml).iter("node"):
            if label in (node.get("text","").strip(),node.get("content-desc","").strip()):
                x,y,X,Y=map(int,re.findall(r"\d+",node.get("bounds","")))
                shell(f"input tap {(x+X)//2} {(y+Y)//2}");time.sleep(2);return True
    except Exception as e:print("tap error",str(e))
    return False
def install(path):
    print(adb("install","-r",path),flush=True)
def require_tap(label):
    if not tap(label): raise AssertionError("Missing action: "+label)
def seed_silent_session():
    shell("am force-stop "+PKG)
    prefs="shared_prefs/white_robe.xml"
    xml=shell("run-as "+PKG+" cat "+prefs)
    root=ET.fromstring(xml)
    cfg_node=next(n for n in root if n.get("name")=="config")
    cfg=json.loads(cfg_node.text)
    for i,stage in enumerate(cfg["stages"]):
        stage["enabled"]=i==1
    row=cfg["stages"][1]["rows"][0]
    row.update({"silence":True,"minutes":5,"resume":False,"folder":"","file":""})
    cfg["autoCheck"]=False
    cfg_node.text=json.dumps(cfg)
    content=ET.tostring(root,encoding="utf-8",xml_declaration=True)
    subprocess.run(["adb","shell","-T","run-as "+PKG+" sh -c 'cat > "+prefs+"'"],input=content,check=True)
def assert_alive(name):
    foreground=shell("dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity'",check=False)
    crash=logs(name)
    if PKG not in foreground or ("FATAL EXCEPTION" in crash and PKG in crash):
        raise AssertionError("App left foreground: "+name)
def main():
    shell("wm size 780x1680");shell("wm density 320");shell("input keyevent 82")
    install("app/build/outputs/apk/debug/app-debug.apk")
    assert start("fresh-onboarding")
    require_tap("Choose language")
    assert "Русский (Russian)" in snapshot("bilingual-dropdown"), "Bilingual Russian option not displayed"
    require_tap("Русский (Russian)")
    assert "Русский (Russian)" in snapshot("russian-selected"), "Russian selection missing"
    require_tap("Выберите язык")
    require_tap("English")
    require_tap("Skip setup")
    assert start("existing-setup")
    require_tap("Library");snapshot("library-light");assert_alive("library-light")
    require_tap("Today");require_tap("Toggle theme")
    assert start("dark-relaunch")
    snapshot("today-dark")
    require_tap("Library");snapshot("library-dark");assert_alive("library-dark")
    seed_silent_session()
    assert start("session-ready")
    require_tap("Start meditation");snapshot("meditation-player");assert_alive("meditation-player")
    if "Portrait of Osho" not in snapshot("active-player"):raise AssertionError("Player portrait missing")
    if errors:raise SystemExit("Startup errors: "+", ".join(errors))
    print("PASS bilingual language, existing setup, theme, portrait player and startup",flush=True)
if __name__=="__main__":main()
