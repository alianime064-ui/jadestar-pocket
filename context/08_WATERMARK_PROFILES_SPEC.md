# 08. WATERMARK PROFILES SPECIFICATION

> **Contract**: The watermark `@jadestar_23` is always the **FINAL visual operation** on every video render. It must never be obscured, resized erratically, or drawn with high alpha.

---

## 🎨 Watermark Profiles

### Profile 1: Anastasia Default (`anastasia-default`) — PRIMARY DEFAULT
- **Usage Policy**: Use this profile on ALL standard edits unless the user explicitly requests Profile 2.
- **Text**: `@jadestar_23`
- **Font**: DejaVu Sans (or clean geometric sans-serif)
- **Position**: Centered bottom (`x = (w - text_w) / 2`, `y = h - 120` px relative to 2160p canvas, or scaled to 1080p `y = h - 60` px)
- **Font Size**: 56 pt (per 2160p) / 28 pt (per 1080p)
- **Fill Color / Opacity**: Crisp White `#FFFFFF` @ `34%` opacity (`rgba(255, 255, 255, 87)`)
- **Shadow**: Black `#000000` @ `50%` opacity (`rgba(0, 0, 0, 128)`), offset `4x4` px
- **Stroke / Box**: None (floating clean text)
- **Max Alpha Limit**: 128 (0.50 max cap)
- **Max Canvas Coverage**: `< 0.2%` of screen area

---

### Profile 2: Elevated Subtle (`elevated-subtle-v2`) — SPECIAL REQUEST ONLY
- **Usage Policy**: Use ONLY when the user explicitly requests "Profile 2" or "Elevated Watermark".
- **Text**: `@jadestar_23`
- **Font**: Barlow Condensed Black / Impact Condensed
- **Position**: Bottom-center elevated (12% up from bottom margin, `bottom_margin_per_2160 = 259` px)
- **Font Size**: 115 pt (per 2160p) / 58 pt (per 1080p)
- **Fill Color / Opacity**: Subtle Silver `#EEEEEE` @ `25%` opacity (`rgba(238, 238, 238, 64)`)
- **Stroke**: Black `#000000` @ `16%` opacity (`rgba(0, 0, 0, 42)`), width `2` px
- **Shadow**: Black `#000000` @ `13%` opacity, offset `3x3` px
- **Box**: None
