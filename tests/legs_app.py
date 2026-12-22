from playwright.sync_api import sync_playwright
import datetime
t=datetime.date.today().isoformat()
with sync_playwright() as p:
    b=p.chromium.launch();g=b.new_page(viewport={'width':390,'height':844});e=[]
    g.on('pageerror',lambda x:e.append(str(x)));g.on('dialog',lambda d:d.accept())
    g.goto('file:///home/claude/t/apk/assets/index.html')
    g.evaluate("t=>localStorage.setItem('tracker.v1',JSON.stringify({lv:3,sv:2,log:[],level:{push:4,pull:0,legs:0},max:{push:{4:10},pull:{0:30},legs:{0:20}},weigh:[],rest:90,pick:{d:t,f:'legs'}}))",t)
    g.reload();g.wait_for_timeout(1800)
    g.screenshot(path='l0.png')
    for n in range(4): g.click('[data-a=set]');g.wait_for_timeout(100)
    g.wait_for_timeout(1500);g.screenshot(path='l1.png')
    print(e);print(g.inner_text('#app')[:380]);b.close()
