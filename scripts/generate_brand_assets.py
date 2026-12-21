#!/usr/bin/env python3
"""
Generates GanitDost brand assets:
  - Master SVGs (symbol, full logo, horizontal logo) in docs/branding/
  - 1024x1024 Play Store master icon PNG in docs/branding/ic_launcher_1024.png
  - Density-specific mipmap-mdpi..xxxhdpi ic_launcher.png & ic_launcher_round.png
"""

import math
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BRAND_DIR = os.path.join(ROOT, "docs", "branding")
RES_DIR = os.path.join(ROOT, "app", "src", "main", "res")

NAVY = "#071B3A"
ROYAL = "#1769D2"
ORANGE = "#FF922B"
WHITE = "#FFFFFF"
SKY_TINT = "#E6F0FA"


def write_svgs():
    os.makedirs(BRAND_DIR, exist_ok=True)

    symbol_svg = f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 200" width="200" height="200">
  <!-- Creative G Ring -->
  <path d="M 152 68 A 62 62 0 1 0 158 118 L 122 118" fill="none" stroke="{ROYAL}" stroke-width="18" stroke-linecap="round" stroke-linejoin="round"/>
  <path d="M 152 68 A 62 62 0 0 0 42 82" fill="none" stroke="{NAVY}" stroke-width="18" stroke-linecap="round"/>

  <!-- Graduation Cap at Top -->
  <polygon points="100,18 142,34 100,50 58,34" fill="{NAVY}"/>
  <rect x="80" y="42" width="40" height="10" rx="4" fill="{ROYAL}"/>
  <line x1="138" y1="36" x2="138" y2="56" stroke="{ORANGE}" stroke-width="4" stroke-linecap="round"/>
  <circle cx="138" cy="58" r="4" fill="{ORANGE}"/>

  <!-- Boy & Girl Students Studying Together -->
  <circle cx="80" cy="84" r="13" fill="{ORANGE}"/>
  <path d="M 60 116 C 60 101, 100 101, 100 116 Z" fill="{ROYAL}"/>

  <circle cx="120" cy="84" r="13" fill="{NAVY}"/>
  <path d="M 100 116 C 100 101, 140 101, 140 116 Z" fill="{ORANGE}"/>

  <!-- Open Book -->
  <path d="M 54 114 Q 77 106 100 118 Q 123 106 146 114 L 146 146 Q 123 138 100 150 Q 77 138 54 146 Z" fill="{WHITE}" stroke="{NAVY}" stroke-width="5" stroke-linejoin="round"/>
  <line x1="100" y1="118" x2="100" y2="150" stroke="{ROYAL}" stroke-width="4"/>

  <!-- Subtle Math Symbols -->
  <path d="M 38 46 H 50 M 44 40 V 52" stroke="{ORANGE}" stroke-width="4" stroke-linecap="round"/>
  <text x="150" y="54" font-family="sans-serif" font-size="18" font-weight="bold" fill="{ROYAL}">π</text>
</svg>
"""

    full_svg = f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 360 280" width="360" height="280">
  <g transform="translate(80, 12)">
    <path d="M 152 68 A 62 62 0 1 0 158 118 L 122 118" fill="none" stroke="{ROYAL}" stroke-width="18" stroke-linecap="round" stroke-linejoin="round"/>
    <path d="M 152 68 A 62 62 0 0 0 42 82" fill="none" stroke="{NAVY}" stroke-width="18" stroke-linecap="round"/>
    <polygon points="100,18 142,34 100,50 58,34" fill="{NAVY}"/>
    <rect x="80" y="42" width="40" height="10" rx="4" fill="{ROYAL}"/>
    <line x1="138" y1="36" x2="138" y2="56" stroke="{ORANGE}" stroke-width="4" stroke-linecap="round"/>
    <circle cx="138" cy="58" r="4" fill="{ORANGE}"/>
    <circle cx="80" cy="84" r="13" fill="{ORANGE}"/>
    <path d="M 60 116 C 60 101, 100 101, 100 116 Z" fill="{ROYAL}"/>
    <circle cx="120" cy="84" r="13" fill="{NAVY}"/>
    <path d="M 100 116 C 100 101, 140 101, 140 116 Z" fill="{ORANGE}"/>
    <path d="M 54 114 Q 77 106 100 118 Q 123 106 146 114 L 146 146 Q 123 138 100 150 Q 77 138 54 146 Z" fill="{WHITE}" stroke="{NAVY}" stroke-width="5" stroke-linejoin="round"/>
    <line x1="100" y1="118" x2="100" y2="150" stroke="{ROYAL}" stroke-width="4"/>
  </g>
  <text x="180" y="246" text-anchor="middle" font-family="sans-serif" font-size="44" font-weight="800">
    <tspan fill="{NAVY}">Ganit</tspan><tspan fill="{ORANGE}">Dost</tspan>
  </text>
</svg>
"""

    horizontal_svg = f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 460 140" width="460" height="140">
  <g transform="translate(10, 10) scale(0.6)">
    <path d="M 152 68 A 62 62 0 1 0 158 118 L 122 118" fill="none" stroke="{ROYAL}" stroke-width="18" stroke-linecap="round" stroke-linejoin="round"/>
    <path d="M 152 68 A 62 62 0 0 0 42 82" fill="none" stroke="{NAVY}" stroke-width="18" stroke-linecap="round"/>
    <polygon points="100,18 142,34 100,50 58,34" fill="{NAVY}"/>
    <rect x="80" y="42" width="40" height="10" rx="4" fill="{ROYAL}"/>
    <line x1="138" y1="36" x2="138" y2="56" stroke="{ORANGE}" stroke-width="4" stroke-linecap="round"/>
    <circle cx="138" cy="58" r="4" fill="{ORANGE}"/>
    <circle cx="80" cy="84" r="13" fill="{ORANGE}"/>
    <path d="M 60 116 C 60 101, 100 101, 100 116 Z" fill="{ROYAL}"/>
    <circle cx="120" cy="84" r="13" fill="{NAVY}"/>
    <path d="M 100 116 C 100 101, 140 101, 140 116 Z" fill="{ORANGE}"/>
    <path d="M 54 114 Q 77 106 100 118 Q 123 106 146 114 L 146 146 Q 123 138 100 150 Q 77 138 54 146 Z" fill="{WHITE}" stroke="{NAVY}" stroke-width="5" stroke-linejoin="round"/>
    <line x1="100" y1="118" x2="100" y2="150" stroke="{ROYAL}" stroke-width="4"/>
  </g>
  <text x="150" y="86" font-family="sans-serif" font-size="48" font-weight="800">
    <tspan fill="{NAVY}">Ganit</tspan><tspan fill="{ORANGE}">Dost</tspan>
  </text>
</svg>
"""

    for name, content in [
        ("ganitdost_symbol.svg", symbol_svg),
        ("ganitdost_full_logo.svg", full_svg),
        ("ganitdost_horizontal_logo.svg", horizontal_svg),
    ]:
        with open(os.path.join(BRAND_DIR, name), "w", encoding="utf-8") as f:
            f.write(content)


def draw_master_icon(size: int = 1024, round_mask: bool = False) -> Image.Image:
    # Render at 2x for crisp anti-aliasing, then downsample
    s = size * 2
    img = Image.new("RGBA", (s, s), (7, 27, 58, 255))
    draw = ImageDraw.Draw(img)

    cx, cy = s // 2, s // 2
    # Subtle royal-blue radial glow in center
    for step in range(40, 0, -1):
        r = int(s * 0.45 * (step / 40))
        alpha = int(125 * (1 - step / 40))
        draw.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(23, 105, 210, alpha))

    # Bold White G-Crest Ring (inside safe zone)
    ring_r = int(s * 0.25)
    ring_w = int(s * 0.068)
    bbox = (cx - ring_r, cy - ring_r, cx + ring_r, cy + ring_r)
    draw.arc(bbox, start=18, end=325, fill=(255, 255, 255, 255), width=ring_w)

    # Saffron Orange G-Crossbar Accent
    bar_y = cy + int(s * 0.055)
    draw.rounded_rectangle(
        (cx + int(s * 0.05), bar_y - ring_w // 2, cx + ring_r + ring_w // 3, bar_y + ring_w // 2),
        radius=ring_w // 3,
        fill=(255, 146, 43, 255),
    )

    # Bold Pi / Logic Pillar Centerpiece
    pi_w = int(s * 0.05)
    top_y = cy - int(s * 0.09)
    bot_y = cy + int(s * 0.10)
    draw.line([(cx - int(s * 0.12), top_y), (cx + int(s * 0.10), top_y)], fill=(255, 255, 255, 255), width=pi_w)
    draw.line([(cx - int(s * 0.06), top_y), (cx - int(s * 0.09), bot_y)], fill=(52, 211, 153, 255), width=pi_w)
    draw.line([(cx + int(s * 0.04), top_y), (cx + int(s * 0.04), bot_y)], fill=(255, 146, 43, 255), width=pi_w)

    # Top-Right Reasoning Sparkle
    sx, sy = cx + int(s * 0.20), cy - int(s * 0.22)
    sr = int(s * 0.065)
    si = int(s * 0.018)
    draw.polygon(
        [(sx, sy - sr), (sx + si, sy - si), (sx + sr, sy), (sx + si, sy + si),
         (sx, sy + sr), (sx - si, sy + si), (sx - sr, sy), (sx - si, sy - si)],
        fill=(251, 191, 36, 255),
    )

    out = img.resize((size, size), Image.Resampling.LANCZOS)
    if round_mask:
        mask = Image.new("L", (size, size), 0)
        ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
        rounded = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        rounded.paste(out, (0, 0), mask)
        return rounded
    return out


def draw_feature_graphic() -> Image.Image:
    w, h = 1024, 500
    img = Image.new("RGBA", (w, h), (7, 27, 58, 255))
    draw = ImageDraw.Draw(img)

    # Subtle gradient glow on right
    for step in range(40, 0, -1):
        r = int(420 * (step / 40))
        alpha = int(100 * (1 - step / 40))
        draw.ellipse((780 - r, 250 - r, 780 + r, 250 + r), fill=(23, 105, 210, alpha))

    # Paste rounded icon badge on the left
    badge = draw_master_icon(240, round_mask=True)
    img.paste(badge, (72, 130), badge)

    try:
        title_font = ImageFont.truetype("arialbd.ttf", 68)
        sub_font = ImageFont.truetype("arial.ttf", 30)
        pill_font = ImageFont.truetype("arialbd.ttf", 22)
    except Exception:
        title_font = ImageFont.load_default()
        sub_font = ImageFont.load_default()
        pill_font = ImageFont.load_default()

    draw.text((352, 135), "Ganit", font=title_font, fill=(255, 255, 255, 255))
    draw.text((532, 135), "Dost", font=title_font, fill=(255, 146, 43, 255))
    draw.text((352, 222), "Offline Math & Reasoning MCQ", font=sub_font, fill=(226, 232, 240, 255))
    draw.text((352, 264), "34,000+ Questions  •  32+ Competitive Exams", font=sub_font, fill=(147, 197, 253, 255))

    pills = ["SSC & Railway", "Banking & UPSC", "100% Offline"]
    px = 352
    for text in pills:
        tw = len(text) * 12 + 34
        draw.rounded_rectangle((px, 326, px + tw, 370), radius=22, fill=(23, 105, 210, 220))
        draw.text((px + 18, 336), text, font=pill_font, fill=(255, 255, 255, 255))
        px += tw + 14

    return img


def main():
    write_svgs()
    master = draw_master_icon(1024, round_mask=False)
    master.save(os.path.join(BRAND_DIR, "ic_launcher_1024.png"), "PNG", optimize=True)

    icon_512 = draw_master_icon(512, round_mask=False)
    icon_512.save(os.path.join(BRAND_DIR, "play_store_icon_512.png"), "PNG", optimize=True)

    feature = draw_feature_graphic()
    feature.save(os.path.join(BRAND_DIR, "feature_graphic_1024x500.png"), "PNG", optimize=True)

    densities = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    for folder, px in densities.items():
        dpath = os.path.join(RES_DIR, folder)
        os.makedirs(dpath, exist_ok=True)
        sq = draw_master_icon(px, round_mask=False)
        rd = draw_master_icon(px, round_mask=True)
        sq.save(os.path.join(dpath, "ic_launcher.png"), "PNG", optimize=True)
        rd.save(os.path.join(dpath, "ic_launcher_round.png"), "PNG", optimize=True)

    print("Generated 512x512 icon, 1024x500 feature graphic, and all mipmap PNGs.")


if __name__ == "__main__":
    main()
