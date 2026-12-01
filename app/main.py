from __future__ import annotations

import os
import sys
import time


def main() -> int:
    required = ("BAO_ADDR", "BAO_ROLE", "PGHOST", "PGDATABASE")
    missing = [name for name in required if not os.environ.get(name)]
    if missing:
        print(f"Workload configuration is incomplete: {', '.join(missing)}", file=sys.stderr)
        return 2
    if not os.environ.get("BAO_CACERT"):
        print("BAO_CACERT must point to the trusted OpenBao CA certificate", file=sys.stderr)
        return 2
    # Intentionally do not log environment values or acquire credentials in this scaffold.
    print("Workload identity shell is configured; dynamic credential acquisition is not implemented.")
    while True:
        time.sleep(3600)


if __name__ == "__main__":
    raise SystemExit(main())
