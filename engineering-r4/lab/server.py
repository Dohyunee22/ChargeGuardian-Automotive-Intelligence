"""Loopback-only research SIL. No live data, vehicle commands or network calls."""
import argparse
import json
import math
import pathlib
import subprocess
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlsplit, parse_qs

EVENTS = set("NORMAL OCCUPIED STALE OFFLINE MISSING NO_FALLBACK NO_LOCATION CLOSED FAULT UNKNOWN MIXED FUTURE".split())
SEQUENCES = set("ACK STALE CONFLICT EXPIRE UPDATE DUPLICATE".split())
HERE = pathlib.Path(__file__).resolve().parent


def parse(query):
    q = parse_qs(query, strict_parsing=True, max_num_fields=12, keep_blank_values=True)
    keys = ('soc','event','extra','wait','idle','strict','sequence')
    more = ('capacity','efficiency','reserve','multiplier','plug')
    expanded = set(q) == set(keys + more)
    if (set(q) != set(keys) and not expanded) or any(len(v) != 1 or len(v[0]) > 32 for v in q.values()):
        raise ValueError('Expected one value per field')
    soc, event, extra, wait, idle, strict, sequence = (q[k][0] for k in keys)
    if not (math.isfinite(float(soc)) and 0 <= float(soc) <= 100 and 0 <= int(extra) <= 100 and 0 <= int(wait) <= 120 and math.isfinite(float(idle)) and 0 <= float(idle) <= 10 and event in EVENTS and sequence in SEQUENCES and strict in ('true','false')):
        raise ValueError('Input out of bounds')
    args = [str(float(soc)), event, str(int(extra)), str(int(wait)), str(float(idle)), strict, sequence]
    if expanded:
        import re
        values = [q[k][0] for k in more]
        if not all(re.fullmatch(r'[0-9]+(?:\.[0-9]+)?',x) for x in values[:4]):
            raise ValueError('Invalid number format')
        c,e,r,m = map(float,values[:4])
        if not (1 <= c <= 300 and .1 <= e <= 30 and 0 <= r <= 100 and 1 <= m <= 3 and values[4] in ('CCS1','CCS2','AC1','AC2')):
            raise ValueError('Invalid vehicle')
        # Shared mobile parser requires bounded decimal notation, not exponent strings.
        if any(len(x)>24 or not re.fullmatch(r'[0-9]+(?:\.[0-9]+)?',x) for x in values[:4]+[soc,idle]):
            raise ValueError('Invalid number format')
        args[0] = soc
        args[4] = idle
        args.extend(values)
    return args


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
        self.send_header('Cross-Origin-Resource-Policy', 'same-origin')
        self.send_header('X-Frame-Options', 'DENY')
        self.send_header('Content-Security-Policy', "default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'")
        try:
            self.end_headers()
            self.wfile.write(body)
        except (BrokenPipeError, ConnectionResetError):
            pass  # client cancelled or changed inputs

    def do_GET(self):
        hosts={f'127.0.0.1:{self.server.server_port}',f'localhost:{self.server.server_port}'}
        host=self.headers.get('Host','')
        origin=self.headers.get('Origin')
        site=self.headers.get('Sec-Fetch-Site')
        # Allow a browser following an external link to open the top-level page.
        # Do not relax API or asset cross-origin access; never bind to LAN interfaces.
        navigation=(self.path=='/' and self.headers.get('Sec-Fetch-Mode')=='navigate' and self.headers.get('Sec-Fetch-Dest')=='document')
        if host not in hosts or (origin is not None and origin!=f'http://{host}') or (site in ('cross-site','same-site') and not navigation):
            self.send(403,b'{"error":"Loopback origin only"}'); return
        try:
            if len(self.path)>1024: raise ValueError('Request too long')
            u=urlsplit(self.path)
            assets={'/':('index.html','text/html'),'/app.js':('app.js','application/javascript'),'/style.css':('style.css','text/css')}
            if u.path in assets and not u.query:
                f, kind=assets[u.path]; self.send(200,(HERE/f).read_bytes(),kind+'; charset=utf-8'); return
            if u.path=='/health' and not u.query:
                self.send(200,b'{"status":"ready","mode":"SIMULATION","engine":"r4-integrated"}'); return
            if u.path!='/evaluate': self.send(404,b'{"error":"Unknown path"}'); return
            args=parse(u.query)
            if not self.server.engine_slots.acquire(blocking=False):
                self.send(503,b'{"error":"Engine busy; retry"}'); return
            try:
                result=subprocess.run(['java','-cp',str(self.server.jar),'com.chargeguardian.core.LabCli',*args],capture_output=True,timeout=8,check=True)
            finally:
                self.server.engine_slots.release()
            try:
                data=json.loads(result.stdout)
                encoded=json.dumps(data,allow_nan=False).encode()
            except (ValueError, UnicodeError):
                self.send(503,b'{"error":"Invalid engine response"}'); return
            self.send(200,encoded)
        except (ValueError, OverflowError): self.send(400,b'{"error":"Invalid simulation request"}')
        except (subprocess.SubprocessError, OSError): self.send(503,b'{"error":"Local engine unavailable"}')

    def log_message(self, format, *args):
        pass  # no request or user input persistence


class LocalServer(ThreadingHTTPServer):
    daemon_threads=True
    def __init__(self,*args):
        self.connections=threading.BoundedSemaphore(8)
        self.engine_slots=threading.BoundedSemaphore(2)
        super().__init__(*args)
    def process_request(self,request,address):
        if not self.connections.acquire(blocking=False):
            self.shutdown_request(request); return
        try: super().process_request(request,address)
        except Exception:
            self.connections.release(); raise
    def process_request_thread(self,request,address):
        try: super().process_request_thread(request,address)
        finally: self.connections.release()


def make_server(jar, port):
    path=pathlib.Path(jar).resolve(strict=True)
    if not path.is_file(): raise ValueError('Expected compiled engine JAR')
    server=LocalServer(('127.0.0.1',port),Handler)
    server.jar=path
    return server

if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--jar',required=True); p.add_argument('--port',type=int,default=8765); args=p.parse_args()
    try: server=make_server(args.jar,args.port)
    except OSError as error: p.exit(1,f'Cannot start loopback lab on port {args.port}: {error}. Stop the old server or choose another port.\n')
    with server:
        print(f'Offline SIL: http://127.0.0.1:{server.server_port}/',flush=True)
        try: server.serve_forever()
        except KeyboardInterrupt: pass
