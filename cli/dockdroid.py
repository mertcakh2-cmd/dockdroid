#!/usr/bin/env python3
"""Usage: dockdroid.py METHOD /path ['{json}']"""
import sys
import urllib.error
import urllib.request

if len(sys.argv) < 3:
    sys.exit(__doc__)
data = sys.argv[3].encode() if len(sys.argv) > 3 else None
req = urllib.request.Request("http://127.0.0.1:2375" + sys.argv[2], data=data,
                             method=sys.argv[1].upper(),
                             headers={"Content-Type": "application/json"})
try:
    with urllib.request.urlopen(req) as res:
        print(res.read().decode(errors="replace"))
except urllib.error.URLError as e:
    sys.exit(e.read().decode() if hasattr(e, "read") else f"No connection: {e.reason}")
