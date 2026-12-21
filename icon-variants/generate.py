# Generates Christmas / New Year app icon variants for YANIME.
# Logo: app/src/main/res/drawable/ic_launcher_foreground.xml (1254 viewport, group scale 0.61 @627).
# Decor coordinate space: 220x220 (same as ic_launcher_*_decor.xml).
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
    return (
        '<g transform="scale(0.175438)">'
        '<g transform="translate(627 627) scale(0.61) translate(-627 -627)">'
        + "".join(parts)
        + "</g></g>"
    )


LOGO = load_logo()

# Santa / NY hat reused from ic_launcher_christmas_decor.xml (220-space, on fox head).
HAT = """
<g transform="translate(112.3 69.9) rotate(-12)">
<path d="M-9.6,1.9 A9.6,1.9 0 1,0 9.6,1.9 A9.6,1.9 0 1,0 -9.6,1.9" fill="#FFFFFF"/>
<path d="M-7.3,0.4 C-3.5,-1.6 3.5,-1.6 7.3,0.4 L3.3,-10.3 C1.3,-11.7 -1.3,-11.7 -3.3,-10.3 Z" fill="#D32F2F"/>
<path d="M-7.4,0.7 C-3.6,-1.2 3.6,-1.2 7.4,0.7 L7.1,2.7 C3.5,-0.7 -3.5,-0.7 -7.1,2.7 Z" fill="#FFFFFF"/>
<path d="M0,-10.9m-1.6,0a1.6,1.6 0 1,0 3.2,0a1.6,1.6 0 1,0 -3.2,0" fill="#FFFFFF"/>
<path d="M12.8,-0.5m-1.8,0a1.8,1.8 0 1,0 3.6,0a1.8,1.8 0 1,0 -3.6,0" fill="#FFFFFF"/>
</g>"""

NY_HAT = HAT  # same geometry, festive name


def flake(cx, cy, size, color="#FFFFFF", sw=2.0):
    """Six-arm snowflake centred at (cx,cy), bounding box ~size."""
    k = size / 20.0
    w = sw / k
    return (
        f'<g transform="translate({cx} {cy}) scale({k}) translate(-10 -10)" '
        f'fill="none" stroke="{color}" stroke-width="{w:.2f}" stroke-linecap="round">'
        '<path d="M10,0 L10,20 M0,10 L20,10 M3,3 L17,17 M17,3 L3,17"/></g>'
    )


def bauble(cx, cy, r, color):
    return (
        f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="{r}" fill="{color}"/>'
        f'<path d="M{cx - r * 0.5:.1f},{cy - r * 0.75:.1f} '
        f'a{r * 0.55:.1f},{r * 0.55:.1f} 0 0 1 {r:.1f},0 " fill="#FFFFFF" opacity="0.35"/>'
    )


def star(cx, cy, r, color="#FFD54F"):
    pts = []
    for i in range(10):
        ang = -math.pi / 2 + i * math.pi / 5
        rad = r if i % 2 == 0 else r * 0.45
        pts.append(f"{cx + rad * math.cos(ang):.1f},{cy + rad * math.sin(ang):.1f}")
    return f'<polygon points="{" ".join(pts)}" fill="{color}"/>'


def qpoint(p0, p1, p2, t):
    mt = 1 - t
    return (
        mt * mt * p0[0] + 2 * mt * t * p1[0] + t * t * p2[0],
        mt * mt * p0[1] + 2 * mt * t * p1[1] + t * t * p2[1],
    )


def garland_swags():
    """Two swag strings with baubles, like a Christmas garland."""
    out = []
    colors = ["#D62828", "#FFD66B", "#FFFFFF", "#E53935", "#FFD66B"]
    for p0, p1, p2 in [((14, 46), (110, 100), (206, 46)), ((14, 78), (110, 128), (206, 78))]:
        out.append(
            f'<path d="M{p0[0]},{p0[1]} Q{p1[0]},{p1[1]} {p2[0]},{p2[1]}" '
            f'stroke="#D8B45A" stroke-width="2.5" fill="none"/>'
        )
        for i, t in enumerate([0.14, 0.3, 0.46, 0.62, 0.78, 0.9]):
            x, y = qpoint(p0, p1, p2, t)
            out.append(bauble(x, y + 3.5, 4.2 - abs(t - 0.5) * 2.5, colors[i % len(colors)]))
    return "".join(out)


def lights_arc(y=196, sag=14):
    """String of warm bulbs along a shallow arc at the bottom."""
    pts = [(x, y + sag * math.sin(math.pi * (x - 15) / 190) * -1) for x in range(28, 193, 22)]
    d = "M" + " L".join(f"{x},{yy:.1f}" for x, yy in pts)
    bulbs = ["#FF4D4D", "#FFC83D", "#4DD66B", "#4DA6FF", "#FF8FD6"]
    out = [f'<path d="{d}" stroke="#3B3B3B" stroke-width="1.4" fill="none"/>']
    for i, (x, yy) in enumerate(pts):
        out.append(bauble(x, yy + 4, 3.2, bulbs[i % len(bulbs)]))
    return "".join(out)


def gift(cx, cy, w=52, h=40, wrap="#C62828", ribbon="#FFD54F"):
    x, y = cx - w / 2, cy - h / 2
    return (
        f'<rect x="{x:.1f}" y="{y - 6:.1f}" width="{w:.1f}" height="12" rx="3" fill="{wrap}"/>'
        f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" rx="3" fill="{wrap}"/>'
        f'<rect x="{cx - 5:.1f}" y="{y - 6:.1f}" width="10" height="{h + 6:.1f}" fill="{ribbon}"/>'
        f'<path d="M{cx - 5:.1f},{y - 6:.1f} C{cx - 22:.1f},{y - 26:.1f} {cx - 12:.1f},{y - 18:.1f} {cx - 5:.1f},{y - 10:.1f} " fill="none" stroke="{ribbon}" stroke-width="5" stroke-linecap="round"/>'
        f'<path d="M{cx + 5:.1f},{y - 6:.1f} C{cx + 22:.1f},{y - 26:.1f} {cx + 12:.1f},{y - 18:.1f} {cx + 5:.1f},{y - 10:.1f} " fill="none" stroke="{ribbon}" stroke-width="5" stroke-linecap="round"/>'
    )


def clock(cx, cy, r=19):
    ticks = []
    for i in range(12):
        a = i * math.pi / 6
        x1, y1 = cx + (r - 3.5) * math.sin(a), cy - (r - 3.5) * math.cos(a)
        x2, y2 = cx + (r - 1.5) * math.sin(a), cy - (r - 1.5) * math.cos(a)
        ticks.append(f"M{x1:.1f},{y1:.1f} L{x2:.1f},{y2:.1f}")
    # hands: ~11:58 — hour near 12, minute near 12
    hx, hy = cx + r * 0.45 * math.sin(math.radians(-5)), cy - r * 0.45 * math.cos(math.radians(-5))
    mx, my = cx + r * 0.75 * math.sin(math.radians(5)), cy - r * 0.75 * math.cos(math.radians(5))
    return (
        f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="#FFF8E7" fill-opacity="0.12" stroke="#FFD54F" stroke-width="2.5"/>'
        f'<path d="{" ".join(ticks)}" stroke="#FFD54F" stroke-width="1.4" stroke-linecap="round"/>'
        f'<path d="M{cx},{cy} L{hx:.1f},{hy:.1f}" stroke="#FFD54F" stroke-width="2.4" stroke-linecap="round"/>'
        f'<path d="M{cx},{cy} L{mx:.1f},{my:.1f}" stroke="#FFFFFF" stroke-width="1.6" stroke-linecap="round"/>'
        f'<circle cx="{cx}" cy="{cy}" r="1.8" fill="#FFD54F"/>'
    )


def firework(cx, cy, r, color, n=8):
    parts = []
    for i in range(n):
        a = i * 2 * math.pi / n + 0.3
        x1, y1 = cx + r * 0.25 * math.cos(a), cy + r * 0.25 * math.sin(a)
        x2, y2 = cx + r * math.cos(a), cy + r * math.sin(a)
        parts.append(
            f'<path d="M{x1:.1f},{y1:.1f} L{x2:.1f},{y2:.1f}" stroke="{color}" stroke-width="2.2" stroke-linecap="round"/>'
        )
        ex, ey = cx + r * 1.12 * math.cos(a), cy + r * 1.12 * math.sin(a)
        parts.append(f'<circle cx="{ex:.1f}" cy="{ey:.1f}" r="1.6" fill="{color}"/>')
    parts.append(f'<circle cx="{cx}" cy="{cy}" r="2.6" fill="#FFFFFF"/>')
    return "".join(parts)


def snow_dots(seed_pts, color="#FFFFFF", op=0.85):
    return "".join(
        f'<circle cx="{x}" cy="{y}" r="{r}" fill="{color}" opacity="{op}"/>'
        for x, y, r in seed_pts
    )


VARIANTS = [
    # ---------- CHRISTMAS ----------
    {
        "name": "christmas-garland",
        "bg": "#123B2A",
        "under": (
            '<path d="M14,50 C40,20 68,20 94,44 C68,38 46,50 30,68 Z" fill="#0E2E20"/>'
            '<path d="M206,50 C180,20 152,20 126,44 C152,38 174,50 190,68 Z" fill="#0E2E20"/>'
            + garland_swags()
            + star(110, 20, 9, "#FFD66B")
            + snow_dots([(40, 120, 1.6), (180, 118, 1.6), (60, 185, 1.8), (160, 186, 1.8), (110, 205, 1.4)])
        ),
        "over": "",
    },
    {
        "name": "christmas-night",
        "bg": "#10233F",
        "under": (
            # moon
            '<circle cx="182" cy="34" r="11" fill="#F4E9C8"/>'
            '<circle cx="178" cy="31" r="2" fill="#DCCB9E" opacity="0.7"/>'
            '<circle cx="185" cy="38" r="1.4" fill="#DCCB9E" opacity="0.7"/>'
            + flake(24, 26, 16, "#CFE4FF", 1.8)
            + flake(198, 60, 12, "#CFE4FF", 1.6)
            + flake(34, 150, 13, "#CFE4FF", 1.7)
            + flake(190, 160, 15, "#CFE4FF", 1.8)
            + lights_arc(200, 12)
        ),
        "over": HAT + star(110, 18, 7, "#FFD66B"),
    },
    {
        "name": "christmas-gifts",
        "bg": "#7A1F1F",
        "under": (
            '<path d="M14,52 C42,24 70,24 96,46 C70,40 48,52 32,68 Z" fill="#4E1414"/>'
            '<path d="M206,52 C178,24 150,24 124,46 C150,40 172,52 188,68 Z" fill="#4E1414"/>'
            + gift(70, 196, 44, 34, "#2E7D32", "#FFD54F")
            + gift(150, 200, 40, 30, "#1565C0", "#FFFFFF")
            + gift(110, 210, 46, 36, "#C62828", "#FFD54F")
            + snow_dots([(30, 110, 1.6), (192, 108, 1.6), (48, 60, 1.5), (176, 58, 1.5)])
        ),
        "over": star(110, 16, 8, "#FFD66B") + HAT,
    },
    # ---------- NEW YEAR ----------
    {
        "name": "newyear-countdown",
        "bg": "#8E1F2F",
        "under": (
            clock(110, 32, 17)
            + star(34, 60, 7, "#FFD54F")
            + star(190, 56, 6, "#FFD54F")
            + snow_dots([(26, 140, 1.6), (196, 138, 1.6), (52, 200, 1.7), (172, 202, 1.7)])
            + lights_arc(205, 10)
        ),
        "over": NY_HAT,
    },
    {
        "name": "newyear-fireworks",
        "bg": "#171233",
        "under": (
            firework(52, 44, 20, "#FFB347")
            + firework(168, 40, 24, "#FF6B6B")
            + firework(110, 18, 15, "#FFD54F")
            + firework(30, 140, 14, "#7EC8FF")
            + firework(196, 150, 17, "#C58BFF")
            + snow_dots([(80, 200, 1.6), (140, 196, 1.6), (110, 210, 1.8)], "#FFE9A8", 0.9)
        ),
        "over": NY_HAT,
    },
    {
        "name": "newyear-gala",
        "bg": "#3A2450",
        "under": (
            star(110, 22, 10, "#FFD54F")
            # confetti
            + snow_dots(
                [(34, 90, 2.2), (186, 96, 2.0), (60, 160, 2.4), (162, 168, 2.2),
                 (92, 190, 1.8), (132, 60, 1.8), (24, 170, 1.7), (200, 176, 1.7)],
                "#FFD54F", 0.95,
            )
            + snow_dots(
                [(48, 60, 1.9), (176, 64, 1.9), (76, 180, 1.9), (148, 120, 1.7)],
                "#FF8FD6", 0.9,
            )
            + snow_dots(
                [(120, 150, 1.8), (40, 130, 1.6), (182, 130, 1.6)],
                "#9FE8FF", 0.85,
            )
        ),
        "over": NY_HAT,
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
