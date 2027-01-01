import os
import json
import urllib.request
import urllib.error
from http.server import BaseHTTPRequestHandler, HTTPServer

API_KEY = os.environ.get("GEMINI_API_KEY", "")
MODEL = os.environ.get("GEMINI_MODEL", "gemini-2.5-flash")

class GeminiHandler(BaseHTTPRequestHandler):

    def send_json(self, status, data):
        body = json.dumps(data, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path == "/health":
            self.send_json(200, {
                "status": "running",
                "service": "CapCut Lite AI"
            })
        else:
            self.send_json(404, {"error": "Not found"})

    def do_POST(self):
        if self.path != "/chat":
            self.send_json(404, {"error": "Not found"})
            return

        if not API_KEY:
            self.send_json(503, {
                "error": "Gemini API key is not configured"
            })
            return

        try:
            size = int(self.headers.get("Content-Length", "0"))
            if size <= 0 or size > 20000:
                self.send_json(400, {"error": "Invalid request size"})
                return

            request_data = json.loads(self.rfile.read(size))
            prompt = str(request_data.get("message", "")).strip()

            if not prompt or len(prompt) > 4000:
                self.send_json(400, {
                    "error": "Message must be 1 to 4000 characters"
                })
                return

            instruction = (
                "You are CapCut Lite AI, a helpful video editing assistant. "
                "Reply in the user's language, preferably Hindi. "
                "Give safe, clear video editing suggestions. "
                "Do not claim that an edit has been applied unless the app "
                "actually confirms it."
            )

            payload = {
                "system_instruction": {
                    "parts": [{"text": instruction}]
                },
                "contents": [{
                    "role": "user",
                    "parts": [{"text": prompt}]
                }]
            }

            url = (
                "https://generativelanguage.googleapis.com/"
                "v1beta/models/" + MODEL +
                ":generateContent?key=" + API_KEY
            )

            data = json.dumps(payload).encode("utf-8")
            req = urllib.request.Request(
                url,
                data=data,
                headers={"Content-Type": "application/json"},
                method="POST"
            )

            with urllib.request.urlopen(req, timeout=60) as response:
                result = json.loads(response.read().decode("utf-8"))

            answer = result["candidates"][0]["content"]["parts"][0]["text"]
            self.send_json(200, {"reply": answer})

        except urllib.error.HTTPError as error:
            self.send_json(502, {
                "error": "Gemini request failed",
                "details": error.read().decode("utf-8", errors="replace")[:1000]
            })
        except Exception as error:
            self.send_json(500, {
                "error": "Server error",
                "details": str(error)
            })

    def log_message(self, format, *args):
        print(format % args)

if __name__ == "__main__":
    print("CapCut Lite AI Backend starting...")
    HTTPServer(("127.0.0.1", 8765), GeminiHandler).serve_forever()
