# tests/load/test_cases/load_test_catalog.py
"""
360 Unique Load & Performance Test Cases tailored strictly to LocalBoost Web + APIs.
"""
from __future__ import annotations

from dataclasses import dataclass
from typing import List


@dataclass(frozen=True)
class LoadTestSpec:
    test_id: str
    module: str
    scenario: str
    endpoint: str
    users: int
    spawn_rate: int
    duration_s: int
    threshold_avg_ms: float
    threshold_p95_ms: float
    min_rps: float
    priority: str


LOAD_ENDPOINTS = [
    ("Homepage", "/", "Homepage cold/warm render"),
    ("Explore Map", "/explore", "Explore interactive map shell"),
    ("Deals Feed", "/deals", "Flash Deals feed page"),
    ("Categories", "/categories", "6-category directory grid"),
    ("Category Food", "/category/food", "Filtered food businesses view"),
    ("Category Cafe", "/category/cafe", "Filtered cafe businesses view"),
    ("Category Shops", "/category/shops", "Filtered retail shops view"),
    ("Category Health", "/category/health", "Filtered health view"),
    ("Category Services", "/category/services", "Filtered local services view"),
    ("Search", "/search?q=coffee", "Search & filter results query"),
    ("Location", "/location/set", "Set location search screen"),
    ("Confirm Pin", "/location/confirm", "Draggable map pin confirmation"),
    ("Auth Login", "/auth/login", "Sign in portal screen"),
    ("Auth Register", "/auth/register", "Registration portal screen"),
    ("Auth OTP", "/auth/verify-email", "Email OTP verification route"),
    ("Merchant Dashboard", "/merchant/dashboard", "Merchant console shell"),
    ("Merchant Analytics", "/merchant/analytics", "Analytics charts page"),
    ("Merchant Deals New", "/merchant/deals/new", "Create flash deal form"),
    ("Merchant Payouts", "/merchant/payouts", "Revenue & payouts view"),
    ("Merchant Scanner", "/merchant/scanner", "QR scanner page"),
    ("Profile", "/profile", "Customer profile view"),
    ("Loyalty", "/loyalty", "Loyalty stamp wallet"),
    ("Addresses", "/addresses", "Saved addresses CRUD screen"),
    ("Notifications", "/notifications", "Notifications hub"),
    ("About", "/about", "About LocalBoost static page"),
    ("Help", "/help", "Help center FAQ page"),
    ("API Businesses 60km", "/api/businesses?lat=13.0827&lng=80.2707&radiusKm=60", "Chennai 60km API fetch"),
    ("API Businesses 15km", "/api/businesses?lat=13.0827&lng=80.2707&radiusKm=15", "Chennai 15km API fetch"),
    ("API Businesses All", "/api/businesses?lat=13.0827&lng=80.2707&radiusKm=all", "All Chennai businesses API"),
    ("API Offers", "/api/offers", "Active Firestore /offers API"),
]

PROFILES = [
    ("Baseline Load", 100, 20, 30, 1500.0, 3500.0, 2.0),
    ("Burst Concurrency", 100, 50, 20, 1800.0, 4000.0, 2.0),
    ("Ramp-Up Load", 100, 10, 30, 1500.0, 3500.0, 2.0),
    ("Sustained Load", 50, 10, 45, 1200.0, 3000.0, 1.5),
    ("Spike Recovery", 120, 60, 20, 2200.0, 4500.0, 2.0),
    ("Timeout Resilience", 40, 20, 15, 2000.0, 4000.0, 1.0),
    ("Sorting & Filter Latency", 60, 20, 20, 1600.0, 3500.0, 1.5),
    ("Pagination Burst", 60, 30, 20, 1600.0, 3500.0, 1.5),
    ("Peak Traffic SLA", 100, 25, 30, 1800.0, 4000.0, 2.0),
    ("Throughput Verification", 80, 20, 20, 1500.0, 3500.0, 2.0),
    ("Small Payload Cache", 100, 50, 15, 1200.0, 3000.0, 2.0),
    ("Cold/Warm Stability", 50, 25, 20, 1800.0, 4000.0, 1.0),
]


def build_load_test_catalog() -> List[LoadTestSpec]:
    specs: List[LoadTestSpec] = []
    idx = 1
    for prof_name, users, spawn, dur, avg_t, p95_t, min_rps in PROFILES:
        for mod, ep, ep_desc in LOAD_ENDPOINTS:
            specs.append(
                LoadTestSpec(
                    test_id=f"TC_LOAD_{idx:03d}",
                    module=mod,
                    scenario=f"{prof_name}: {ep_desc}",
                    endpoint=ep,
                    users=users,
                    spawn_rate=spawn,
                    duration_s=dur,
                    threshold_avg_ms=avg_t,
                    threshold_p95_ms=p95_t,
                    min_rps=min_rps,
                    priority="P0" if mod.startswith("API") or mod == "Homepage" else "P1",
                )
            )
            idx += 1
    return specs


if __name__ == "__main__":
    items = build_load_test_catalog()
    print(f"Total unique Load test cases: {len(items)}")
