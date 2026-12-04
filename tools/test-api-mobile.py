#!/usr/bin/env python3
"""Prueba de integración de la API con datos locales aislados."""
import json
import os
import urllib.error
import urllib.request

BASE = os.environ.get("FACTUFLASH_TEST_API", "http://127.0.0.1:8765/api/v1")
EMAIL = "mobile-test@example.test"
PASSWORD = "Mobile-Test-2026!"
CAPTCHA = "XXXX.DUMMY.TOKEN.XXXX"


def request(path, method="GET", payload=None, token=None, expected=200):
    headers = {"Accept": "application/json"}
    data = None
    if payload is not None:
        headers["Content-Type"] = "application/json"
        data = json.dumps(payload).encode()
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as response:
            status, body = response.status, response.read()
    except urllib.error.HTTPError as error:
        status, body = error.code, error.read()
    if status != expected:
        raise AssertionError(f"{method} {path}: se esperaba HTTP {expected}, llegó {status}: {body[:300]!r}")
    return json.loads(body) if body else {}


bad = request("/auth/login", method="POST",
              payload={"email": EMAIL, "password": "incorrecta", "captcha_token": CAPTCHA},
              expected=422)
login = request("/auth/login", method="POST",
                payload={"email": EMAIL, "password": PASSWORD, "captcha_token": CAPTCHA})
token = login.get("token")
if not token or not login.get("user", {}).get("id"):
    raise AssertionError("El login no devolvió usuario y token.")
request("/auth/me", token=token)
request("/dashboard/stats", token=token)
products = request("/products?page=1", token=token)
customers = request("/customers?page=1", token=token)
request("/invoices?page=1", token=token)
request("/auth/logout", method="POST", token=token)
request("/auth/me", token=token, expected=401)
print("API móvil: login, sesión, panel, productos, clientes, facturas y cierre comprobados.")
