from playwright.sync_api import sync_playwright
with sync_playwright() as p:
    b=p.chromium.launch();g=b.new_page(viewport={'width':390,'height':844});errs=[]
    g.on('pageerror',lambda e:errs.append(str(e)));g.on('console',lambda m:errs.append(m.text) if m.type=='error' else None);g.on('dialog',lambda d:d.accept())
    g.add_init_script("window.M=null;window.B=[];window.Android={load:()=>window.M,save:s=>window.M=s,say:()=>0,awake:()=>0,sheetUrl:()=>'',setSheetUrl:()=>true,saveDay:()=>0,buzz:p=>window.B.push(p),exportData:()=>0,importData:()=>0}")
    g.goto('file:///home/claude/t/apk/assets/index.html');g.wait_for_timeout(800);g.screenshot(path='o.png');g.wait_for_timeout(900)
    shot=lambda n,t:(g.wait_for_timeout(t),g.screenshot(path=n))
    g.click('button.main');shot('s1.png',200);g.wait_for_timeout(700);g.click('button.main');shot('s2.png',300);g.wait_for_timeout(600)
    for i in range(10): g.click('button.main');g.wait_for_timeout(800) if i<9 else None
    shot('d1.png',700);g.wait_for_timeout(900);g.screenshot(path='d2.png');g.wait_for_timeout(1700);g.screenshot(path='d3.png');g.wait_for_timeout(1000)
    for i in range(12): g.click('button[data-a=max][data-v="push,1"]')
    g.click('button[data-a=up]');shot('u.png',2700);g.wait_for_timeout(1000)
    for f in ['Legs','Badminton']:
        g.click(f'button[aria-label="{f}"]');g.wait_for_timeout(200)
    g.screenshot(path='t.png',full_page=True)
    g.click('nav >> text=Trends');g.fill('#broad','180');g.click('button[data-a=jump]');g.fill('#broad','192');g.click('button[data-a=jump]');g.wait_for_timeout(100)
    g.evaluate("S.jump=[{d:'2026-12-01',broad:180}]");g.fill('#broad','195');g.click('button[data-a=jump]');shot('pb.png',800);g.wait_for_timeout(1200);g.screenshot(path='tr.png',full_page=True)
    print(errs,g.evaluate('window.B.slice(0,4)'),g.evaluate('[S.chain,points(),S.level.push]'));b.close()
