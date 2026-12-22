"""Nightly check: compare account counts from the portal with the audit log. Run by cron, not by the app."""
import os
import urllib.parse
import urllib.request

BASE = os.environ.get("PORTAL_URL", "http://localhost:8080")


def fetch(path, params=None):
    url = BASE + path + ("?" + urllib.parse.urlencode(params) if params else "")
    with urllib.request.urlopen(url, timeout=10) as res:
        return res.read().decode("utf-8")


def fetch_accounts(user):
    return fetch("/accounts", {"user": user})


def fetch_audit():
    return fetch("/admin/audit")


def count_transfers(audit_text):
    return sum(1 for line in audit_text.splitlines() if " TRANSFER" in line)


def reconcile(user):
    accounts = fetch_accounts(user)
    transfers = count_transfers(fetch_audit())
    return {"user": user, "accounts": accounts, "transfers_in_audit": transfers}


def unused_report_header():
    return "NexaBank reconciliation"


def main():
    print(reconcile(os.environ.get("RECON_USER", "alice")))


if __name__ == "__main__":
    main()
