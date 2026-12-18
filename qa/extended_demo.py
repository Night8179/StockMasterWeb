"""Load and verify the presentation dataset on the local PostgreSQL demo."""
import argparse
import http.cookiejar
import json
import subprocess
from pathlib import Path
from urllib.parse import urlencode, urlsplit
from urllib.request import HTTPCookieProcessor, build_opener

ROOT = Path(__file__).resolve().parents[1]
DEMO_USER = "analytics_demo"
DEMO_PASSWORD = "AnalyticsLocal21"
DEMO_PROJECT = "stockmaster-presentation"
EXPECTED_ROLLUPS = {
    "2026-12-01": (24, 56, 274700, 11445.83),
    "2026-12-08": (9, 22, 103100, 11455.56),
}
EXPECTED_TOP_REVENUE = {
    "Монитор View": 113400,
    "Клавиатура Pro": 50400,
    "Веб-камера Vision": 46800,
    "Мышь Air": 37500,
    "USB-хаб Link": 26600,
}
EXPECTED_DAILY_REVENUE = [37300, 20300, 52900, 0, 0, 22800, 38300, 40700, 38800, 23600, 0]


def verify(port):
    root_url = f"http://127.0.0.1:{port}"
    browser = build_opener(HTTPCookieProcessor(http.cookiejar.CookieJar()))
    form = urlencode({"username": DEMO_USER, "password": DEMO_PASSWORD}).encode()
    with browser.open(root_url + "/login", data=form, timeout=15) as result:
        if urlsplit(result.url).path.split(";")[0] != "/profile":
            raise RuntimeError("Demo seller login failed")

    for start, expected in EXPECTED_ROLLUPS.items():
        query = urlencode({"dateFrom": start, "dateTo": "2026-12-11"})
        with browser.open(root_url + "/seller/analytics/data?" + query, timeout=15) as result:
            data = json.load(result)
        actual = tuple(data[key] for key in ("totalSalesCount", "totalItemsSold",
                                            "totalRevenue", "averageCheck"))
        if actual != expected:
            raise RuntimeError(f"Unexpected totals for {start}: {actual}, expected {expected}")
        if start == "2026-12-01":
            ranking = dict(zip(data["topProductNames"], data["topProductRevenue"]))
            if ranking != EXPECTED_TOP_REVENUE or data["revenueByDay"] != EXPECTED_DAILY_REVENUE:
                raise RuntimeError("Product ranking or daily series differs from the presentation")
        print(f"{start} to 2026-12-11: {actual[0]} sales, {actual[1]} units, "
              f"{actual[2]} RUB, average {actual[3]:.2f} RUB")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    action = parser.add_mutually_exclusive_group(required=True)
    action.add_argument("--seed", action="store_true")
    action.add_argument("--check", action="store_true")
    parser.add_argument("--port", type=int, default=18080)
    args = parser.parse_args()
    if args.seed:
        sql = (ROOT / "qa" / "presentation-sales.sql").read_bytes()
        subprocess.run(["docker", "compose", "-p", DEMO_PROJECT, "exec", "-T",
                        "db", "psql", "-X", "-U", "stockmaster", "-d", "stockmaster"],
                       cwd=ROOT, input=sql, check=True)
    verify(args.port)


if __name__ == "__main__":
    main()
