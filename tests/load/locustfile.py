# tests/load/locustfile.py
from __future__ import annotations

import os
import random
from locust import HttpUser, between, task


class LocalBoostWebUser(HttpUser):
    wait_time = between(0.1, 0.5)
    host = os.environ.get("BASE_URL", "http://127.0.0.1:3000")

    def _check(self, path: str, name: str, allow_admin_unconfigured: bool = False):
        with self.client.get(path, name=name, catch_response=True, timeout=15) as res:
            if res.status_code == 200:
                res.success()
            elif allow_admin_unconfigured and res.status_code == 500 and "Firebase Admin not configured" in (res.text or ""):
                res.success()
            elif res.status_code in (404,) and "nonexistent" in path:
                res.success()
            else:
                res.failure(f"HTTP {res.status_code} on {path}")

    @task(5)
    def load_home(self):
        self._check("/", "GET /")

    @task(4)
    def api_businesses_60km(self):
        self._check("/api/businesses?lat=13.0827&lng=80.2707&radiusKm=60", "GET /api/businesses (60km)", allow_admin_unconfigured=True)

    @task(3)
    def api_businesses_15km(self):
        self._check("/api/businesses?lat=13.0827&lng=80.2707&radiusKm=15", "GET /api/businesses (15km)", allow_admin_unconfigured=True)

    @task(3)
    def api_offers(self):
        self._check("/api/offers", "GET /api/offers", allow_admin_unconfigured=True)

    @task(3)
    def load_explore_and_deals(self):
        self._check("/explore", "GET /explore")
        self._check("/deals", "GET /deals")

    @task(3)
    def load_categories(self):
        slug = random.choice(["food", "cafe", "shops", "health", "services", "all"])
        self._check("/categories", "GET /categories")
        self._check(f"/category/{slug}", f"GET /category/{slug}")

    @task(2)
    def load_search_and_location(self):
        q = random.choice(["coffee", "biryani", "salon", "pharmacy", "chennai"])
        self._check(f"/search?q={q}", "GET /search?q=...")
        self._check("/location/set", "GET /location/set")

    @task(2)
    def load_auth_and_static(self):
        self._check("/auth/login", "GET /auth/login")
        self._check("/auth/register", "GET /auth/register")
        self._check("/about", "GET /about")
        self._check("/help", "GET /help")

    @task(1)
    def load_merchant_routes(self):
        self._check("/merchant/dashboard", "GET /merchant/dashboard")
        self._check("/merchant/analytics", "GET /merchant/analytics")
        self._check("/profile", "GET /profile")
