#!/usr/bin/env python3
"""Turns the launcher icons of the games (Android vector drawables) into SVG files for the web page in docs/.

    python3 tools/site_icons.py

Each icon is the background and the foreground of the adaptive icon, cut to the 72 units in the middle that a
launcher shows. Handles what these icons use: paths, groups with transforms, and linear and radial gradients.
"""
import pathlib
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
A = "{http://schemas.android.com/apk/res/android}"
AAPT = "{http://schemas.android.com/aapt}"
GAMES = ["mrwhite", "mimica", "trauteia", "quizada", "aponta", "peta", "testa", "sussurra", "between", "mutiny", "mafia", "kraken"]


def colour(value):
    """#AARRGGBB, #RRGGBB or #RGB to (css colour, opacity)."""
    v = value.lstrip("#")
    if len(v) == 8:
        return "#" + v[2:], int(v[:2], 16) / 255
    if len(v) == 4:
        return "#" + "".join(c * 2 for c in v[1:]), int(v[0] * 2, 16) / 255
    return "#" + v, 1.0


class Icon:
    def __init__(self, prefix):
        self.prefix, self.defs, self.count = prefix, [], 0

    def gradient(self, node):
        self.count += 1
        gid = f"{self.prefix}{self.count}"
        g = lambda name, default="0": node.get(A + name, default)
        stops = [(i.get(A + "offset"), i.get(A + "color")) for i in node.findall("item")]
        if not stops:
            stops = [("0", g("startColor"))]
            if node.get(A + "centerColor"):
                stops.append(("0.5", g("centerColor")))
            stops.append(("1", g("endColor")))
        body = ""
        for offset, value in stops:
            c, o = colour(value)
            body += f'<stop offset="{offset}" stop-color="{c}"' + (f' stop-opacity="{o:.3f}"' if o < 1 else "") + "/>"
        if g("type", "linear") == "radial":
            head = f'<radialGradient id="{gid}" gradientUnits="userSpaceOnUse" cx="{g("centerX")}" cy="{g("centerY")}" r="{g("gradientRadius")}">'
            self.defs.append(head + body + "</radialGradient>")
        else:
            head = f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" x1="{g("startX")}" y1="{g("startY")}" x2="{g("endX")}" y2="{g("endY")}">'
            self.defs.append(head + body + "</linearGradient>")
        return f"url(#{gid})"

    def paint(self, node, name, out, attr):
        value = node.get(A + name)
        alpha = float(node.get(A + ("fillAlpha" if attr == "fill" else "strokeAlpha"), "1"))
        if value is None:
            for extra in node.findall(AAPT + "attr"):
                if extra.get("name") == "android:" + name:
                    out.append(f'{attr}="{self.gradient(extra.find("gradient"))}"')
                    if alpha < 1:
                        out.append(f'{attr}-opacity="{alpha:.3f}"')
                    return True
            return False
        c, o = colour(value)
        out.append(f'{attr}="{c}"')
        if o * alpha < 1:
            out.append(f'{attr}-opacity="{o * alpha:.3f}"')
        return True

    def walk(self, node):
        text = ""
        for child in node:
            if child.tag == "path":
                at = [f'd="{child.get(A + "pathData")}"']
                if not self.paint(child, "fillColor", at, "fill"):
                    at.append('fill="none"')
                if self.paint(child, "strokeColor", at, "stroke"):
                    at.append(f'stroke-width="{child.get(A + "strokeWidth", "1")}"')
                    for android, svg in (("strokeLineCap", "stroke-linecap"), ("strokeLineJoin", "stroke-linejoin")):
                        if child.get(A + android):
                            at.append(f'{svg}="{child.get(A + android)}"')
                if child.get(A + "fillType", "").lower() == "evenodd":
                    at.append('fill-rule="evenodd"')
                text += "<path " + " ".join(at) + "/>"
            elif child.tag == "group":
                g = lambda name, default: float(child.get(A + name, default))
                px, py = g("pivotX", 0), g("pivotY", 0)
                t = f'translate({g("translateX", 0) + px} {g("translateY", 0) + py}) rotate({g("rotation", 0)}) scale({g("scaleX", 1)} {g("scaleY", 1)}) translate({-px} {-py})'
                text += f'<g transform="{t}">' + self.walk(child) + "</g>"
        return text


def convert(folder, name):
    icon = Icon(name)
    layers = "".join(icon.walk(ET.parse(folder / f"ic_launcher_{layer}.xml").getroot()) for layer in ("background", "foreground"))
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="18 18 72 72"><defs>{"".join(icon.defs)}'
        f'<clipPath id="{name}c"><rect x="18" y="18" width="72" height="72" rx="17"/></clipPath></defs>'
        f'<g clip-path="url(#{name}c)">{layers}</g></svg>\n'
    )


def main():
    out = ROOT / "docs" / "icons"
    out.mkdir(parents=True, exist_ok=True)
    for key in GAMES:
        (out / f"{key}.svg").write_text(convert(ROOT / "repos" / key / "app/src/main/res/drawable", key))
    (out / "passthephone.svg").write_text(convert(ROOT / "app/src/main/res/drawable", "hub"))
    print(f"wrote {len(GAMES) + 1} icons to {out}")


if __name__ == "__main__":
    main()
