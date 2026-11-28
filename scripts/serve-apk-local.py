#!/usr/bin/env python3
"""Serve only the built APK/checksum to this phone's browser for Downloads export."""
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlsplit
import argparse
import shutil

ROOT = Path(__file__).resolve().parents[1] / 'output'

class DownloadHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        name = urlsplit(self.path).path.lstrip('/')
        if name not in ('Atmo-Glass-S26.apk', 'Atmo-Glass-S26.apk.sha256'):
            self.send_error(404)
            return
        path = ROOT / name
        if not path.is_file():
            self.send_error(404)
            return
        self.send_response(200)
        self.send_header('Content-Type', 'application/vnd.android.package-archive'
                         if name.endswith('.apk') else 'text/plain')
        self.send_header('Content-Disposition', f'attachment; filename="{name}"')
        self.send_header('Content-Length', str(path.stat().st_size))
        self.send_header('Cache-Control', 'no-store')
        self.end_headers()
        with path.open('rb') as stream:
            shutil.copyfileobj(stream, self.wfile)
        print('Delivered', name, path.stat().st_size, 'bytes', flush=True)

if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--port', type=int, default=8765)
    args = parser.parse_args()
    if not (ROOT/'Atmo-Glass-S26.apk').is_file():
        raise SystemExit('Build and sign the APK first')
    server = ThreadingHTTPServer(('127.0.0.1', args.port), DownloadHandler)
    print(f'Local APK download: http://127.0.0.1:{server.server_port}/Atmo-Glass-S26.apk', flush=True)
    server.serve_forever()
