#!/usr/bin/env python3
"""Bounded loopback-only synthetic HTTP repetition; no real vehicle or external service."""
import concurrent.futures, http.client, importlib.util, json, math, pathlib, statistics, sys, threading, time
from urllib.parse import urlencode
root=pathlib.Path(__file__).resolve().parents[2]
spec=importlib.util.spec_from_file_location('cg_server',root/'engineering-r4/lab/server.py')
mod=importlib.util.module_from_spec(spec);spec.loader.exec_module(mod)
s=mod.make_server(sys.argv[1],0);t=threading.Thread(target=s.serve_forever,daemon=True);t.start()
q=dict(soc='32',event='NORMAL',extra='20',wait='10',idle='1.5',strict='true',sequence='ACK')
def request(event='NORMAL'):
    c=http.client.HTTPConnection('127.0.0.1',s.server_port,timeout=12)
    start=time.monotonic()
    try:
        c.request('GET','/evaluate?'+urlencode(dict(q,event=event)))
        r=c.getresponse();body=json.loads(r.read());elapsed=(time.monotonic()-start)*1000
        if r.status==200:
            if event=='NORMAL':
                assert body['decision']=='PROPOSED' and abs(body['choices'][0]['stressed']-24.8)<1e-7
                assert body['trace'][-1]['acknowledged'] is True
            else: assert body['decision']=='BLOCKED' and body['choices']==[]
        elif r.status==503:
            assert body.get('error')=='Engine busy; retry',body
        return r.status,elapsed
    finally:c.close()
try:
    samples=[];start=time.monotonic()
    for i in range(120):
        status,ms=request('OFFLINE' if i%10==0 else 'NORMAL');assert status==200;samples.append(ms)
    busy=ok=0
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        for _ in range(15):
            for status,ms in pool.map(lambda _:request(),range(4)):
                assert status in (200,503),status
                if status==200:ok+=1
                else:busy+=1
    assert request()[0]==200
    ordered=sorted(samples)
    def pct(p):return round(ordered[max(0,math.ceil(p*len(ordered))-1)],2)
    print(json.dumps(dict(sequential=120,concurrent=60,concurrent_ok=ok,expected_busy_503=busy,recovery='PASS',p50_ms=pct(.5),p95_ms=pct(.95),p99_ms=pct(.99),duration_s=round(time.monotonic()-start,2),scope='bounded loopback synthetic repetition, not long-duration soak or memory-leak proof'),ensure_ascii=False))
finally:s.shutdown();s.server_close();t.join(timeout=5)
