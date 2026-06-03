#!/usr/bin/env bash
set -euo pipefail
 
XVFB_WHD="${XVFB_WHD:-1280x720x24}"
XVFB_BIN="${XVFB_BIN:-Xvfb}"
XVFB_WAIT_SEC="${XVFB_WAIT_SEC:-10}"
 
OLD_DISPLAY="${DISPLAY-}"
XVFB_PID=""
XVFB_DISPLAY=""
 
find_free_display() {
  local n
  for n in $(seq 99 199); do
    if [[ ! -e "/tmp/.X${n}-lock" ]] && [[ ! -S "/tmp/.X11-unix/X${n}" ]]; then
      echo ":${n}"
      return 0
    fi
  done
  return 1
}
 
wait_for_x() {
  local display="$1"
  local i
  for i in $(seq 1 "$XVFB_WAIT_SEC"); do
    if xdpyinfo -display "$display" >/dev/null 2>&1; then
      if xset -display "$display" q >/dev/null 2>&1; then
        return 0
      fi
    fi
    sleep 1
  done
  return 1
}
 
start_xvfb() {
  XVFB_DISPLAY="$(find_free_display)" || {
    echo "Не удалось найти свободный DISPLAY" >&2
    return 1
  }
 
  "$XVFB_BIN" "$XVFB_DISPLAY" -screen 0 "$XVFB_WHD" -nolisten tcp >/tmp/xvfb-${XVFB_DISPLAY#:}.log 2>&1 &
  XVFB_PID=$!
 
  if ! wait_for_x "$XVFB_DISPLAY"; then
    echo "Xvfb не поднялся на $XVFB_DISPLAY" >&2
    echo "PID: $XVFB_PID" >&2
    echo "Лог:" >&2
    tail -n 50 "/tmp/xvfb-${XVFB_DISPLAY#:}.log" >&2 || true
    return 1
  fi
 
  export DISPLAY="$XVFB_DISPLAY"
  echo "Xvfb запущен: PID=$XVFB_PID DISPLAY=$DISPLAY"
}
 
stop_xvfb() {
  if [[ -n "${XVFB_PID:-}" ]] && kill -0 "$XVFB_PID" >/dev/null 2>&1; then
    kill "$XVFB_PID"
    wait "$XVFB_PID" 2>/dev/null || true
    echo "Xvfb остановлен: PID=$XVFB_PID"
  fi
 
  if [[ -n "${OLD_DISPLAY:-}" ]]; then
    export DISPLAY="$OLD_DISPLAY"
    echo "DISPLAY восстановлен: $DISPLAY"
  else
    unset DISPLAY
    echo "DISPLAY очищен"
  fi
}
 
trap 'stop_xvfb' EXIT
 
start_xvfb
 
echo "Проверка DISPLAY=$DISPLAY"
xdpyinfo -display "$DISPLAY" | head
xset -display "$DISPLAY" q | head