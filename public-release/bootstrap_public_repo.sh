#!/usr/bin/env bash
# Assemble a clean, standalone public EffectCraft-for-Android git repository
# from upstream storytold/effectcraft + public-release/overlay/.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OVERLAY_DIR="$SCRIPT_DIR/overlay"
UPSTREAM_URL="${UPSTREAM_URL:-https://github.com/storytold/effectcraft.git}"
UPSTREAM_REF="${UPSTREAM_REF:-cda0d04}"

OUT_DIR="${1:-}"
if [ -z "$OUT_DIR" ]; then
  echo "usage: $0 <output-directory>" >&2
  echo "env overrides: UPSTREAM_URL (default: $UPSTREAM_URL), UPSTREAM_REF (default: $UPSTREAM_REF)" >&2
  exit 1
fi

if [ -e "$OUT_DIR" ]; then
  echo "error: output directory '$OUT_DIR' already exists; pass a new path" >&2
  exit 1
fi

echo "==> Cloning upstream $UPSTREAM_URL ($UPSTREAM_REF)..."
mkdir -p "$(dirname "$OUT_DIR")"
git clone --filter=blob:none "$UPSTREAM_URL" "$OUT_DIR"
git -C "$OUT_DIR" checkout --detach "$UPSTREAM_REF"
git -C "$OUT_DIR" submodule update --init --recursive

# Strip upstream .git history so the public repo starts as a clean 1-commit tree,
# and remove docs/brand/ per upstream docs/brand/LICENSE-brand.txt rules for forks.
rm -rf "$OUT_DIR/.git"
rm -rf "$OUT_DIR/docs/brand"

# Point header.rs at the open-licensed EffectCraft app icon (MIT OR Apache-2.0) instead of
# the removed trademarked docs/brand/artcraft-mark.png.
python3 - "$OUT_DIR/crates/ui-egui/src/header.rs" <<'PY'
import pathlib, sys
p = pathlib.Path(sys.argv[1])
src = p.read_text()
old = '../../../docs/brand/artcraft-mark.png'
new = '../../../assets/app-icon/hicolor/128x128/apps/ai.storyteller.effectcraft.png'
assert old in src, f"expected {old} in {p}"
p.write_text(src.replace(old, new, 1))
PY

# Replace upstream ArtCraft-internal CI workflows with the standalone Android CI/Release workflow.
rm -rf "$OUT_DIR/.github/workflows"
mkdir -p "$OUT_DIR/.github/workflows"

echo "==> Applying EffectCraft for Android overlay..."
cp -a "$OVERLAY_DIR/." "$OUT_DIR/"
chmod +x "$OUT_DIR/scripts/android/ndk-env.sh" "$OUT_DIR/scripts/android/ndk-link.sh"

# Ensure target/ndk-bin is ignored cleanly
if ! grep -q "target/" "$OUT_DIR/.gitignore" 2>/dev/null; then
  printf "\n/target/\n" >> "$OUT_DIR/.gitignore"
fi

echo "==> Initializing clean main branch..."
git -C "$OUT_DIR" init -b main >/dev/null
git -C "$OUT_DIR" config user.name "${GIT_AUTHOR_NAME:-EffectCraft Android Maintainers}"
git -C "$OUT_DIR" config user.email "${GIT_AUTHOR_EMAIL:-maintainers@users.noreply.github.com}"
git -C "$OUT_DIR" add -A
git -C "$OUT_DIR" commit -q -m "Initial public release of EffectCraft for Android (based on storytold/effectcraft @ $UPSTREAM_REF)"

"$SCRIPT_DIR/verify_clean_slate.sh" "$OUT_DIR"
echo "==> Ready at: $OUT_DIR"
