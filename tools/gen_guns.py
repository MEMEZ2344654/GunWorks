import contextlib
import json
import math
import os

import numpy as np
from PIL import Image

OUT = os.environ.get("GUN_OUT", "src/main/resources/assets/gunworks")
K = 0.036
YB = 12.4
CX = 8.0
TEX = "gunworks:item/ar15"
TS = 256

ZM = -11.7
SH = 0.0

MAT = {
    "black": 0, "recv": 1, "steel": 2, "barrel": 3, "bright": 4, "poly": 5,
    "mlok": 6, "stipple": 7, "magrib": 8, "dark": 9, "hider": 10, "rubber": 11,
}
FACES = ("north", "east", "south", "west", "up", "down")


def Z(u):
    return ZM + (u + SH) * K


def Y(h):
    return YB + h * K


def X(x):
    return CX + x * K


def rd(v):
    return round(v, 4)


@contextlib.contextmanager
def shift(du):
    global SH
    old = SH
    SH = old + du
    try:
        yield
    finally:
        SH = old


def uvrect(mat):
    if mat == "rail":
        return [241 / 16, 0.0, 255 / 16, 16.0]
    if mat == "rib":
        return [1 / 16, 241 / 16, 239 / 16, 255 / 16]
    i = MAT[mat]
    c, r = i % 7, i // 7
    return [(c * 16 + 1) / 16, (r * 16 + 1) / 16, (c * 16 + 15) / 16, (r * 16 + 15) / 16]


def el(name, u0, u1, h0, h1, x0, x1, mat, faces=None, rot=None):
    z0, z1 = sorted((Z(u0), Z(u1)))
    y0, y1 = sorted((Y(h0), Y(h1)))
    xa, xb = sorted((X(x0), X(x1)))
    f = {}
    for d in FACES:
        spec = (faces or {}).get(d, mat)
        m, fr = spec if isinstance(spec, tuple) else (spec, 0)
        f[d] = {"uv": uvrect(m), "texture": "#0"}
        if fr:
            f[d]["rotation"] = fr
    e = {"name": name, "from": [rd(xa), rd(y0), rd(z0)], "to": [rd(xb), rd(y1), rd(z1)], "faces": f}
    if rot:
        e["rotation"] = {"angle": rot[0], "axis": rot[1], "origin": [rd(v) for v in rot[2]]}
    return e


def cylz(name, u0, u1, r, mat, cy=0.0, cx=0.0, wide_faces=None, rib=False):
    s = 0.383 * r
    l = 0.924 * r
    o = [X(cx), Y(cy), Z((u0 + u1) / 2)]
    tf = {"up": ("rib", 90), "down": ("rib", 90)} if rib else None
    wf = {"east": "rib", "west": "rib"} if rib else wide_faces
    return [
        el(name + "_t", u0, u1, cy - l, cy + l, cx - s, cx + s, mat, tf),
        el(name + "_w", u0, u1, cy - s, cy + s, cx - l, cx + l, mat, wf),
        el(name + "_p", u0, u1, cy - l, cy + l, cx - s, cx + s, mat, tf, rot=(45, "z", o)),
        el(name + "_m", u0, u1, cy - l, cy + l, cx - s, cx + s, mat, tf, rot=(-45, "z", o)),
    ]


def cylx(name, uc, hc, r, x0, x1, mat, faces=None):
    s = 0.383 * r
    l = 0.924 * r
    o = [X((x0 + x1) / 2), Y(hc), Z(uc)]
    return [
        el(name + "_t", uc - s, uc + s, hc - l, hc + l, x0, x1, mat, faces),
        el(name + "_w", uc - l, uc + l, hc - s, hc + s, x0, x1, mat, faces),
        el(name + "_p", uc - s, uc + s, hc - l, hc + l, x0, x1, mat, faces, rot=(45, "x", o)),
        el(name + "_m", uc - s, uc + s, hc - l, hc + l, x0, x1, mat, faces, rot=(-45, "x", o)),
    ]


def sym(name, u0, u1, h0, h1, xin, xout, mat, faces=None):
    return [
        el(name + "_r", u0, u1, h0, h1, xin, xout, mat, faces),
        el(name + "_l", u0, u1, h0, h1, -xout, -xin, mat, faces),
    ]


def hider():
    e = []
    e += cylz("hider", 0, 62, 11.5, "hider")
    e += cylz("hider_front", 0, 6, 12.0, "steel")
    e += cylz("hider_rear", 56, 62, 12.5, "steel")
    e.append(el("hider_bore", -0.4, 0, -4, 4, -4, 4, "dark"))
    return e


def suppressor():
    e = []
    e += cylz("supp_body", -88, 56, 22.0, "black")
    e += cylz("supp_cap", -88, -82, 22.6, "steel")
    e += cylz("supp_mount", 50, 66, 15.0, "steel")
    for i, u in enumerate((-62, -36, -10, 16, 40)):
        e += cylz("supp_ring%d" % i, u, u + 3, 22.7, "steel")
    e.append(el("supp_bore", -88.4, -88, -5, 5, -5, 5, "dark"))
    return e


def barrel():
    e = []
    e += cylz("barrel", 60, 135, 7.2, "barrel")
    e += cylz("gasblock", 104, 126, 10.5, "steel")
    e += cylz("gasblock_clamp", 108, 112, 11.2, "bright")
    return e


def handguard():
    e = []
    e += cylz("handguard", 130, 392, 21.8, "recv", wide_faces={"east": "mlok", "west": "mlok"})
    e += cylz("hg_cap", 130, 138, 22.4, "steel")
    e += cylz("barrel_nut", 384, 400, 23.0, "barrel")
    e.append(el("hg_rail", 130, 392, 19.5, 30, -10.5, 10.5, "recv", {"up": "rail"}))
    return e


def sights():
    e = []
    e.append(el("fs_base", 336, 366, 30, 33, -10.5, 10.5, "black"))
    e.append(el("fs_tower", 343, 357, 33, 47, -5, 5, "black"))
    e += sym("fs_ear", 343, 357, 33, 51, 5, 8, "black")
    e.append(el("fs_post", 348.8, 351.2, 33, 55.5, -0.9, 0.9, "bright"))
    e.append(el("rs_base", 574, 604, 30, 34, -11.5, 11.5, "black"))
    e += sym("rs_wing", 578, 590, 34, 59.5, 8, 11.5, "black")
    e.append(el("rs_ring_top", 580, 590, 59.5, 63, -8, 8, "black"))
    e.append(el("rs_ring_bot", 580, 590, 47, 50.5, -8, 8, "black"))
    e += sym("rs_ring_side", 580, 590, 50.5, 59.5, 4.5, 8, "black")
    return e


def upper(rail=True):
    e = []
    e.append(el("upper", 395, 640, -19, 25, -16.5, 16.5, "recv"))
    if rail:
        e.append(el("upper_rail", 395, 640, 25, 30, -10.5, 10.5, "recv", {"up": "rail"}))
    e.append(el("seam_r", 430, 640, -20, -18.6, 16.4, 16.9, "dark"))
    e.append(el("seam_l", 430, 640, -20, -18.6, -16.9, -16.4, "dark"))
    e.append(el("cover", 470, 548, -3, 19, 16.4, 17.7, "recv"))
    e.append(el("cover_front", 467.5, 470, -4, 20, 16.4, 17.9, "dark"))
    e.append(el("cover_rear", 548, 550.5, -4, 20, 16.4, 17.9, "dark"))
    e.append(el("cover_top", 467.5, 550.5, 19, 20.5, 16.4, 17.9, "dark"))
    e.append(el("cover_bot", 467.5, 550.5, -4.5, -3, 16.4, 17.9, "dark"))
    e.append(el("deflector", 552, 566, 4, 20, 16.4, 21, "recv"))
    e.append(el("fwd_assist", 598, 618, 4, 14, 16.4, 23, "recv"))
    e.append(el("fwd_assist_cap", 612, 620, 2.5, 15.5, 21.5, 24.5, "steel"))
    e.append(el("ch_body", 636, 690, 14, 24, -6.5, 6.5, "poly"))
    e += sym("ch_latch", 664, 692, 14, 22, 6.5, 22, "poly")
    e += sym("ch_latch_top", 664, 692, 22, 25, 8, 20, "black")
    return e


def lower():
    e = []
    e.append(el("lower", 430, 646, -42, -19, -15.5, 15.5, "recv"))
    e.append(el("magwell", 462, 548, -65, -19, -15.5, 15.5, "recv"))
    e.append(el("magwell_flare", 458, 552, -69, -62, -16.2, 16.2, "recv"))
    e.append(el("mag_release", 551, 561, -39, -31, 15.4, 21, "bright"))
    e.append(el("bolt_catch", 531, 549, -30, -23, -19.2, -15.4, "bright"))
    e.append(el("bolt_catch_paddle", 531, 543, -24, -14, -19.4, -16.4, "bright"))
    e += sym("pivot_pin", 450, 458, -34, -26, 15.4, 18.5, "bright")
    e += sym("takedown_pin", 628, 636, -34, -26, 15.4, 18.5, "bright")
    e.append(el("selector_hub", 596, 608, -40, -28, -18.5, -15.4, "steel"))
    e.append(el("selector", 596, 626, -37, -31, -22, -18.4, "bright"))
    e.append(el("guard_front", 548, 554, -66, -42, -2.5, 2.5, "recv"))
    e.append(el("guard_bottom", 548, 616, -70, -65, -2.5, 2.5, "recv"))
    e.append(el("trigger_upper", 574, 581, -55, -42, -3.5, 3.5, "steel"))
    e.append(el("trigger_lower", 568, 575, -63, -55, -3.5, 3.5, "steel"))
    for i in range(8):
        c = 606 + 5 * i
        top = -38 - 14 * i
        bot = top - 14.6
        e.append(el("grip%d" % i, c - 19, c + 19, bot, top, -15, 15, "poly", {"east": "stipple", "west": "stipple"}))
    e.append(el("grip_cap", 641 - 20, 641 + 20, -154, -149.5, -15.5, 15.5, "black"))
    e.append(el("tower", 636, 664, -34, 12, -15.5, 15.5, "recv"))
    e += cylz("castle_nut", 662, 674, 19.0, "barrel")
    e += cylz("ext_tube", 670, 705, 14.5, "black")
    e.append(el("stock_lug", 676, 702, -30, -14, -6, 6, "poly"))
    return e


def stock():
    e = []
    e.append(el("stock_front", 700, 780, -30, 16.5, -15.5, 15.5, "poly"))
    e.append(el("stock_rear", 780, 866, -42, 19, -20.5, 20.5, "poly"))
    e.append(el("stock_pad_low", 866, 880, -54, -10, -19, 19, "rubber"))
    e.append(el("stock_pad_high", 864, 876, -10, 28, -19, 19, "rubber"))
    e.append(el("stock_lever", 704, 722, -33, -30, -4, 4, "black"))
    return e


def stock_a2():
    e = []
    e.append(el("a2_stock_1", 664, 728, -30, 18, -17, 17, "poly"))
    e.append(el("a2_stock_2", 728, 798, -48, 19, -19, 19, "poly"))
    e.append(el("a2_stock_3", 798, 866, -66, 22, -21, 21, "poly"))
    e.append(el("a2_butt", 866, 883, -82, 29, -20, 20, "rubber"))
    e.append(el("a2_trap", 740, 790, -48.5, -47.5, -6, 6, "dark"))
    return e


def mag_curved(name, length):
    e = []
    n = math.ceil(length / 18.0)
    sh = length / n
    for i in range(n):
        d0 = i * sh
        d1 = (i + 1) * sh + 0.6
        c = 505 - 0.00095 * ((d0 + d1) / 2) ** 2
        e.append(el("%s%d" % (name, i), c - 21, c + 21, -50 - d1, -50 - d0, -11.25, 11.25, "poly",
                    {"east": "magrib", "west": "magrib"}))
    cb = 505 - 0.00095 * length ** 2
    e.append(el(name + "_base", cb - 23, cb + 23, -50 - length - 4.5, -50 - length - 0.2, -12.4, 12.4, "black"))
    return e


def mag_std():
    return mag_curved("mag", 145)


def mag_ext():
    return mag_curved("mag_ext", 190)


def mag_drum():
    e = []
    e.append(el("drum_neck", 484, 526, -122, -50, -11.25, 11.25, "poly", {"east": "magrib", "west": "magrib"}))
    e.append(el("drum_neck_band", 480, 530, -88, -76, -13, 13, "black"))
    e.append(el("drum_hub", 466, 544, -203, -104, -12, 12, "poly"))
    for side, name in ((-1, "l"), (1, "r")):
        x0, x1 = (12, 60) if side > 0 else (-60, -12)
        e += cylx("drum_" + name, 505, -150, 47.5, x0, x1, "poly")
        xo0, xo1 = (60, 61.8) if side > 0 else (-61.8, -60)
        e += cylx("drum_face_" + name, 505, -150, 38, xo0, xo1, "steel")
        xb0, xb1 = (61.8, 63.4) if side > 0 else (-63.4, -61.8)
        e += cylx("drum_button_" + name, 505, -150, 7, xb0, xb1, "black")
        xr0, xr1 = (60, 62.6) if side > 0 else (-62.6, -60)
        e += cylx("drum_ring_" + name, 505, -150, 44, xr0, xr1, "black")
    e.append(el("drum_cap", 466, 544, -207, -203, -62, 62, "black"))
    return e


MAGS = {"std": mag_std, "ext": mag_ext, "drum": mag_drum}


def gun_ar15(mag, supp):
    e = []
    e += suppressor() if supp else hider()
    e += barrel()
    e += handguard()
    e += sights()
    e += upper()
    e += lower()
    e += stock()
    e += MAGS[mag]()
    return e


def carry_handle():
    e = []
    e.append(el("ch_top", 540, 705, 56, 64, -13, 13, "recv"))
    e.append(el("ch_leg_front", 540, 562, 25, 56, -13, 13, "recv"))
    e.append(el("ch_leg_rear", 668, 705, 25, 56, -13, 13, "recv"))
    e.append(el("ch_grip_bar", 580, 650, 58, 62, -10, 10, "black", {"up": "rail"}))
    e.append(el("rs_bot", 686, 700, 64, 66.5, -13, 13, "black"))
    e.append(el("rs_top", 686, 700, 73.5, 80, -10, 10, "black"))
    e += sym("rs_side", 686, 700, 66.5, 73.5, 3.5, 10, "black")
    e.append(el("rs_windage", 688, 698, 58, 68, 13, 19, "steel"))
    e.append(el("rs_elev", 668, 684, 40, 56, -19, -13, "steel"))
    return e


def front_a2():
    e = []
    e += cylz("barrel", 60, 230, 8.5, "barrel")
    e += cylz("fsb", 172, 212, 11.5, "steel")
    e.append(el("fs_tower", 186, 198, 8, 63, -4, 4, "black"))
    e += sym("fs_ear", 186, 198, 52, 66, 4, 7, "black")
    e.append(el("fs_post", 190.5, 193.5, 63, 70.5, -1.5, 1.5, "bright"))
    e += cylz("hg_ring", 222, 232, 26.0, "steel")
    e += cylz("handguard", 232, 482, 24.5, "poly", rib=True)
    e += cylz("delta_ring", 482, 497, 27.0, "steel")
    return e


def gun_m16(mag, supp):
    e = []
    e += suppressor() if supp else hider()
    e += front_a2()
    e += carry_handle()
    with shift(102):
        e += upper(rail=False)
        e += lower()
        e += stock_a2()
        e += MAGS[mag]()
    return e


def bbox(elements):
    lo = [1e9] * 3
    hi = [-1e9] * 3
    for e in elements:
        for i in range(3):
            lo[i] = min(lo[i], e["from"][i])
            hi[i] = max(hi[i], e["to"][i])
    return lo, hi


def rot_matrix(rx, ry, rz):
    a, b, c = (math.radians(v) for v in (rx, ry, rz))
    mx = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    my = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    mz = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    return mx @ my @ mz


def centered(rot, scale, center):
    r = rot_matrix(*rot)
    t = -scale * (r @ (np.array(center) - 8.0))
    return [rd(float(v)) for v in t]


def hand_translation(ref_shift):
    r = rot_matrix(0, 10, 0)
    t = np.array([0.0, 1.0, -3.0]) + r @ (0.6 * np.array([0.0, 0.0, ref_shift]))
    return [rd(float(v)) for v in t]


def display(elements, gui_scale, hand_t=(0, 1, -3), hand_scale=0.6, third_scale=0.45, ground_scale=0.3, fixed_scale=0.4):
    lo, hi = bbox(elements)
    c = [(lo[i] + hi[i]) / 2 for i in range(3)]
    gr = [25, -135, 0]
    fr = [0, -90, 0]
    ht = list(hand_t)
    return {
        "gui": {"rotation": gr, "translation": centered(gr, gui_scale, c), "scale": [gui_scale] * 3},
        "firstperson_righthand": {"rotation": [0, 10, 0], "translation": ht, "scale": [hand_scale] * 3},
        "firstperson_lefthand": {"rotation": [0, -10, 0], "translation": ht, "scale": [hand_scale] * 3},
        "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [0, 1, 0], "scale": [third_scale] * 3},
        "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [0, 1, 0], "scale": [third_scale] * 3},
        "ground": {"rotation": [0, 0, 0], "translation": [rd(-ground_scale * (c[0] - 8)), 2, rd(-ground_scale * (c[2] - 8))], "scale": [ground_scale] * 3},
        "fixed": {"rotation": fr, "translation": centered(fr, fixed_scale, c), "scale": [fixed_scale] * 3},
    }


def icon_display(elements):
    lo, hi = bbox(elements)
    dim = max(hi[i] - lo[i] for i in range(3))
    s = rd(min(2.2, 10.0 / dim))
    return display(elements, s, (0, 1, -3), 0.65, 0.385, 0.5, s)


def recenter(elements):
    lo, hi = bbox(elements)
    off = [8 - (lo[i] + hi[i]) / 2 for i in range(3)]
    out = []
    for e in elements:
        n = json.loads(json.dumps(e))
        n["from"] = [rd(n["from"][i] + off[i]) for i in range(3)]
        n["to"] = [rd(n["to"][i] + off[i]) for i in range(3)]
        if "rotation" in n:
            n["rotation"]["origin"] = [rd(n["rotation"]["origin"][i] + off[i]) for i in range(3)]
        out.append(n)
    return out


def model(elements, disp, overrides=None):
    m = {
        "texture_size": [TS, TS],
        "textures": {"0": TEX, "particle": TEX},
        "elements": elements,
        "display": disp,
    }
    if overrides:
        m["overrides"] = overrides
    return m


def swatch(base, noise, rng):
    a = np.zeros((16, 16, 3), dtype=np.float32)
    a[:] = base
    a += rng.normal(0, noise, (16, 16, 1))
    return a


def make_texture():
    rng = np.random.default_rng(15)
    img = np.zeros((TS, TS, 4), dtype=np.float32)
    img[..., 3] = 255
    img[..., :3] = (20, 20, 22)

    def put(name, arr):
        i = MAT[name]
        c, r = i % 7, i // 7
        img[r * 16:r * 16 + 16, c * 16:c * 16 + 16, :3] = np.clip(arr, 0, 255)

    put("black", swatch((32, 33, 36), 2.5, rng))
    put("recv", swatch((46, 47, 51), 2.5, rng))
    put("steel", swatch((92, 95, 102), 4, rng))
    put("barrel", swatch((58, 60, 66), 3, rng))
    put("bright", swatch((150, 153, 160), 5, rng))
    put("poly", swatch((25, 25, 27), 2, rng))
    put("dark", swatch((9, 9, 11), 1, rng))

    a = swatch((46, 47, 51), 2.5, rng)
    for i in range(5):
        x = 1 + 3 * i
        a[4:12, x:x + 2] = (8, 8, 10)
    put("mlok", a)

    a = swatch((38, 39, 43), 2, rng)
    for y in (3, 7, 11):
        a[y:y + 2, 3:13] = (7, 7, 9)
    put("hider", a)

    a = swatch((30, 30, 33), 1.5, rng)
    for y in range(16):
        for x in range(16):
            if x % 2 == 0 and y % 2 == 0:
                a[y, x] = (54, 54, 59)
    put("stipple", a)

    a = swatch((26, 26, 28), 1.5, rng)
    for y in range(16):
        a[y, :] += 10 if y % 4 in (0, 1) else -6
    put("magrib", a)

    a = swatch((15, 15, 16), 1.2, rng)
    for y in range(16):
        for x in range(16):
            if (x + y) % 3 == 0:
                a[y, x] -= 5
    put("rubber", a)

    for y in range(TS):
        col = (46, 47, 52) if (y // 5) % 2 == 0 else (12, 12, 14)
        img[y, 240:256, :3] = col

    for x in range(240):
        col = (44, 44, 49) if (x // 6) % 2 == 0 else (16, 16, 18)
        img[240:256, x, :3] = col
    img[240:256, 240:256, :3] = (46, 47, 52)

    Image.fromarray(img.astype(np.uint8), "RGBA").save(os.path.join(OUT, "textures/item/ar15.png"))


def make_ammo():
    pal = {
        "tip": (150, 150, 158), "tip2": (110, 110, 118),
        "hi": (255, 224, 130), "br": (214, 170, 64), "mid": (190, 120, 50), "rim": (120, 84, 30),
    }
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for col in (3, 7, 11):
        px[col + 1, 2] = pal["tip"] + (255,)
        px[col, 3] = pal["tip"] + (255,)
        px[col + 1, 3] = pal["tip2"] + (255,)
        px[col, 4] = pal["tip"] + (255,)
        px[col + 1, 4] = pal["tip2"] + (255,)
        px[col, 5] = pal["tip"] + (255,)
        px[col + 1, 5] = pal["tip2"] + (255,)
        for y in range(6, 8):
            px[col, y] = pal["hi"] + (255,)
            px[col + 1, y] = pal["br"] + (255,)
        for y in range(8, 14):
            px[col, y] = pal["br"] + (255,)
            px[col + 1, y] = pal["mid"] + (255,)
        px[col, 14] = pal["rim"] + (255,)
        px[col + 1, 14] = pal["rim"] + (255,)
    im.save(os.path.join(OUT, "textures/item/ammo_556.png"))


def write(path, obj):
    full = os.path.join(OUT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w") as f:
        json.dump(obj, f, indent=1)


def check(name, elements):
    for e in elements:
        for v in e["from"] + e["to"]:
            assert -16 <= v <= 32, (name, e["name"], v)
        if "rotation" in e:
            assert e["rotation"]["angle"] in (-45, -22.5, 22.5, 45), e["name"]
    return len(elements)


def build_set(prefix, builder, zm, gui, hand_t):
    global ZM
    ZM = zm
    mdir = "models/item/"
    overrides = [
        {"predicate": {"custom_model_data": i}, "model": "gunworks:item/%s_%s" % (prefix, n)}
        for i, n in ((1, "ext"), (2, "drum"), (3, "supp"), (4, "supp_ext"), (5, "supp_drum"))
    ]
    variants = {
        prefix: ("std", False), prefix + "_ext": ("ext", False), prefix + "_drum": ("drum", False),
        prefix + "_supp": ("std", True), prefix + "_supp_ext": ("ext", True), prefix + "_supp_drum": ("drum", True),
    }
    for name, (mag, supp) in variants.items():
        els = builder(mag, supp)
        n = check(name, els)
        disp = display(els, gui - (0.03 if supp else 0), hand_t)
        write(mdir + name + ".json", model(els, disp, overrides if name == prefix else None))
        lo, hi = bbox(els)
        print(name, n, [round(v, 2) for v in lo], [round(v, 2) for v in hi])
    parts = [(prefix + "_suppressor", suppressor())]
    with shift(102 if prefix == "m16" else 0):
        parts += [(prefix + "_extended_mag", mag_ext()), (prefix + "_drum_mag", mag_drum())]
    for name, els in parts:
        els = recenter(els)
        check(name, els)
        write(mdir + name + ".json", model(els, icon_display(els)))


def main():
    os.makedirs(os.path.join(OUT, "textures/item"), exist_ok=True)
    make_texture()
    make_ammo()
    build_set("ar15", gun_ar15, -11.7, 0.52, (0, 1, -3))
    ar_ref = -11.7 + 623.5 * K
    m_ref = -12.7 + 725.5 * K
    build_set("m16", gun_m16, -12.7, 0.46, hand_translation(ar_ref - m_ref))
    write("models/item/ammo_556.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "gunworks:item/ammo_556"}})


if __name__ == "__main__":
    main()
