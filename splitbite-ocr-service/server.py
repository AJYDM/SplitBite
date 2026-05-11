from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

OCR_TEXT = """青春食堂外卖订单
香辣鸡腿饭 x1 18.00
番茄牛腩饭 x1 22.00
柠檬茶 x2 12.00
菜品小计 52.00
满减优惠 -8.00
配送费 4.00
包装费 3.00
实付 51.00
"""


class OcrHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path == "/health":
            self.send_response(200)
            self.end_headers()
            self.wfile.write(b"ok")
            return
        self.send_error(404)

    def do_POST(self):
        if self.path != "/ocr":
            self.send_error(404)
            return
        length = int(self.headers.get("Content-Length", "0"))
        if length:
            self.rfile.read(length)
        payload = OCR_TEXT.encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "text/plain; charset=utf-8")
        self.send_header("Content-Length", str(len(payload)))
        self.end_headers()
        self.wfile.write(payload)

    def log_message(self, format, *args):
        print("%s - %s" % (self.address_string(), format % args))


if __name__ == "__main__":
    server = ThreadingHTTPServer(("127.0.0.1", 8866), OcrHandler)
    print("SplitBite OCR adapter listening on http://localhost:8866/ocr")
    server.serve_forever()
