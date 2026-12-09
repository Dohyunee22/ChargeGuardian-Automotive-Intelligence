import http.client, importlib.util, json, pathlib, sys, threading, unittest
from urllib.parse import urlencode
spec=importlib.util.spec_from_file_location('cg_server',pathlib.Path(__file__).resolve().parents[1]/'lab'/'server.py')
mod=importlib.util.module_from_spec(spec);spec.loader.exec_module(mod)
JAR=sys.argv.pop(1)
class LabTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.s=mod.make_server(JAR,0);cls.thread=threading.Thread(target=cls.s.serve_forever,daemon=True);cls.thread.start()
    @classmethod
    def tearDownClass(cls):
        cls.s.shutdown();cls.s.server_close();cls.thread.join()
    def get(self,path,headers=None):
        c=http.client.HTTPConnection('127.0.0.1',self.s.server_port,timeout=10)
        try:
            c.request('GET',path,headers=headers or {});r=c.getresponse();return r.status,r.read(),dict(r.getheaders())
        finally:c.close()
    def evaluate(self,**kw):
        q=dict(soc='32',event='NORMAL',extra='20',wait='10',idle='1.5',strict='true',sequence='ACK');q.update(kw);return self.get('/evaluate?'+urlencode(q))
    def test_static(self):
        for path in ['/','/app.js','/style.css']:
            status,body,h=self.get(path);self.assertEqual(status,200);self.assertTrue(body);self.assertIn('no-store',h['Cache-Control']);self.assertIn("frame-ancestors 'none'",h['Content-Security-Policy'])
    def test_real_engine(self):
        status,body,_=self.evaluate();self.assertEqual(status,200);d=json.loads(body);self.assertEqual(d['decision'],'PROPOSED');self.assertAlmostEqual(d['choices'][0]['stressed'],24.8);self.assertTrue(d['trace'][-1]['acknowledged'])
    def test_invalidated_sessions(self):
        for event in ['STALE','CONFLICT','EXPIRE','UPDATE']:
            status,b,_=self.evaluate(sequence=event);self.assertEqual(status,200);t=json.loads(b)['trace'][-1];self.assertFalse(t['previewActive']);self.assertFalse(t['acknowledged'])
    def test_offline(self):
        status,b,_=self.evaluate(event='OFFLINE');self.assertEqual(status,200);d=json.loads(b);self.assertEqual(d['decision'],'BLOCKED');self.assertEqual(d['choices'],[])
    def test_invalid_input(self):
        for kw in [dict(soc='NaN'),dict(extra='101'),dict(wait='-1'),dict(idle='Infinity'),dict(event='REAL'),dict(sequence='BAD'),dict(strict='1')]:self.assertEqual(self.evaluate(**kw)[0],400)
        self.assertEqual(self.get('/evaluate?soc=1&soc=2')[0],400)
    def test_origin_and_paths(self):
        self.assertEqual(self.get('/',{'Host':'evil.test'})[0],403);self.assertEqual(self.get('/',{'Sec-Fetch-Site':'cross-site'})[0],403);self.assertEqual(self.get('/../server.py')[0],404)
if __name__=='__main__':unittest.main(verbosity=2)
