#!/usr/bin/env bash
# Audit a generated public EffectCraft Android repository tree before pushing.
set -euo pipefail

TARGET_DIR="${1:-}"
if [ -z "$TARGET_DIR" ] || [ ! -d "$TARGET_DIR" ]; then
  echo "usage: $0 <generated-public-repo-dir>" >&2
  exit 1
fi

echo "==> Auditing public repository tree at: $TARGET_DIR"

# 1. Required open-source licence & attribution files
for req in LICENSE-MIT LICENSE-APACHE NOTICE ATTRIBUTION.md README.md docs/android.md CONTRIBUTING.md SECURITY.md apps/effectcraft-android/Cargo.toml; do
  if [ ! -f "$TARGET_DIR/$req" ]; then
    echo "FAIL: missing required file: $req" >&2
    exit 1
  fi
done

# 2. Upstream trademark directory (docs/brand/) must be removed on modified distributions
if [ -e "$TARGET_DIR/docs/brand" ]; then
  echo "FAIL: docs/brand/ still exists; modified versions must remove ArtCraft trademark files per LICENSE-brand.txt" >&2
  exit 1
fi

# 3. Private relay / network / personal markers must never appear anywhere in the tree
if [ -e "$TARGET_DIR/apps/effectcraft-android/src/relay.rs" ] || [ -e "$TARGET_DIR/apps/effectcraft-android/build.rs" ]; then
  echo "FAIL: private relay.rs or build.rs found in apps/effectcraft-android" >&2
  exit 1
fi

if grep -v '^[[:space:]]*#' "$TARGET_DIR/apps/effectcraft-android/Cargo.toml" | grep -q "android.permission.INTERNET"; then
  echo "FAIL: apps/effectcraft-android/Cargo.toml requests INTERNET permission" >&2
  exit 1
fi

if grep -v '^[[:space:]]*#' "$TARGET_DIR/apps/effectcraft-android/Cargo.toml" | grep -q "ureq"; then
  echo "FAIL: apps/effectcraft-android/Cargo.toml depends on ureq" >&2
  exit 1
fi

FORBIDDEN_REGEX='(EC_RELAY_TOKEN|jadecraft-relay|jadestar-pocket|LOTM_PROJECT|ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AGENT_SYNC)'
if grep -RInE --exclude-dir=.git --exclude-dir=target "$FORBIDDEN_REGEX" "$TARGET_DIR"; then
  echo "FAIL: forbidden private/secret marker found in generated public tree" >&2
  exit 1
fi

# 4. Verify fresh git history (at most 1 initial commit, zero private history)
if [ -d "$TARGET_DIR/.git" ]; then
  COMMIT_COUNT="$(git -C "$TARGET_DIR" rev-list --count HEAD 2>/dev/null || echo 0)"
  if [ "$COMMIT_COUNT" -gt 1 ]; then
    echo "FAIL: expected fresh orphan repo (<= 1 commit), found $COMMIT_COUNT commits" >&2
    exit 1
  fi
fi

echo "==> PASS: public tree is clean, licence/trademark compliant, and free of private markers."
