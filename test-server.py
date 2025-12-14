#!/usr/bin/env python3
"""
Simple test HTTP server to receive requests from the Minecraft mod.
Run this before starting the Minecraft server to see the requests.
"""
from http.server import BaseHTTPRequestHandler, HTTPServer
import json
from datetime import datetime

class RequestHandler(BaseHTTPRequestHandler):
    def do_POST(self):
        content_length = int(self.headers['Content-Length'])
        body = self.rfile.read(content_length).decode('utf-8')
        
        print(f"\n{'='*60}")
        print(f"[{datetime.now()}] POST /mc_co")
        print(f"{'='*60}")
        print(f"Body: {body}")
        try:
            data = json.loads(body)
            print(f"Parsed JSON:")
            print(json.dumps(data, indent=2))
        except:
            pass
        print(f"{'='*60}\n")
        
        self.send_response(200)
        self.send_header('Content-type', 'application/json')
        self.end_headers()
        self.wfile.write(b'{"status":"ok"}')
    
    def do_DELETE(self):
        content_length = int(self.headers.get('Content-Length', 0))
        body = ""
        if content_length > 0:
            body = self.rfile.read(content_length).decode('utf-8')
        
        print(f"\n{'='*60}")
        print(f"[{datetime.now()}] DELETE /mc_co")
        print(f"{'='*60}")
        if body:
            print(f"Body: {body}")
            try:
                data = json.loads(body)
                print(f"Parsed JSON:")
                print(json.dumps(data, indent=2))
            except:
                pass
        print(f"{'='*60}\n")
        
        self.send_response(200)
        self.send_header('Content-type', 'application/json')
        self.end_headers()
        self.wfile.write(b'{"status":"ok"}')
    
    def log_message(self, format, *args):
        # Suppress default logging
        pass

def run_server(port=5000):
    server_address = ('', port)
    httpd = HTTPServer(server_address, RequestHandler)
    print(f"Test HTTP server running on http://localhost:{port}/mc_co")
    print("Waiting for requests from Minecraft mod...")
    print("Press Ctrl+C to stop\n")
    httpd.serve_forever()

if __name__ == '__main__':
    try:
        run_server(port=25565)
    except KeyboardInterrupt:
        print("\nServer stopped.")
