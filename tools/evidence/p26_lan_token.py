"""Roadmap P26.2 / P26.5 on a real device: a LAN client with and without the access token.

Needs the plugin debug build and its androidTest APK (EvidenceHelperTest), a computer on the same
local network as the phone, and someone at the phone for one pairing confirmation.

Every helper force-stops the plugin package, so each phase starts the listener again (a drawer
listener comes back through the host, otherwise `START_SERVER` through adb):

- A: LAN on, token required. No token and a wrong token get 401; the configuration the settings
  page copies for the LAN address carries the token and lists the tools (that client name was
  recorded as paired over the LAN with the token beforehand, so no prompt).
- B: token switched off. The copied configuration has no credential; a tokenless client
  initializes but gets PAIRING_REQUIRED until the phone allows it (an `ACTION:` line asks for
  that), then lists the tools; a wrong token is ignored for it; another client name from the same
  computer, and the token-paired name with or without the token, still need pairing; loopback
  through adb forward without the token gets 401.
- C: token switched on again. The token is unchanged, the tokenless client gets 401 again and the
  old token lists the tools.

The listener scope, the token switch and the listener state are restored and every evidence
pairing is revoked afterwards. Neither the token nor any address is printed or stored; the report
keeps statuses, error codes, counts and address classes.

    py tools/evidence/p26_lan_token.py --serial <serial>
"""
from __future__ import annotations

import argparse
import datetime
import ipaddress
import json
import pathlib
import sys
import time
import urllib.parse

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))

from device import HOST_PACKAGE, PLUGIN_PACKAGE, Device, DeviceError, progress  # noqa: E402
from mcp_client import PAIRING_DENIED, PAIRING_REQUIRED, McpClient, McpError  # noqa: E402

REPO = pathlib.Path(__file__).resolve().parents[2]
TOKEN_CLIENT = "autojs6-evidence-lan-token"
TOKENLESS_CLIENT = "autojs6-evidence-lan-tokenless"
OTHER_CLIENT = "autojs6-evidence-lan-other"
# Matches the token pattern but was never issued.
WRONG_TOKEN = "evidence-wrong-token-" + "x" * 32


def lan_endpoint(state: dict) -> str | None:
    for endpoint in state.get("endpoints", []):
        host = urllib.parse.urlsplit(endpoint).hostname
        try:
            if host and not ipaddress.ip_address(host).is_loopback:
                return endpoint
        except ValueError:
            continue
    return None


def ensure_listener(device: Device, lan: bool = True, timeout: float = 60) -> dict:
    """Waits for the listener; starts it through adb when nothing brought it back within 15 s."""
    def ready():
        state = device.plugin_state()
        return state["running"] and (not lan or lan_endpoint(state)) and state

    deadline = time.monotonic() + 15
    while time.monotonic() < deadline:
        if state := ready():
            return state
        time.sleep(1)
    device.start_server()
    return device.wait_for("listener running" + (" on the LAN" if lan else ""), ready, timeout=timeout)


def failure(error: McpError) -> dict:
    data = error.data if isinstance(error.data, dict) else {}
    summary = {"ok": False, "httpStatus": error.http_status, "code": error.code}
    if data.get("code"):
        summary["dataCode"] = data["code"]
    if data.get("addressClass"):
        summary["addressClass"] = data["addressClass"]
    if data.get("fingerprint"):
        summary["fingerprint"] = data["fingerprint"]
        summary["addressBound"] = "address" in data
    if data.get("reason"):
        summary["reason"] = data["reason"]
    return summary


def attempt(url: str, token: str | None, client_name: str, credential: str) -> dict:
    """initialize, then tools/list; reports what happened without raising."""
    outcome: dict = {"client": client_name, "credential": credential}
    client = McpClient(url, token, client_name, timeout=20)
    try:
        try:
            client.initialize()
            outcome["initialize"] = {"ok": True}
        except McpError as error:
            outcome["initialize"] = failure(error)
            return outcome
        try:
            tools, _elapsed, _metas = client.list_all("tools/list", "tools")
            outcome["toolsList"] = {"ok": True, "count": len(tools)}
        except McpError as error:
            outcome["toolsList"] = failure(error)
        return outcome
    finally:
        client.close()


def copied(config: dict, endpoint: str, token: str) -> tuple[dict, str | None]:
    """What the copied generic configuration holds, without the token itself, and its credential."""
    server = config.get("mcpServers", {}).get("autojs6", {})
    authorization = (server.get("headers") or {}).get("Authorization")
    credential = authorization[len("Bearer "):] if authorization and authorization.startswith("Bearer ") else None
    return {
        "type": server.get("type"),
        "urlIsLanEndpoint": server.get("url") == endpoint,
        "carriesToken": authorization is not None,
        "tokenMatches": credential == token if authorization else None,
    }, credential


def wait_for_pairing(url: str, timeout: float) -> dict:
    """Polls tools/list as the tokenless client until the phone allows it; a denial on the phone ends the wait."""
    client = McpClient(url, None, TOKENLESS_CLIENT, timeout=20)
    outcome: dict = {"client": TOKENLESS_CLIENT, "credential": "none"}
    try:
        client.initialize()
        outcome["initialize"] = {"ok": True}
        try:
            tools, _elapsed, _metas = client.list_all("tools/list", "tools")
            outcome["firstToolsList"] = {"ok": True, "count": len(tools), "note": "already paired"}
            outcome["toolsList"] = outcome["firstToolsList"]
            return outcome
        except McpError as error:
            outcome["firstToolsList"] = failure(error)
            if error.code != PAIRING_REQUIRED:
                return outcome
        progress(f"ACTION: on the phone, allow the pairing request of \"{TOKENLESS_CLIENT}\" (shown as a local network client); "
                 f"ignore or deny any later request. Waiting up to {int(timeout)} s")
        started = time.monotonic()
        prompts = 1
        while time.monotonic() - started < timeout:
            time.sleep(3)
            try:
                tools, _elapsed, _metas = client.list_all("tools/list", "tools")
                outcome["toolsList"] = {"ok": True, "count": len(tools)}
                outcome["waitedSeconds"] = round(time.monotonic() - started)
                outcome["prompts"] = prompts
                return outcome
            except McpError as error:
                data = error.data if isinstance(error.data, dict) else {}
                if error.code == PAIRING_REQUIRED and data.get("firstRequest"):
                    prompts += 1
                    progress(f"the request expired and was asked again (prompt {prompts})")
                elif error.code == PAIRING_DENIED and data.get("reason") == "denied":
                    outcome["toolsList"] = failure(error)
                    return outcome
        outcome["toolsList"] = {"ok": False, "timeout": True}
        return outcome
    finally:
        client.close()


def run(device: Device, args) -> dict:
    report: dict = {
        "scenario": "p26-lan-token",
        "startedAt": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "device": device.facts(),
        "packages": {name: device.package(pkg) for name, pkg in (("host", HOST_PACKAGE), ("plugin", PLUGIN_PACKAGE))},
        "phases": {},
    }
    was_running = device.plugin_state()["running"]
    report["listenerWasRunning"] = was_running
    progress("switching the listener to the LAN with the token required")
    previous = device.set_lan_access("lan", True)
    report["previousConfig"] = {"scope": previous[0], "requireToken": previous[1]}
    token = None
    try:
        endpoint = lan_endpoint(ensure_listener(device))
        progress("reading the token, pre-pairing the token client over the LAN, copying its configuration")
        token, report["tokenSource"] = device.read_token("instrumentation")
        report["tokenPairing"] = device.pre_pair(TOKEN_CLIENT, "lan")
        config_a = device.client_config(endpoint)
        if lan_endpoint(ensure_listener(device)) != endpoint:
            raise DeviceError("the LAN address changed during the run")

        progress("phase A: token required")
        phase_a: dict = {}
        phase_a["copiedConfig"], credential = copied(config_a, endpoint, token)
        phase_a["noToken"] = attempt(endpoint, None, TOKEN_CLIENT, "none")
        phase_a["wrongToken"] = attempt(endpoint, WRONG_TOKEN, TOKEN_CLIENT, "wrong")
        phase_a["copiedConfigClient"] = attempt(endpoint, credential, TOKEN_CLIENT, "copied configuration")
        report["phases"]["A"] = phase_a

        progress("switching the token off and copying the configuration again")
        device.set_lan_access("lan", False)
        config_b = device.client_config(endpoint)
        state = ensure_listener(device)
        if lan_endpoint(state) != endpoint:
            raise DeviceError("the LAN address changed during the run")

        progress("phase B: token off")
        phase_b: dict = {}
        phase_b["copiedConfig"], credential_b = copied(config_b, endpoint, token)
        phase_b["copiedConfigCredential"] = credential_b is not None
        phase_b["tokenlessPairing"] = wait_for_pairing(endpoint, args.pairing_timeout)
        phase_b["wrongTokenIgnored"] = attempt(endpoint, WRONG_TOKEN, TOKENLESS_CLIENT, "wrong")
        phase_b["otherClientName"] = attempt(endpoint, None, OTHER_CLIENT, "none")
        phase_b["tokenPairedNameWithoutToken"] = attempt(endpoint, None, TOKEN_CLIENT, "none")
        phase_b["tokenPairedNameWithToken"] = attempt(endpoint, token, TOKEN_CLIENT, "token")
        with device.forward(state["port"]) as local_port:
            phase_b["loopbackNoToken"] = attempt(f"http://127.0.0.1:{local_port}/mcp", None, TOKENLESS_CLIENT, "none")
        report["phases"]["B"] = phase_b

        progress("switching the token on again")
        device.set_lan_access("lan", True)
        token_again, _source = device.read_token("instrumentation")
        ensure_listener(device)
        progress("phase C: token required again")
        phase_c: dict = {"tokenUnchanged": token_again == token}
        phase_c["tokenlessClient"] = attempt(endpoint, None, TOKENLESS_CLIENT, "none")
        phase_c["oldToken"] = attempt(endpoint, token, TOKEN_CLIENT, "token")
        report["phases"]["C"] = phase_c
    finally:
        progress("revoking the evidence pairings and restoring the configuration")
        try:
            report["revokedPairings"] = device.revoke_clients(TOKEN_CLIENT, TOKENLESS_CLIENT, OTHER_CLIENT)
        finally:
            device.set_lan_access(*previous)
            report["restoredConfig"] = True
            if was_running:
                ensure_listener(device, lan=previous[0] == "lan")
            else:
                device.stop_server()
            report["listenerRestored"] = "running" if was_running else "stopped"
    report["checks"] = checks(report)
    text = json.dumps(report)
    if token and token in text:
        raise DeviceError("the report would contain the token")
    return report


def ok(outcome: dict, step: str) -> bool:
    return bool(outcome.get(step, {}).get("ok"))


def status(outcome: dict, step: str) -> int | None:
    return outcome.get(step, {}).get("httpStatus")


def pairing_required(outcome: dict) -> bool:
    return ok(outcome, "initialize") and outcome.get("toolsList", {}).get("code") == PAIRING_REQUIRED


def checks(report: dict) -> list[dict]:
    a, b, c = (report["phases"].get(key, {}) for key in "ABC")
    tokenless = b.get("tokenlessPairing", {})
    first = tokenless.get("firstToolsList", {})
    items = [
        ("A: no token is refused with 401", status(a.get("noToken", {}), "initialize") == 401),
        ("A: a wrong token is refused with 401", status(a.get("wrongToken", {}), "initialize") == 401),
        ("A: the copied LAN configuration carries the token", a.get("copiedConfig", {}).get("carriesToken") is True
         and a.get("copiedConfig", {}).get("tokenMatches") is True and a.get("copiedConfig", {}).get("urlIsLanEndpoint") is True),
        ("A: the copied configuration lists the tools over the LAN", ok(a.get("copiedConfigClient", {}), "toolsList")),
        ("B: the copied LAN configuration has no credential", b.get("copiedConfig", {}).get("carriesToken") is False
         and b.get("copiedConfig", {}).get("urlIsLanEndpoint") is True),
        ("B: a tokenless client initializes", ok(tokenless, "initialize")),
        ("B: an unpaired tokenless client cannot list tools", first.get("code") == PAIRING_REQUIRED
         and first.get("addressClass") == "lan" and first.get("addressBound") is True),
        ("B: after the phone allowed it, the tokenless client lists the tools", ok(tokenless, "toolsList")),
        ("B: a wrong token is ignored for the paired tokenless client", ok(b.get("wrongTokenIgnored", {}), "toolsList")),
        ("B: another client name from the same computer needs pairing", pairing_required(b.get("otherClientName", {}))),
        ("B: a token pairing does not cover the client without the token", pairing_required(b.get("tokenPairedNameWithoutToken", {}))),
        ("B: the Authorization header is ignored on the LAN", pairing_required(b.get("tokenPairedNameWithToken", {}))),
        ("B: loopback without the token is refused with 401", status(b.get("loopbackNoToken", {}), "initialize") == 401),
        ("C: the token is unchanged after switching it on again", c.get("tokenUnchanged") is True),
        ("C: the tokenless client is refused with 401 again", status(c.get("tokenlessClient", {}), "initialize") == 401),
        ("C: the old token lists the tools", ok(c.get("oldToken", {}), "toolsList")),
    ]
    return [{"check": name, "pass": passed} for name, passed in items]


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--serial", required=True)
    parser.add_argument("--pairing-timeout", type=float, default=600, help="seconds to wait for Allow on the phone")
    parser.add_argument("--out", type=pathlib.Path, default=None)
    args = parser.parse_args()
    device = Device(args.serial)
    report = run(device, args)
    stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    out = args.out or REPO / "build" / "evidence" / f"p26-lan-token-{args.serial}-{stamp}.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    passed = sum(1 for item in report["checks"] if item["pass"])
    for item in report["checks"]:
        print(("PASS " if item["pass"] else "FAIL ") + item["check"])
    print(f"{passed} / {len(report['checks'])} checks passed; report: {out.relative_to(REPO) if out.is_relative_to(REPO) else out}")
    return 0 if passed == len(report["checks"]) else 1


if __name__ == "__main__":
    sys.exit(main())
