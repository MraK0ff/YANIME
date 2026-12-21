# Generates modern Christmas / New Year app icon variants for YANIME.
# Design principles:
# - Logo centered, large enough to be primary (not lost in decoration)
# - Decor around the logo, not overlapping it
# - Clean, modern aesthetic with good contrast
# - Consistent style across variants
import math
import os
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.abspath(__file__))
RES = r"C:\Users\wajtb\YANIME\app\src\main\res"
OUT_SVG = os.path.join(ROOT, "svg")
OUT_PNG = os.path.join(ROOT, "png")
os.makedirs(OUT_SVG, exist_ok=True)
os.makedirs(OUT_PNG, exist_ok=True)

A = "{http://schemas.android.com/apk/res/android}"


def load_logo():
    tree = ET.parse(os.path.join(RES, "drawable", "ic_launcher_foreground.xml"))
    group = tree.getroot().find("group")
    parts = []
    for p in group.findall("path"):
        parts.append(
            f'<path fill="{p.get(A + "fillColor")}" d="{p.get(A + "pathData")}"/>'
        )
    # Original: viewport 1254, scale 0.61 @627 center -> logo occupies ~765×765
    # Target: viewport 220, logo should occupy ~180×200 centered (larger, primary)
    # Scale factor: 190/765 ≈ 0.248
    # Transform: center at 110,110, scale 0.248
    return (
        '<g transform="translate(110 110) scale(0.248) translate(-627 -627)">'
        + "".join(parts)
        + "</g>"
    )


LOGO = load_logo()


def star(cx, cy, r, color="#FFD54F"):
    pts = []
    for i in range(10):
        ang = -math.pi / 2 + i * math.pi / 5
        rad = r if i % 2 == 0 else r * 0.42
        pts.append(f"{cx + rad * math.cos(ang):.1f},{cy + rad * math.sin(ang):.1f}")
    return f'<polygon points="{" ".join(pts)}" fill="{color}"/>'


def snowflake(cx, cy, size, color="#FFFFFF", sw=1.8):
    """Six-arm snowflake."""
    k = size / 16.0
    w = sw / k
    return (
        f'<g transform="translate({cx} {cy}) scale({k}) translate(-8 -8)" '
        f'fill="none" stroke="{color}" stroke-width="{w:.2f}" stroke-linecap="round">'
        '<path d="M8,0 L8,16 M0,8 L16,8 M2.5,2.5 L13.5,13.5 M13.5,2.5 L2.5,13.5"/>'
        '</g>'
    )


def berry_branch(angle, dist, color="#2E7D32"):
    """Holly-like berry branch from center."""
    rad = math.radians(angle)
    bx, by = 110 + dist * math.cos(rad), 110 + dist * math.sin(rad)
    leaves = []
    for i in range(3):
        la = rad + (i - 1) * 0.35
        lx, ly = bx + 10 * math.cos(la), by + 10 * math.sin(la)
        leaves.append(
            f'<ellipse cx="{lx:.1f}" cy="{ly:.1f}" rx="6" ry="9" '
            f'fill="{color}" transform="rotate({math.degrees(la + math.pi/2):.0f} {lx:.1f} {ly:.1f})"/>'
        )
    return f'<circle cx="{bx:.1f}" cy="{by:.1f}" r="4.5" fill="#C62828"/>' + "".join(leaves)


def pine_corner(x, y, scale=1.0, color="#1B5E20"):
    """Pine bough silhouette in corner."""
    s = scale
    parts = []
    for i in range(3):
        ox, oy = x + i * 4 * s, y + i * 6 * s
        parts.append(
            f'<path d="M{ox},{oy} L{ox - 12*s},{oy + 18*s} L{ox + 12*s},{oy + 18*s} Z" fill="{color}"/>'
        )
    return "".join(parts)


def confetti_spots(seeds, colors):
    return "".join(
        f'<circle cx="{x}" cy="{y}" r="{r}" fill="{c}"/>'
        for (x, y, r), c in zip(seeds, colors * ((len(seeds) // len(colors)) + 1))
    )


VARIANTS = [
    # ---------- CHRISTMAS ----------
    {
        "name": "christmas-classic",
        "bg": "#1A3D28",
        "under": (
            # Pine boughs in corners only (not near center)
            pine_corner(6, 6, 1.3, "#2E7D32")
            + pine_corner(200, 6, 1.2, "#2E7D32")
            + pine_corner(6, 200, 1.4, "#2E7D32")
            + pine_corner(200, 200, 1.3, "#2E7D32")
            # Star at top center
            + star(110, 22, 12, "#FFD54F")
            # Berry branches further out
            + berry_branch(225, 105, "#2E7D32")
            + berry_branch(315, 105, "#2E7D32")
            + berry_branch(45, 105, "#2E7D32")
            + berry_branch(135, 105, "#2E7D32")
            # Single snowflake in each corner
            + snowflake(18, 185, 15, "#E8F5E9", 1.7)
            + snowflake(202, 187, 13, "#E8F5E9", 1.5)
        ),
        "over": "",
    },
    {
        "name": "christmas-warm",
        "bg": "#4A2323",
        "under": (
            # Star at top
            star(110, 18, 14, "#FFB347")
            # Pine in top corners
            + pine_corner(10, 4, 1.4, "#388E3C")
            + pine_corner(194, 4, 1.5, "#388E3C")
            # Berry branches at bottom corners
            + berry_branch(240, 95, "#388E3C")
            + berry_branch(300, 95, "#388E3C")
            + berry_branch(60, 95, "#388E3C")
            + berry_branch(120, 95, "#388E3C")
            # Minimal snow dots in corners
            + confetti_spots(
                [(24, 172, 2.0), (196, 170, 1.9)],
                ["#FFF3E0", "#FFF3E0"],
            )
        ),
        "over": "",
    },
    # ---------- NEW YEAR ----------
    {
        "name": "newyear-champagne",
        "bg": "#4A1942",
        "under": (
            # Star at top
            star(110, 16, 11, "#FFD54F")
            # Champagne bubbles scattered in corners only
            + confetti_spots(
                [(40, 95, 2.4), (180, 92, 2.2), (50, 172, 2.0), (170, 175, 2.1),
                 (30, 130, 1.7), (190, 128, 1.8)],
                ["#FFD54F", "#FFB347", "#FF8FD6", "#FFFFFF"],
            )
            # Small sparkles in top corners
            + confetti_spots(
                [(22, 30, 1.3), (198, 28, 1.2)],
                ["#FFD54F", "#FFD54F"],
            )
        ),
        "over": "",
    },
    {
        "name": "newyear-midnight",
        "bg": "#0D1929",
        "under": (
            # Star at top
            star(110, 20, 10, "#FFD54F")
            # Firework bursts in corners
            + confetti_spots(
                [(32, 40, 2.6), (188, 38, 2.5), (35, 176, 2.4), (185, 178, 2.7)],
                ["#FF6B6B", "#4DD66B", "#4DA6FF", "#FFD54F"],
            )
            + confetti_spots(
                [(24, 48, 1.5), (196, 44, 1.6), (30, 168, 1.7), (190, 166, 1.5)],
                ["#FF8FD6", "#FFFFFF", "#FFB347", "#7EC8FF"],
            )
            # Minimal snowflakes in corners
            + snowflake(18, 96, 13, "#E3F2FD", 1.5)
            + snowflake(202, 98, 12, "#E3F2FD", 1.4)
        ),
        "over": "",
    },
]


def svg_for(v):
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 220 220">'
        f'<rect width="220" height="220" fill="{v["bg"]}"/>'
        f"{v['under']}{LOGO}{v['over']}"
        "</svg>"
    )


for v in VARIANTS:
    svg = svg_for(v)
    svg_path = os.path.join(OUT_SVG, v["name"] + ".svg")
    with open(svg_path, "w", encoding="utf-8") as f:
        f.write(svg)
    print(svg_path)
