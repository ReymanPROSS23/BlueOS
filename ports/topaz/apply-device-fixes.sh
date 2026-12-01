#!/bin/bash
# Воспроизводимый набор правок для topaz (LineageOS 24.0 + BlueOS 1.0).
# Запускать ПОСЛЕ `repo sync` + `scripts/apply-all-fixes.sh` (правки сборки 23.2 -> 24.0).
# Идемпотентен: повторный запуск ничего не ломает.
set -uo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
S=/mnt/d/BlueOS_Lineage/scripts
cd "$HOME/android" || exit 1

step() { echo; echo "===== $* ====="; }

# --- display / gralloc (ядро без ION) ---
step "display: sm6225 + dma-buf heaps"
bash "$S/switch-display-sm6225.sh"
bash "$S/fix-sm6225-namespace.sh"
bash "$S/fix-gralloc-qti-both.sh"
python3 "$S/force-gralloc-handle-bengal.py"
python3 "$S/dedup-display-modules.py"

# --- power HAL ---
step "power HAL: SELinux label"
bash "$S/fix-power-sepolicy-label.sh"

# --- audio: HAL из sm6225 поверх PAL/AGM ---
step "audio: PAL HAL + полный стек из исходников"
bash "$S/enable-pal-audio.sh"
bash "$S/fix-audio-no-hidl.sh"
bash "$S/enable-agm-service.sh"
python3 "$S/rename-blob-audio-modules.py"
bash "$S/add-agm-plugins-to-product.sh"
bash "$S/fix-usecase-kv.sh"
bash "$S/fix-usecase-id-lut.sh"
bash "$S/enable-ec-ref-capture.sh"
bash "$S/fix-soundtrigger-manifest.sh"

# --- audio: конфиги из crDroid 11.2 + ACF усилителя ---
step "audio: конфиги crDroid (микшер, resourcemanager, acf)"
cp -f "$HERE/audio/mixer_paths_bengal_idp.xml"        device/xiaomi/topaz/configs/audio/mixer_paths_bengal_idp.xml
cp -f "$HERE/audio/resourcemanager_bengal_idp.xml"    device/xiaomi/topaz/configs/audio/resourcemanager_bengal_idp.xml
mkdir -p device/xiaomi/topaz/configs/firmware
if [ -f device/xiaomi/topaz/configs/firmware/aw87xxx_acf.bin ]; then
  echo "aw87xxx_acf.bin present"
elif [ -f "$HERE/audio/aw87xxx_acf.bin" ]; then
  cp -f "$HERE/audio/aw87xxx_acf.bin" device/xiaomi/topaz/configs/firmware/aw87xxx_acf.bin
else
  echo "WARNING: положи aw87xxx_acf.bin из стокового ROM в device/xiaomi/topaz/configs/firmware/"
fi
python3 - <<'PY'
p = "device/xiaomi/topaz/device.mk"
s = open(p).read()
if "aw87xxx_acf.bin" not in s:
    anchor = "PRODUCT_COPY_FILES += \\\n"
    add = ("PRODUCT_COPY_FILES += \\\n"
           "    $(LOCAL_PATH)/configs/firmware/aw87xxx_acf.bin:"
           "$(TARGET_COPY_OUT_VENDOR)/firmware/aw87xxx_acf.bin\n\n")
    s = s.replace(anchor, add + anchor, 1)
    open(p, "w").write(s)
    print("device.mk: added aw87xxx_acf.bin")
else:
    print("device.mk: acf already present")
PY

# --- минорные фиксы ---
step "fingerprint: uinput-goodix keylayout"
bash "$S/fix-fingerprint-nav-keys.sh"

# --- BlueOS (только если vendor/blueos присутствует) ---
if [ -d vendor/blueos ]; then
  step "BlueOS: privapp allowlist + громкость персонажей"
  bash "$S/fix-blueos-privapp-perms.sh"
  bash "$S/fix-character-volume-stream.sh"
fi

echo
echo "ГОТОВО. Дальше: breakfast topaz && m bacon"
