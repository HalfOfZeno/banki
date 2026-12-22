from playwright.sync_api import sync_playwright
with sync_playwright() as p:
    b=p.chromium.launch();g=b.new_page(viewport={'width':390,'height':844});e=[]
    g.on('pageerror',lambda x:e.append(str(x)));g.on('dialog',lambda d:d.accept())
    u='file:///home/claude/t/apk/assets/index.html';g.goto(u)
    g.evaluate("localStorage.setItem('tracker.v1',JSON.stringify({lv:3,sv:2,log:[],level:{push:4,pull:0,legs:0},max:{push:{4:10},pull:{0:30},legs:{0:20}},weigh:[],rest:90}))")
    g.reload();g.wait_for_timeout(2000)
    for n in range(6): g.click('[data-a=set]');g.wait_for_timeout(120)
    g.wait_for_timeout(1500);g.screenshot(path='pike.png',full_page=False)
    print(e,g.inner_text('#app')[:420]);print('strength',g.evaluate('strength()'),g.evaluate('milestone()'));b.close()
