"""Loopback-only research SIL. No live data, vehicle commands or network calls."""
import argparse
import json
import math
import pathlib
import subprocess
from http.server import BaseHTTPRequestHandler, HTTPServer
from urllib.parse import urlsplit, parse_qs

EVENTS = set("NORMAL OCCUPIED STALE OFFLINE MISSING NO_FALLBACK NO_LOCATION CLOSED FAULT UNKNOWN MIXED FUTURE".split())
SEQUENCES = set("ACK STALE CONFLICT EXPIRE UPDATE DUPLICATE".split())
HERE = pathlib.Path(__file__).resolve().parent


def parse(query):
    q = parse_qs(query, strict_parsing=True, max_num_fields=7, keep_blank_values=True)
    keys = ('soc','event','extra','wait','idle','strict','sequence')
    if set(q) != set(keys) or any(len(v) != 1 or len(v[0]) > 32 for v in q.values()):
        raise ValueError('Expected one value per field')
    soc, event, extra, wait, idle, strict, sequence = (q[k][0] for k in keys)
    if not (math.isfinite(float(soc)) and 0 <= float(soc) <= 100 and 0 <= int(extra) <= 100 and 0 <= int(wait) <= 120 and math.isfinite(float(idle)) and 0 <= float(idle) <= 10 and event in EVENTS and sequence in SEQUENCES and strict in ('true','false')):
        raise ValueError('Input out of bounds')
    return [str(float(soc)), event, str(int(extra)), str(int(wait)), str(float(idle)), strict, sequence]


class Handler(BaseHTTPRequestHandler):
    def setup(self):
        super().setup()
        self.connection.settimeout(5)

    def send(self, code, body, kind='application/json; charset=utf-8'):
        self.send_response(code)
        self.send_header('Content-Type', kind)
        self.send_header('Content-Length', str(len(body)))
        self.send_header('Cache-Control', 'no-store')
        self.send_header('X-Content-Type-Options', 'nosniff')
        self.send_header('Referrer-Policy', 'no-referrer')
        self.send_header('Content-Security-Policy', "default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'")
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.headers.get('Host') != f'127.0.0.1:{self.server.server_port}' or self.headers.get('Sec-Fetch-Site') == 'cross-site':
            self.send(403,b'{"error":"Loopback origin only"}'); return
        try:
            if len(self.path)>1024: raise ValueError('Request too long')
            u=urlsplit(self.path)
            assets={'/':('index.html','text/html'),'/app.js':('app.js','application/javascript'),'/style.css':('style.css','text/css')}
            if u.path in assets and not u.query:
                f, kind=assets[u.path]; self.send(200,(HERE/f).read_bytes(),kind+'; charset=utf-8'); return
            if u.path!='/evaluate': self.send(404,b'{"error":"Unknown path"}'); return
            args=parse(u.query)
            result=subprocess.run(['java','-cp',str(self.server.jar),'com.chargeguardian.core.LabCli',*args],capture_output=True,timeout=8,check=True)
            data=json.loads(result.stdout)
            self.send(200,json.dumps(data,allow_nan=False).encode())
        except (ValueError, OverflowError): self.send(400,b'{"error":"Invalid simulation request"}')
        except (subprocess.SubprocessError, OSError): self.send(503,b'{"error":"Local engine unavailable"}')

    def log_message(self, format, *args):
        pass  # no request or user input persistence


def make_server(jar, port):
    server=HTTPServer(('127.0.0.1',port),Handler)
    server.jar=pathlib.Path(jar).resolve(strict=True)
    return server

if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--jar',required=True); p.add_argument('--port',type=int,default=8765); args=p.parse_args()
    with make_server(args.jar,args.port) as server:
        print(f'Offline SIL: http://127.0.0.1:{server.server_port}/',flush=True)
        try: server.serve_forever()
        except KeyboardInterrupt: pass
