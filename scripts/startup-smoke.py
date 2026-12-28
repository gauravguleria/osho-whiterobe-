"""One-off signed APK smoke test on a disposable emulator, no user data."""
import pathlib, subprocess, time, re, xml.etree.ElementTree as ET
PKG="in.whiterobe.meditation"
ACT=PKG+"/.MainActivity"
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
def main():
    shell("wm size 780x1680");shell("wm density 320");shell("input keyevent 82")
    old="/tmp/white-robe-v131/white-robe-release.apk"
    new="/tmp/white-robe-v132/white-robe-release.apk"
    install(old)
    if start("old-fresh"):
        if tap("Skip setup"):
            snapshot("old-existing-config")
            print("Old app setup skipped; has persisted settings",flush=True)
    install(new)
    start("upgrade-existing")
    start("upgrade-relaunch")
    # Clear only the disposable emulator's application state to exercise first install.
    print(shell("pm clear "+PKG),flush=True)
    if start("new-fresh"):
        if tap("Skip setup"):start("new-after-skip")
    if errors:raise SystemExit("Startup errors: "+", ".join(errors))
if __name__=="__main__":main()
