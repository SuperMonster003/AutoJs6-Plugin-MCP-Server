"""The screen capture consent cooldown on a device (AutoJs6 issues roadmap P24, D20): no second dialog within 60 s.

With the AutoJs6 accessibility service unavailable, `screen_capture` falls back to MediaProjection and
the host shows its consent dialog. After the consent is denied (`--mode deny`: the maintainer taps the
system dialog) or left unanswered until the host gives up after 60 s (`--mode timeout`: nobody touches
the phone), an immediate second call of the same MCP session answers at once with the refusal and
`retryAfterMs`, and no dialog appears. A second MCP session of the same client is not affected: it gets
the dialog again (`--no-isolation` skips this step). Once the window has passed, the first session gets
the dialog again as well. Every dialog after the first is left to the host, which withdraws it after 60 s.

Dialogs are detected from the resumed activities in `dumpsys activity activities` (the host's
StartForResultActivity or the system MediaProjectionPermissionActivity), sampled about once a second
during each call. The report holds codes, messages, timings and dialog samples, never image data or the
token.

Needs the host androidTest APK (a held host session restarts AutoJs6, which leaves its accessibility
service unbound) or a drawer listener on a device whose AutoJs6 accessibility service is off. When the
service was on before, it is rebound at the end.

    py tools/evidence/consent_cooldown.py --serial <serial> --mode timeout
    py tools/evidence/consent_cooldown.py --serial <serial> --mode deny
"""
from __future__ import annotations

import argparse
import datetime
import json
import pathlib
import re
import sys
import threading
import time

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))

from device import HOST_A11Y_SERVICE, HOST_PACKAGE, PLUGIN_PACKAGE, Device, DeviceError, progress  # noqa: E402
from mcp_client import McpClient  # noqa: E402
from session import evidence_session  # noqa: E402
from tool_calls import call  # noqa: E402

CLIENT_NAME = "autojs6-evidence-consent-cooldown"
REPO = pathlib.Path(__file__).resolve().parents[2]
WINDOW_MS = 60_000
CAPTURE = ("screen_capture", {"maxWidth": 64})
DIALOG_MARKERS = ("mediaprojection", "startforresultactivity")
# A refusal from the cooldown never reaches the consent dialog; 5 s bound the probe for an existing projection.
IMMEDIATE_MS = 7_000
EXPECTED = {
    "deny": {"code": "CAPABILITY_DENIED", "fresh": "denied AutoJs6 screen capture consent"},
    "timeout": {"code": "TIMEOUT", "fresh": "got no answer on the phone"},
}


class DialogWatch(threading.Thread):
    """Samples the resumed activities and records the ones that belong to the consent dialog."""

    def __init__(self, device: Device, interval: float = 1.0):
        super().__init__(daemon=True)
        self.device = device
        self.interval = interval
        self.stopped = threading.Event()
        self.started_at = time.perf_counter()
        self.samples = 0
        self.first_hit_ms: int | None = None
        self.last_hit_ms: int | None = None
        self.components: set[str] = set()

    def run(self) -> None:
        while not self.stopped.is_set():
            try:
                out = self.device.shell("dumpsys", "activity", "activities", check=False, timeout=20)
            except Exception:  # noqa: BLE001 - a lost sample must not end the scenario
                out = ""
            self.samples += 1
            elapsed = round((time.perf_counter() - self.started_at) * 1000)
            for line in out.splitlines():
                if "ResumedActivity" not in line or not any(marker in line.lower() for marker in DIALOG_MARKERS):
                    continue
                if self.first_hit_ms is None:
                    self.first_hit_ms = elapsed
                self.last_hit_ms = elapsed
                self.components.update(m.group(1) for m in re.finditer(r"([\w.$]+/[\w.$]+)", line) if any(k in m.group(1).lower() for k in DIALOG_MARKERS))
            self.stopped.wait(self.interval)

    def stop(self) -> dict:
        self.stopped.set()
        self.join(timeout=30)
        return {"samples": self.samples, "shown": self.first_hit_ms is not None, "firstSeenMs": self.first_hit_ms,
                "lastSeenMs": self.last_hit_ms, "components": sorted(self.components)}


def capture_watched(device: Device, client, linger: float = 3.0) -> dict:
    watch = DialogWatch(device)
    watch.start()
    ok, structured, text, ms = call(client, *CAPTURE, timeout=180)
    time.sleep(linger)
    error = structured.get("error") or {}
    return {"ok": ok, "ms": ms, "code": error.get("code"), "message": error.get("message") or (text[:300] if not ok else None),
            "hint": error.get("hint"), "retryAfterMs": error.get("retryAfterMs"), "dialog": watch.stop()}


def accessibility_state(device: Device) -> dict:
    enabled = device.shell("settings", "get", "secure", "enabled_accessibility_services").strip()
    on = HOST_A11Y_SERVICE in enabled.split(":")
    return {"enabled": on, "crashed": on and device.host_accessibility_crashed()}


def run(device: Device, args) -> dict:
    expected = EXPECTED[args.mode]
    report: dict = {
        "scenario": f"p24-consent-cooldown-{args.mode}",
        "startedAt": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "device": device.facts(),
        "packages": {name: device.package(pkg) for name, pkg in (("host", HOST_PACKAGE), ("plugin", PLUGIN_PACKAGE))},
        "windowMs": WINDOW_MS,
        "checks": [],
    }

    def record(name: str, passed: bool, **facts):
        report["checks"].append({"check": name, "pass": bool(passed), **facts})
        progress(f"{'PASS' if passed else 'FAIL'} {name}")

    accessibility_before = accessibility_state(device)
    report["accessibilityBefore"] = accessibility_before
    hold = args.hold_seconds or (480 if args.isolation else 360)
    try:
        with evidence_session(device, report, CLIENT_NAME, hold_seconds=hold, token_source=args.token_source,
                              keep_pairing=args.keep_pairing) as client:
            state = accessibility_state(device)
            report["accessibilityInSession"] = state
            if state["enabled"] and not state["crashed"] and report["device"]["sdk"] >= 30:
                raise DeviceError("the AutoJs6 accessibility service is bound, so screen_capture would not ask for consent; "
                                  "switch it off (or let a held host session restart AutoJs6) and run again")

            if args.mode == "deny":
                progress("screen_capture now: deny the AutoJs6 screen capture dialog on the phone")
            else:
                progress("screen_capture now: leave the dialog alone, the host withdraws it after 60 s")
            first = capture_watched(device, client)
            report["first"] = first
            record("the first call shows the consent dialog", first["dialog"]["shown"], dialog=first["dialog"])
            record(f"the first call answers {expected['code']} and announces the 60 s window",
                   not first["ok"] and first["code"] == expected["code"] and expected["fresh"] in (first["message"] or "")
                   and "does not ask again for 60 s" in (first["message"] or "") and first["retryAfterMs"] == WINDOW_MS,
                   code=first["code"], retryAfterMs=first["retryAfterMs"], ms=first["ms"])
            refused_at = time.monotonic()

            second = capture_watched(device, client)
            report["second"] = second
            record("an immediate second call shows no dialog", not second["dialog"]["shown"], dialog=second["dialog"])
            record("an immediate second call is refused at once with the remaining wait",
                   not second["ok"] and second["code"] == expected["code"] and second["ms"] < IMMEDIATE_MS
                   and "does not ask again within 60 s" in (second["message"] or "")
                   and 0 < (second["retryAfterMs"] or 0) <= WINDOW_MS
                   and "accessibility service" in (second["hint"] or ""),
                   code=second["code"], ms=second["ms"], retryAfterMs=second["retryAfterMs"])

            if args.isolation:
                progress("a second MCP session of the same client: its dialog is left to time out")
                # The same forward and token, a new Mcp-Session-Id: the cooldown keys on the MCP session.
                with McpClient(client.url, client._token, CLIENT_NAME) as other:  # noqa: SLF001
                    other.initialize()
                    isolated = capture_watched(device, other, linger=1.0)
                report["otherSession"] = isolated
                record("another MCP session still gets the dialog (its own first refusal, not the cooldown)",
                       isolated["dialog"]["shown"] and "within 60 s" not in (isolated["message"] or ""),
                       dialog=isolated["dialog"], code=isolated["code"], ms=isolated["ms"])

            left = WINDOW_MS / 1000 - (time.monotonic() - refused_at)
            if left > 0:
                progress(f"waiting {left:.0f} s for the window to pass")
                time.sleep(left + 1)
            progress("the window has passed: the dialog comes back and is left to time out")
            third = capture_watched(device, client, linger=1.0)
            report["afterWindow"] = third
            record("after 60 s the same session gets the dialog again", third["dialog"]["shown"], dialog=third["dialog"],
                   code=third["code"], ms=third["ms"])
    finally:
        if accessibility_before["enabled"] and device.host_accessibility_crashed():
            progress("rebinding the AutoJs6 accessibility service")
            report["accessibilityRebound"] = device.rebind_host_accessibility()
    report["passed"] = all(check["pass"] for check in report["checks"])
    report["finishedAt"] = datetime.datetime.now().astimezone().isoformat(timespec="seconds")
    return report


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--serial", required=True)
    parser.add_argument("--mode", choices=("deny", "timeout"), required=True,
                        help="deny: the first dialog is denied on the phone; timeout: nobody answers it")
    parser.add_argument("--no-isolation", dest="isolation", action="store_false", help="skip the second MCP session")
    parser.add_argument("--hold-seconds", type=int, default=0, help="how long a held host session stays open (default 480, 360 without isolation)")
    parser.add_argument("--token-source", choices=("auto", "env", "instrumentation", "dumpsys"), default="auto")
    parser.add_argument("--keep-pairing", action="store_true", help="leave the evidence client paired")
    parser.add_argument("--report-dir", default=str(REPO / "build" / "evidence"))
    args = parser.parse_args()
    report = run(Device(args.serial), args)
    out_dir = pathlib.Path(args.report_dir)
    out_dir.mkdir(parents=True, exist_ok=True)
    path = out_dir / f"{datetime.datetime.now():%Y%m%d-%H%M%S}-{args.serial.replace(':', '_')}-consent-cooldown-{args.mode}.json"
    path.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps({k: report[k] for k in ("scenario", "device", "checks", "passed")}, indent=2, ensure_ascii=False))
    print(f"report: {path}", file=sys.stderr)
    return 0 if report["passed"] else 1


if __name__ == "__main__":
    sys.exit(main())
