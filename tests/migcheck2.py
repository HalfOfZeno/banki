import json,subprocess
cases=[]
for lv,n in ((1,[6,6,5]),(2,[11,11,9])):
    for i in range(max(n)):
        d={'level':{f:min(i,c-1) for f,c in zip(('push','pull','legs'),n)},'max':{f:{str(min(i,c-1)):7} for f,c in zip(('push','pull','legs'),n)},'log':[],'weigh':[]}
        if lv==2:d['lv']=2
        cases.append(d)
J='/usr/share/java/com.android.json-android-10.0.0.jar'
a=subprocess.run(['node','mig.js',json.dumps(cases)],capture_output=True,text=True,check=True).stdout.split('\n')
b=subprocess.run(['java','-cp','jt/c:'+J,'com.yogi.tracker.Mig',json.dumps([json.dumps(c) for c in cases])],capture_output=True,text=True,check=True).stdout.split('\n')
strip=lambda o:{k:v for k,v in o.items() if k not in ('hams','pike','calf','rear')}
bad=sum(1 for x,y in zip(a,b) if x and json.loads(x)!=[strip(json.loads(y[:y.index('} ')+1])),strip(json.loads(y[y.index('} ')+2:]))])
print('cases',len(cases),'mismatch',bad)
