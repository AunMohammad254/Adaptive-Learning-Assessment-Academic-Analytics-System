#!/usr/bin/env bash
set -euo pipefail

echo "============================================================"
echo "  Starting AdaptiveLearn (Real Java 21 + JavaFX 21 App)"
echo "  Open the forwarded port 6080 (noVNC) tab to interact!"
echo "============================================================"

# Wait briefly for the Xvfb / Fluxbox desktop (:1) to be ready
for _ in $(seq 1 15); do
  if [ -S /tmp/.X11-unix/X1 ]; then
    break
  fi
  sleep 1
done

export DISPLAY=:1
# Use software Prism pipeline inside headless container for reliable JavaFX rendering
nohup mvn -q javafx:run -Djavafx.args="" -Dprism.order=sw >/tmp/adaptivelearn-javafx.log 2>&1 &
echo "AdaptiveLearn launched on DISPLAY=:1 (logs: /tmp/adaptivelearn-javafx.log)"
