
#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Genera un CSV normalizzato (schema FinGuide) usando:
- Nasdaq Trader (nasdaqlisted & otherlisted) -> Azioni & ETF
- CoinGecko (/coins/list) -> Crypto
- Bond sintetici -> per varietà
Output: id,name,category,risk,horizon,liquidity,fee_bps,expected_return_pct,esg_score,tags,extensions
"""

import argparse
import csv
import io
import json
import os
import re
import sys
from typing import Dict, Iterable, List, Tuple

import requests

def jdump(obj: dict) -> str:
    return json.dumps(obj, separators=(",", ":"), ensure_ascii=False)

def write_csv(path: str, rows: Iterable[Dict[str, str]]) -> None:
    fieldnames = [
        "id","name","category","risk","horizon","liquidity",
        "fee_bps","expected_return_pct","esg_score","tags","extensions"
    ]
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=fieldnames)
        w.writeheader()
        for r in rows:
            out = {k: ("" if r.get(k) is None else str(r.get(k))) for k in fieldnames}
            w.writerow(out)

def defaults_for_category(cat: str) -> Tuple[str, str, str, int]:
    if cat == "ETF_BOND":
        return ("LOW","MEDIUM","HIGH",12)
    if cat == "ETF_EQUITY":
        return ("HIGH","LONG","HIGH",20)
    if cat == "EQUITY":
        return ("MEDIUM","LONG","HIGH",0)
    if cat == "CRYPTO":
        return ("HIGH","LONG","HIGH",0)
    if cat == "BOND_SINGLE":
        return ("MEDIUM","LONG","MEDIUM",0)
    return ("MEDIUM","MEDIUM","MEDIUM",0)

def pick_etf_category_by_name(name: str) -> str:
    n = (name or "").lower()
    bond_kw = ("bond","fixed income","treasury","aggregate","corp","corporate","govt","government","usd ig","hy","high yield","short duration","tips")
    return "ETF_BOND" if any(k in n for k in bond_kw) else "ETF_EQUITY"

NASDAQ_URLS = {
    "nasdaq": "https://www.nasdaqtrader.com/dynamic/SymDir/nasdaqlisted.txt",
    "other":  "https://www.nasdaqtrader.com/dynamic/SymDir/otherlisted.txt",
}

def fetch_text(url: str) -> str:
    r = requests.get(url, timeout=60)
    r.raise_for_status()
    return r.text

def parse_psv(text: str) -> List[dict]:
    lines = [ln for ln in text.splitlines() if ln.strip()]
    if not lines:
        return []
    header = [h.strip() for h in lines[0].split("|")]
    rows = []
    for ln in lines[1:]:
        if ln.startswith("File Creation Time"):
            continue
        parts = [p.strip() for p in ln.split("|")]
        if len(parts) != len(header):
            continue
        rows.append(dict(zip(header, parts)))
    return rows

def map_nasdaq_to_products(nasdaq_rows: List[dict], max_stocks: int, max_etfs: int, exchange_hint: str) -> Tuple[List[dict], int, int]:
    prods = []
    n_stock = 0
    n_etf = 0
    for r in nasdaq_rows:
        symbol = r.get("Symbol") or r.get("ACT Symbol") or ""
        name = r.get("Security Name") or ""
        etf_flag = (r.get("ETF") or "").upper() == "Y"
        if not symbol or not name:
            continue

        exch = exchange_hint
        if "Exchange" in r:
            m = r.get("Exchange","").upper()
            exch = {"A":"AMEX","N":"NYSE","P":"ARCA"}.get(m, exch)

        pid = f"{symbol}.{exch}"
        if etf_flag and n_etf < max_etfs:
            cat = pick_etf_category_by_name(name)
            risk,horizon,liq,fee = defaults_for_category(cat)
            tags = "etf|bond" if cat == "ETF_BOND" else "etf|equity"
            prods.append({
                "id": pid,
                "name": name,
                "category": cat,
                "risk": risk,
                "horizon": horizon,
                "liquidity": liq,
                "fee_bps": fee,
                "expected_return_pct": "",
                "esg_score": "",
                "tags": tags,
                "extensions": jdump({"src":"nasdaqtrader","symbol":symbol,"exchange":exch,"etf":True})
            })
            n_etf += 1
        elif (not etf_flag) and n_stock < max_stocks:
            cat = "EQUITY"
            risk,horizon,liq,fee = defaults_for_category(cat)
            prods.append({
                "id": pid,
                "name": name,
                "category": cat,
                "risk": risk,
                "horizon": horizon,
                "liquidity": liq,
                "fee_bps": fee,
                "expected_return_pct": "",
                "esg_score": "",
                "tags": "equity|stock",
                "extensions": jdump({"src":"nasdaqtrader","symbol":symbol,"exchange":exch,"etf":False})
            })
            n_stock += 1

        if n_stock >= max_stocks and n_etf >= max_etfs:
            break

    return prods, n_stock, n_etf

def load_from_nasdaq(max_stocks: int, max_etfs: int) -> List[dict]:
    out: List[dict] = []

    try:
        txt = fetch_text(NASDAQ_URLS["nasdaq"])
        rows = parse_psv(txt)
        prods, s, e = map_nasdaq_to_products(rows, max_stocks, max_etfs, "NASDAQ")
        out.extend(prods)
        max_stocks -= s; max_etfs -= e
    except Exception as ex:
        print(f"!! Nasdaq nasdaqlisted errore: {ex}", file=sys.stderr)

    if max_stocks > 0 or max_etfs > 0:
        try:
            txt = fetch_text(NASDAQ_URLS["other"])
            rows = parse_psv(txt)
            prods, s, e = map_nasdaq_to_products(rows, max_stocks, max_etfs, "OTHER")
            out.extend(prods)
        except Exception as ex:
            print(f"!! Nasdaq otherlisted errore: {ex}", file=sys.stderr)
    return out

def load_from_coingecko(max_coins: int) -> List[dict]:
    url = "https://api.coingecko.com/api/v3/coins/list"
    try:
        r = requests.get(url, timeout=60, headers={"Accept":"application/json"})
        r.raise_for_status()
        data = r.json()
    except Exception as ex:
        print(f"!! CoinGecko errore: {ex}", file=sys.stderr)
        return []

    data = sorted(data, key=lambda x: (x.get("name") or "").lower())
    data = data[:max_coins]

    prods = []
    for c in data:
        cid = c.get("id"); name = c.get("name"); sym = c.get("symbol")
        if not cid or not name:
            continue
        risk,horizon,liq,fee = defaults_for_category("CRYPTO")
        prods.append({
            "id": f"cg-{cid}",
            "name": name,
            "category": "CRYPTO",
            "risk": risk,
            "horizon": horizon,
            "liquidity": liq,
            "fee_bps": fee,
            "expected_return_pct": "",
            "esg_score": "",
            "tags": "crypto",
            "extensions": jdump({"src":"coingecko","cg_id":cid,"symbol":sym})
        })
    return prods

def generate_synthetic_bonds(n: int) -> List[dict]:
    if n <= 0:
        return []
    issuers = [
        "Alpha Corp","Beta Industries","Gamma Holdings","Delta Energy","Epsilon Bank",
        "Zeta Telecom","Eta Pharma","Theta Tech","Iota Retail","Kappa Utilities"
    ]
    maturities = [2027,2028,2029,2030,2032,2035,2040]
    coupons = [2.00,2.50,3.00,3.50,4.00,4.25]
    out = []
    for i in range(n):
        issuer = issuers[i % len(issuers)]
        mat = maturities[i % len(maturities)]
        cpn = coupons[i % len(coupons)]
        name = f"{issuer} {cpn:.2f}% {mat}"
        pid = f"bond-{re.sub(r'[^A-Za-z0-9]+','',issuer).lower()}-{mat}-{int(cpn*100)}"
        risk,horizon,liq,fee = defaults_for_category("BOND_SINGLE")
        out.append({
            "id": pid,
            "name": name,
            "category": "BOND_SINGLE",
            "risk": risk,
            "horizon": horizon,
            "liquidity": liq,
            "fee_bps": fee,
            "expected_return_pct": "",
            "esg_score": "",
            "tags": "bond|corporate",
            "extensions": jdump({"src":"synthetic","coupon_pct":cpn,"maturity_year":mat})
        })
    return out

def main():
    ap = argparse.ArgumentParser(description="Genera products.csv per FinGuide (no API key)")
    ap.add_argument("--outfile", default="products.generated.csv", help="Percorso file CSV di output")
    ap.add_argument("--max-stocks", type=int, default=300, help="Max azioni")
    ap.add_argument("--max-etfs", type=int, default=200, help="Max ETF")
    ap.add_argument("--max-crypto", type=int, default=300, help="Max crypto (CoinGecko)")
    ap.add_argument("--bonds", type=int, default=40, help="Obbligazioni sintetiche")
    args = ap.parse_args()

    all_rows: List[Dict[str, str]] = []

    print(">> Scarico azioni/ETF da Nasdaq Trader...")
    all_rows.extend(load_from_nasdaq(args.max_stocks, args.max_etfs))
    print(f"   Totale strumenti equity/ETF raccolti: {sum(1 for r in all_rows if r['category'] in ('EQUITY','ETF_EQUITY','ETF_BOND'))}")

    print(">> Scarico crypto da CoinGecko...")
    cg = load_from_coingecko(args.max_crypto)
    all_rows.extend(cg)
    print(f"   Crypto incluse: {len(cg)}")

    if args.bonds > 0:
        print(">> Genero obbligazioni sintetiche...")
        bonds = generate_synthetic_bonds(args.bonds)
        all_rows.extend(bonds)
        print(f"   Bond inclusi: {len(bonds)}")

    uniq = {}
    for r in all_rows:
        uniq[r["id"]] = r
    result = list(uniq.values())

    write_csv(args.outfile, result)
    print(f">> Scritto: {args.outfile} con {len(result)} strumenti.")

if __name__ == "__main__":
    main()
