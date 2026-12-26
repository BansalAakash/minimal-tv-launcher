#!/usr/bin/env bash
# Removes Room Home and restores the HDMI-CEC defaults. Usage: scripts/uninstall.sh [tv-ip]
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
TV="${1:-$("$HERE/find-tv.sh" | head -n1)}"
PKG=com.roomremote.launcher
A() { adb -s "$TV:5555" "$@"; }

# Every accessibility service that is on, except ours (which may be listed in its long or short form).
other_services() {
  local cur s out=""
  cur="$(A shell settings get secure enabled_accessibility_services | tr -d '\r\n')" || return 1   # never overwrite a list we could not read
  [ "$cur" != null ] || cur=""
  local IFS=:
  for s in $cur; do
    case "$s" in ""|"$PKG"/*) ;; *) out="${out:+$out:}$s" ;; esac
  done
  printf '%s' "$out"
}

adb connect "$TV:5555" >/dev/null
OTHERS="$(other_services)"   # leave any other services on
if [ -n "$OTHERS" ]; then
  A shell settings put secure enabled_accessibility_services "'$OTHERS'"
else
  A shell settings delete secure enabled_accessibility_services
fi
A shell cmd hdmi_control cec_setting set tv_wake_on_one_touch_play 0 || true
A shell cmd hdmi_control cec_setting set routing_control 0 || true
A shell cmd hdmi_control cec_setting set power_state_change_on_active_source_lost standby_now || true
A uninstall "$PKG"
echo "Removed. The stock home screen is back."
