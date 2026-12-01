"""Rebuild launcher artwork: Python 3, Pillow and CairoSVG."""
from io import BytesIO
from pathlib import Path

import cairosvg
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
ART = ROOT / "artwork"
RES = ROOT / "app/res/drawable-nodpi"
RES.mkdir(parents=True, exist_ok=True)
rendered = cairosvg.svg2png(url=str(ART / "mark.svg"), output_width=768, output_height=768)
mark = Image.open(BytesIO(rendered)).convert("RGBA")


def stamp(canvas, size, xy):
    glyph = mark.resize((size, size), Image.Resampling.LANCZOS)
    canvas.paste(glyph, xy, glyph)


ink = "#142D32"
icon = Image.new("RGB", (512, 512), ink)
stamp(icon, 600, (-44, -44))
icon.save(RES / "greattv_icon.png", optimize=True)
mark.resize((432, 432), Image.Resampling.LANCZOS).save(RES / "greattv_foreground.png", optimize=True)
symbol = Image.new("RGBA", (144, 144), "white")
symbol.putalpha(mark.getchannel("A").resize(symbol.size, Image.Resampling.LANCZOS))
symbol.save(ROOT / "app/assets/symbols/greattv.png", optimize=True)

banner = Image.new("RGB", (960, 540), ink)
draw = ImageDraw.Draw(banner)
draw.polygon([(0, 495), (205, 320), (300, 385), (545, 180), (765, 340), (960, 168),
              (960, 540), (0, 540)], fill="#19383D")
draw.polygon([(235, 540), (570, 292), (714, 399), (960, 229), (960, 540)], fill="#204247")
stamp(banner, 380, (48, 73))
font = ImageFont.truetype(str(ROOT / "app/assets/fonts/InterVariable.ttf"), 126)
font.set_variation_by_name("Bold")
draw.text((415, 271), "GreatTV", font=font, anchor="lm", fill="#E8FAEE")
banner.resize((640, 360), Image.Resampling.LANCZOS).save(RES / "greattv_banner.png", optimize=True)
