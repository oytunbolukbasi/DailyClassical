#!/usr/bin/env python3
"""Round 1 illustrations for design/quiz-seruven: three style directions.

  python3 build.py            writes the SVG sources next to this file
  sh render.sh                rasterises them to @2x PNG (headless Chrome)

Each direction has a mascot (idle pose, light and dark variant, transparent ground)
and one Seruven hook illustration (Heiligenstadt, 1802; one version, like a painting).
"""
import math, os, random

OUT = os.path.dirname(os.path.abspath(__file__))


def write(name, w, h, body, bg=None):
    rect = f'<rect width="{w}" height="{h}" fill="{bg}"/>' if bg else ''
    svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" '
           f'fill="none" stroke-linecap="round" stroke-linejoin="round">{rect}{body}</svg>\n')
    with open(os.path.join(OUT, name), 'w') as f:
        f.write(svg)


def f1(x):
    return f'{x:.1f}'


# ───────────────────────── Direction A: ink and wash ─────────────────────────

A_LIGHT = dict(ink='#2A2420', hair='#8A7868', coat='#4F4034', skin='#E7C3A0', red='#B4382A',
               sand='#D9BE96', vest='#C9AE86', paper='#FBF8F2', inkop='1', washop='1', wk=1.0)
A_DARK = dict(ink='#EFE8DC', hair='#8E7F6E', coat='#6A5848', skin='#D9A982', red='#D2543F',
              sand='#D4AE84', vest='#A88E6C', paper='#3A342E', inkop='1', washop='1', wk=1.5, feat='#2A2420')


def a_defs(seed=3, grain='1.7 0 0 0 .02'):
    return f'''<defs>
<filter id="wob" x="-5%" y="-5%" width="110%" height="110%"><feTurbulence type="fractalNoise" baseFrequency=".022" numOctaves="2" seed="{seed}"/><feDisplacementMap in="SourceGraphic" scale="3.2" xChannelSelector="R" yChannelSelector="G"/></filter>
<filter id="wob2" x="-5%" y="-5%" width="110%" height="110%"><feTurbulence type="fractalNoise" baseFrequency=".03" numOctaves="2" seed="{seed + 8}"/><feDisplacementMap in="SourceGraphic" scale="4.2" xChannelSelector="G" yChannelSelector="R"/></filter>
<filter id="wash" x="-10%" y="-10%" width="120%" height="120%"><feTurbulence type="fractalNoise" baseFrequency=".014" numOctaves="3" seed="{seed + 2}" result="n"/><feDisplacementMap in="SourceGraphic" in2="n" scale="16" xChannelSelector="R" yChannelSelector="B" result="d"/><feGaussianBlur in="d" stdDeviation=".7" result="b"/><feTurbulence type="fractalNoise" baseFrequency=".028" numOctaves="4" seed="{seed + 5}" result="g"/><feColorMatrix in="g" type="matrix" values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  {grain}" result="ga"/><feComposite in="b" in2="ga" operator="in"/></filter>
</defs>'''


WK = 1.0


def wash(d, col, op, edge=True):
    """A watercolour patch: soft fill plus a slightly darker pooled edge."""
    op = min(1, op * WK)
    e = f'<path d="{d}" stroke="{col}" stroke-width="2.4" stroke-opacity="{op * .55:.2f}"/>' if edge else ''
    return f'<g filter="url(#wash)"><path d="{d}" fill="{col}" fill-opacity="{op:.2f}"/>{e}</g>'


def ink(paths, col, w=2.3):
    """Pen line drawn twice: a firm stroke and a thinner restated one, each with its own wobble."""
    a = ''.join(f'<path d="{d}" stroke-width="{sw if sw else w}"/>' for d, sw in paths)
    b = ''.join(f'<path d="{d}" stroke-width="{(sw if sw else w) * .42:.2f}"/>' for d, sw in paths)
    return (f'<g stroke="{col}" filter="url(#wob)">{a}</g>'
            f'<g stroke="{col}" stroke-opacity=".55" filter="url(#wob2)" transform="translate(1.3 -.9)">{b}</g>')


def a_hair_strokes(rng, cx, cy, rx, ry, n=46, target=18, lo=40, hi=72):
    """Locks that leave the scalp and are then bent to the right, as if he had walked in from the wind."""
    out = []
    for i in range(n):
        t = i / (n - 1)
        ang = 204 - t * 222 + rng.uniform(-4, 4)
        a = math.radians(ang)
        k = rng.uniform(.74, 1.0)
        x, y = cx + math.cos(a) * rx * k, cy - math.sin(a) * ry * k
        ln = rng.uniform(lo, hi) * (1.0 if 30 < ang < 170 else .8)
        steps = 12
        h, ph, fr = ang, rng.uniform(0, 6.28), rng.uniform(.5, .9)
        pts = [(x, y)]
        for j in range(steps):
            h += (target - h) * .085 + math.sin(ph + j * fr) * 7
            x += math.cos(math.radians(h)) * ln / steps
            y -= math.sin(math.radians(h)) * ln / steps
            pts.append((x, y))
        d = f'M{f1(pts[0][0])} {f1(pts[0][1])}' + ''.join(
            f'Q{f1(pts[j][0])} {f1(pts[j][1])} {f1((pts[j][0] + pts[j + 1][0]) / 2)} {f1((pts[j][1] + pts[j + 1][1]) / 2)}' for j in range(1, steps))
        out.append((d, rng.choice([1.2, 1.6, 2.0, 2.6, 3.2])))
    return out


def a_mascot(p):
    global WK
    WK = p['wk']
    rng = random.Random(7)
    hair_blob = ('M140 220C112 208 102 172 116 146C98 118 118 82 150 82C166 50 212 44 232 62C262 40 312 60 306 96'
                 'C336 104 338 142 312 154C318 180 300 206 268 218C266 198 262 176 254 162C242 142 224 136 204 142'
                 'C184 134 160 144 150 166C146 184 146 202 140 220Z')
    face = 'M150 166C146 198 154 228 172 248C184 260 196 264 204 264C216 264 228 258 238 246C254 226 258 196 254 164C244 140 222 134 204 140C184 134 158 142 150 166Z'
    coat = ('M158 280C130 290 104 304 92 322C80 350 76 400 72 452C110 470 160 474 204 472C252 474 296 470 332 452'
            'C330 400 326 350 314 322C302 304 276 290 248 280L204 330Z')
    vest = 'M176 300L204 356L232 300C222 318 212 326 204 326C196 326 186 318 176 300Z'
    scarf = 'M166 262C184 280 222 280 240 260L246 286C228 304 216 312 204 314C190 312 176 304 160 288Z'
    tails = 'M192 306L182 342L204 332L224 340L214 306Z'
    hand = 'M256 366C254 352 262 346 268 356C270 344 280 344 282 356C286 346 296 348 294 360C300 354 306 362 300 372L292 386L262 384Z'
    quill = 'M302 330C296 300 310 266 340 240C346 270 334 304 312 332Z'
    HEAD = '<g transform="translate(200 266) scale(1.13) translate(-200 -266)">'
    s = [a_defs(3, '1.7 0 0 0 .02' if p['wk'] == 1 else '.5 0 0 0 .7')]
    # washes, laid a little off the line, as a brush would
    s.append(f'<g opacity="{p["washop"]}" transform="translate(3 2)">')
    s.append(wash(coat, p['coat'], .6))
    s.append(wash('M100 330C90 370 84 420 82 456C130 468 190 470 250 466C240 430 200 400 160 380C130 366 110 350 100 330Z', p['coat'], .5, False))
    s.append(wash('M84 396C130 372 204 362 272 356L288 388C222 398 144 412 98 436Z', p['coat'], .4))
    s.append(wash(vest, p['vest'], .55))
    s.append(HEAD)
    s.append(wash(hair_blob, p['hair'], .5))
    s.append(wash('M122 150C108 124 124 92 152 90C176 62 214 60 230 76C206 98 152 108 122 150Z', p['hair'], .4, False))
    if p['wk'] > 1:
        s.append(f'<path d="{face}" fill="{p["skin"]}" filter="url(#wob)"/>')
    s.append(wash(face, p['skin'], .62))
    s.append(wash('M226 204C232 196 244 198 246 208C244 218 230 218 226 204Z', p['red'], .2, False))
    s.append('</g>')
    s.append(wash(scarf, p['red'], .9))
    s.append(wash(tails, p['red'], .82))
    s.append(wash(hand, p['skin'], .7))
    s.append(wash(quill, p['sand'], .5))
    s.append('</g>')
    s.append(f'<g fill="{p["paper"]}" filter="url(#wob)"><path d="M160 238L146 264L178 292L192 268Z"/><path d="M248 236L260 262L230 292L216 268Z"/></g>')
    H = []   # head lines (scaled with the head)
    H += a_hair_strokes(rng, 200, 160, 54, 54)
    H += [('M150 168C144 186 146 204 138 220', 2.6), ('M146 180C138 194 138 206 130 214', 1.6), ('M254 164C262 184 260 204 268 218', 2.6),
          ('M260 176C270 192 268 204 278 212', 1.6), ('M156 160C166 144 186 138 204 146C222 136 244 146 252 162', 1.6)]
    H += [('M150 190C150 218 160 240 176 252C188 262 198 266 206 266C218 264 232 256 240 242C250 226 254 208 254 188', 3.0),
          ('M197 255C202 258 209 258 213 254', 1.5)]
    H += [('M163 187C171 181 181 181 189 187', 2.8), ('M213 185C221 178 231 177 240 181', 2.8),
          ('M168 194C174 197 181 197 186 194', 1.1), ('M218 192C224 195 231 194 236 190', 1.1),
          ('M201 180C198 193 192 204 189 212C192 221 204 222 211 216', 2.4), ('M208 213C211 210 214 211 215 214', 1.4),
          ('M179 234C190 230 208 230 222 233', 3.0), ('M222 233C226 231 228 228 228 224', 2.0), ('M179 234C176 235 174 237 173 240', 2.0),
          ('M174 214C170 220 169 226 171 231', 1.2), ('M227 212C232 217 233 222 232 226', 1.2),
          ('M191 242C198 244 206 244 211 241', 1.1)]
    brow = (f'<g fill="{p.get("feat", p["ink"])}" filter="url(#wob)">'
            '<path d="M154 172C166 158 186 164 199 182C185 175 170 172 157 180Z"/>'
            '<path d="M207 180C215 160 235 151 252 157C239 160 224 169 212 185Z"/>'
            '<path d="M180 184C184 183 188 185 189 189C188 193 183 194 180 191Z"/><path d="M230 180C234 179 238 181 239 185C238 189 233 190 230 187Z"/></g>')
    L = []
    L += [('M160 238L146 264L178 292L192 268', 2.4), ('M248 236L260 262L230 292L216 268', 2.4),
          ('M168 264C186 280 220 280 238 262', 2.0), ('M162 288C178 302 192 310 204 314C218 310 232 300 246 286', 2.2),
          ('M192 306L182 342L204 332L224 340L214 306', 2.0), ('M196 290C202 296 208 296 212 290', 1.4),
          ('M186 284C190 292 194 298 194 304', 1.2), ('M222 282C218 292 214 298 214 304', 1.2)]
    L += [('M150 284C126 292 104 306 92 324C82 348 78 392 76 440', 3.0), ('M256 284C280 292 302 306 314 324C324 348 328 392 330 440', 3.0),
          ('M156 288L128 332L170 358L196 326', 2.4), ('M252 288L276 330L236 356L212 326', 2.4),
          ('M128 332L140 352', 1.4), ('M276 330L264 350', 1.4),
          ('M82 394C128 372 204 362 256 357', 3.0), ('M96 436C144 412 220 398 290 388', 3.0),
          ('M318 398C306 400 300 402 296 404', 2.4), ('M224 412C232 422 232 432 226 440C262 438 298 434 326 428', 2.6),
          ('M110 404C118 410 122 418 122 426', 1.3), ('M150 388C156 396 158 404 156 412', 1.3), ('M96 340C102 356 104 372 102 386', 1.3),
          ('M306 340C302 352 300 364 302 376', 1.3)]
    L += [('M256 368C254 352 262 346 268 356C270 344 280 344 282 356C286 346 296 348 294 360C300 354 306 362 300 372L294 384', 2.0),
          ('M268 356L268 368', 1.1), ('M282 356L282 368', 1.1), ('M294 360L293 370', 1.1),
          ('M280 392L340 240', 1.7), ('M302 330C296 300 310 266 340 240C346 270 334 304 312 332', 1.5),
          ('M304 312L318 296', 1.0), ('M308 292L326 276', 1.0), ('M318 318L330 300', 1.0), ('M316 272L334 258', 1.0)]
    s.append(ink(L, p['ink']))
    s.append(HEAD + ink(H, p['ink']) + brow + '</g>')
    return ''.join(s)


def a_hook():
    """Heiligenstadt, October 1802: he has stopped writing and looks out. The top third stays empty for the title."""
    global WK
    WK = 1.0
    p = A_LIGHT
    rng = random.Random(21)
    s = [a_defs(9)]
    W = []  # washes
    W.append(wash('M-60 250C40 228 120 262 220 244C330 226 420 258 520 240C580 232 620 244 680 236L680 960L-60 960Z', p['sand'], .34, False))   # wall
    W.append(wash('M-60 236C0 230 60 300 96 400C140 540 110 700 130 960L-60 960Z', p['hair'], .26, False))   # the dark side of the room
    s.append('<g transform="translate(3 2)">' + ''.join(W) + '</g>')
    W = []
    W.append(f'<path d="M318 338L528 338L528 618L318 618Z" fill="#FDFBF6"/>')                               # window light
    W.append(wash('M318 520C370 496 430 508 470 500C500 494 520 500 528 498L528 618L318 618Z', p['sand'], .6))  # hills
    W.append(wash('M318 566C380 548 450 562 528 548L528 618L318 618Z', p['vest'], .55, False))
    W.append(wash('M222 652L566 648L596 700L196 706Z', p['vest'], .7))                                     # table top
    W.append(wash('M196 706L596 700L596 726L198 730Z', p['coat'], .6))
    W.append(wash('M236 730L560 726L566 900L230 900Z', p['coat'], .3, False))                              # shadow under the table
    W.append(wash('M150 596C150 560 200 548 236 552C276 550 318 566 322 606C330 660 326 720 318 770L150 774C140 720 144 650 150 596Z', p['coat'], .8))  # coat
    W.append(wash('M300 600C330 604 356 622 372 648L352 668C334 650 316 640 296 640Z', p['coat'], .72))    # writing arm
    W.append(wash('M160 770C150 810 150 846 160 872L210 872C206 836 210 800 222 772Z', p['coat'], .6))     # coat tail
    W.append(wash('M186 558C170 520 180 468 222 456C266 438 310 468 308 512C312 542 298 562 270 568C240 576 204 574 186 558Z', p['hair'], .66))  # hair
    W.append(wash('M204 558C226 570 256 570 276 560L278 576C256 588 224 588 202 576Z', p['red'], .95))     # scarf at the nape
    W.append('<path d="M380 640L470 634L486 662L392 670Z" fill="#FDFBF6"/><path d="M470 668L530 662L540 684L478 690Z" fill="#FDFBF6"/>')
    L = []
    # window
    L += [('M318 338L528 338L528 618L318 618Z', 2.2), ('M306 326L540 326L540 630L306 630Z', 1.4), ('M423 338L423 618', 1.8), ('M318 452L528 452', 1.8),
          ('M306 630L296 644L550 644L540 630', 1.4)]
    # the village: church tower, roofs, hills, vineyard rows
    L += [('M360 520L360 476L372 440L384 476L384 520', 1.3), ('M372 440L372 428', 1.0), ('M368 432L376 432', .9), ('M366 492L378 492', .9),
          ('M384 506L410 506L416 520', 1.0), ('M340 522L348 510L360 510', 1.0),
          ('M318 520C370 496 430 508 470 500C500 494 520 500 528 498', 1.3), ('M318 566C380 548 450 562 528 548', 1.1),
          ('M452 474C456 470 460 470 463 474', .9), ('M468 464C472 460 476 460 479 464', .9)]
    for i in range(9):
        x = 330 + i * 22
        L.append((f'M{x} {578 + (i % 3) * 3}L{x + 10} {604 + (i % 2) * 4}', .9))
    # table, sheets, inkwell, candle
    L += [('M222 652L566 648L596 700L196 706Z', 2.0), ('M196 706L198 730L594 724L596 700', 1.8), ('M236 730L230 900', 2.0), ('M250 730L246 900', 1.2),
          ('M566 726L574 900', 2.0), ('M552 726L558 900', 1.2),
          ('M380 640L470 634L486 662L392 670Z', 1.3), ('M396 648L452 644', .8), ('M400 655L462 651', .8), ('M404 662L440 660', .8),
          ('M470 668L530 662L540 684L478 690Z', 1.2),
          ('M500 640C500 632 520 632 520 640L522 652L498 652Z', 1.4), ('M510 632L510 626', 1.2),
          ('M546 660C546 654 566 654 566 660', 1.2), ('M552 656L552 610L560 610L560 656', 1.3), ('M556 610L556 602', 1.0)]
    # chair
    L += [('M150 640L146 900', 2.2), ('M172 776L170 900', 1.8), ('M316 776L322 900', 2.0), ('M150 776L320 772', 2.0), ('M148 824L172 822', 1.2)]
    # figure from behind
    L += [('M150 596C150 560 200 548 236 552C276 550 318 566 322 606C330 660 326 720 318 770', 2.4), ('M150 596C142 650 142 720 150 774', 2.4),
          ('M300 600C330 604 356 622 372 648', 2.2), ('M296 640C316 640 334 650 352 668', 2.0),
          ('M352 668C360 664 368 656 372 648', 1.5), ('M366 650C374 646 382 648 386 654C382 660 372 664 362 662', 1.4),
          ('M380 652L412 610', 1.2), ('M398 630C398 618 406 606 416 600C418 612 412 624 404 632', 1.0),
          ('M236 600C234 660 236 720 240 770', 1.1), ('M160 770C150 810 150 846 160 872L210 872C206 836 210 800 222 772', 1.8),
          ('M204 558C226 570 256 570 276 560', 1.7), ('M202 576C224 588 256 588 278 576', 1.7), ('M196 548L188 566L208 582', 1.4), ('M284 548L292 564L274 582', 1.4)]
    L += a_hair_strokes(rng, 244, 510, 40, 40, 44, target=-28, lo=26, hi=46)
    L += [('M190 520C182 536 186 550 196 558', 1.9), ('M300 516C306 534 298 552 286 560', 1.9)]
    s.append('<g transform="translate(330 300) scale(1.42) translate(-330 -326)">' + '<g transform="translate(3 2)">' + ''.join(W) + '</g>' + ink(L, p['ink']) + '</g>')
    return ''.join(s)


def build_a():
    write('a-mascot.svg', 400, 480, a_mascot(A_LIGHT))
    write('a-mascot-dark.svg', 400, 480, a_mascot(A_DARK))
    write('a-hook.svg', 600, 900, a_hook(), bg='#F4EDDF')


# ───────────────────────── Direction B: engraving ─────────────────────────

B_LIGHT = dict(ink='#33271C', paper='#F3EBDB', red='#B4382A', tint='#E3D3B4')


class Plate:
    """Collects clip paths and hatch layers for an engraved drawing."""

    def __init__(self, seed, ink):
        self.rng = random.Random(seed)
        self.defs = []
        self.ink = ink
        self.n = 0

    def clip(self, d, rule='nonzero'):
        self.n += 1
        self.defs.append(f'<clipPath id="c{self.n}"><path d="{d}" clip-rule="{rule}"/></clipPath>')
        return f'c{self.n}'

    def hatch(self, d, angle, sp, sw=.9, curve=0, bbox=(0, 0, 600, 900), rule='nonzero', broken=True):
        """Parallel burin lines, slightly bowed and broken, clipped to the shape d."""
        cid = self.clip(d, rule)
        x0, y0, x1, y1 = bbox
        cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
        R = math.hypot(x1 - x0, y1 - y0) / 2 + 4
        a = math.radians(angle)
        dx, dy = math.cos(a), math.sin(a)
        nx, ny = -dy, dx
        out = []
        o = -R
        while o < R:
            j = self.rng.uniform(-.25, .25) * sp
            ax, ay = cx + nx * (o + j) - dx * R, cy + ny * (o + j) - dy * R
            bx, by = cx + nx * (o + j) + dx * R, cy + ny * (o + j) + dy * R
            mx, my = (ax + bx) / 2 + nx * curve, (ay + by) / 2 + ny * curve
            dash = ''
            if broken:
                dash = f' stroke-dasharray="{self.rng.uniform(24, 70):.0f} {self.rng.uniform(1.5, 4):.1f} {self.rng.uniform(40, 120):.0f} {self.rng.uniform(1.5, 3):.1f}" stroke-dashoffset="{self.rng.uniform(0, 80):.0f}"'
            out.append(f'<path d="M{f1(ax)} {f1(ay)}Q{f1(mx)} {f1(my)} {f1(bx)} {f1(by)}"{dash}/>')
            o += sp
        return f'<g clip-path="url(#{cid})" stroke="{self.ink}" stroke-width="{sw}" stroke-linecap="butt">{"".join(out)}</g>'

    def lines(self, paths, w=1.6):
        return f'<g stroke="{self.ink}">' + ''.join(f'<path d="{d}" stroke-width="{sw if sw else w}"/>' for d, sw in paths) + '</g>'

    def head(self):
        return ('<defs><filter id="bur" x="-5%" y="-5%" width="110%" height="110%"><feTurbulence type="fractalNoise" baseFrequency=".05" numOctaves="2" seed="4"/>'
                '<feDisplacementMap in="SourceGraphic" scale="1.3" xChannelSelector="R" yChannelSelector="G"/></filter>' + ''.join(self.defs) + '</defs>')


FACE = 'M150 166C146 198 154 228 172 248C184 260 196 264 204 264C216 264 228 258 238 246C254 226 258 196 254 164C244 140 222 134 204 140C184 134 158 142 150 166Z'
HAIR = ('M140 220C112 208 102 172 116 146C98 118 118 82 150 82C166 50 212 44 232 62C262 40 312 60 306 96'
        'C336 104 338 142 312 154C318 180 300 206 268 218C266 198 262 176 254 162C242 142 224 136 204 142'
        'C184 134 160 144 150 166C146 184 146 202 140 220Z')
BROWS = ('<path d="M154 172C166 158 186 164 199 182C185 175 170 172 157 180Z"/>'
         '<path d="M207 180C215 160 235 151 252 157C239 160 224 169 212 185Z"/>'
         '<path d="M180 184C184 183 188 185 189 189C188 193 183 194 180 191Z"/><path d="M230 180C234 179 238 181 239 185C238 189 233 190 230 187Z"/>')
FACE_LINES = [('M150 190C150 218 160 240 176 252C188 262 198 266 206 266C218 264 232 256 240 242C250 226 254 208 254 188', 2.2),
              ('M197 255C202 258 209 258 213 254', 1.1),
              ('M163 187C171 181 181 181 189 187', 2.0), ('M213 185C221 178 231 177 240 181', 2.0),
              ('M168 194C174 197 181 197 186 194', .8), ('M218 192C224 195 231 194 236 190', .8),
              ('M201 180C198 193 192 204 189 212C192 221 204 222 211 216', 1.8), ('M208 213C211 210 214 211 215 214', 1.0),
              ('M179 234C190 230 208 230 222 233', 2.3), ('M222 233C226 231 228 228 228 224', 1.5), ('M179 234C176 235 174 237 173 240', 1.5),
              ('M174 214C170 220 169 226 171 231', .9), ('M227 212C232 217 233 222 232 226', .9), ('M191 242C198 244 206 244 211 241', .9)]


def b_mascot(p, medallion=False):
    P = Plate(5, p['ink'])
    ink_ = p['ink']
    s = []
    if medallion:
        s.append(f'<ellipse cx="200" cy="240" rx="186" ry="228" fill="{p["paper"]}"/><ellipse cx="200" cy="240" rx="178" ry="220" stroke="{ink_}" stroke-width="1"/>'
                 f'<ellipse cx="200" cy="240" rx="174" ry="216" stroke="{ink_}" stroke-width=".5"/>')
    g = []
    # ground shadow
    g.append(P.hatch('M112 458C112 448 300 448 300 458C300 470 112 470 112 458Z', 0, 2.2, .9, bbox=(100, 440, 310, 475)))
    # legs, shoes
    g.append(f'<path d="M172 410L168 450L187 450L193 414ZM215 414L220 450L239 450L236 410Z" fill="{p["paper"]}"/>')
    g.append(P.hatch('M172 410L168 450L187 450L193 414ZM215 414L220 450L239 450L236 410Z', 78, 2.6, .8, bbox=(160, 405, 245, 455)))
    g.append(f'<path d="M158 452C160 444 186 443 191 450L191 458L156 458ZM217 450C222 443 248 444 251 452L253 458L217 458Z" fill="{ink_}"/>')
    # coat
    coat = 'M152 310C138 318 132 332 130 348L122 412C150 424 180 426 204 426C230 426 260 424 288 412L278 348C276 332 268 318 254 310L204 330Z'
    g.append(f'<path d="{coat}" fill="{p["paper"]}"/>')
    g.append(P.hatch(coat, 62, 2.3, .95, 6, bbox=(118, 305, 292, 430)))
    g.append(P.hatch(coat, -34, 2.6, .8, -5, bbox=(118, 305, 292, 430)))
    # arms: the lit upper arm is hatched once, along its length
    arm = 'M128 352C160 340 222 336 264 338L270 364C230 364 170 370 132 384Z'
    g.append(f'<path d="{arm}" fill="{p["paper"]}"/>')
    g.append(P.hatch(arm, -8, 2.4, .85, 8, bbox=(124, 334, 274, 388)))
    g.append(P.hatch('M132 372C172 362 230 358 270 358L270 364C230 364 170 370 132 384Z', 70, 2.2, .8, bbox=(124, 352, 274, 388)))
    hand = 'M244 344C244 334 251 331 254 338C256 330 264 331 264 339C268 333 274 338 271 345L268 354L246 354Z'
    g.append(f'<path d="{hand}" fill="{p["paper"]}"/>')
    # waistcoat gap, collar, scarf
    g.append(f'<path d="M166 284L148 304L176 324L193 306Z" fill="{p["paper"]}"/><path d="M240 284L258 304L230 324L213 306Z" fill="{p["paper"]}"/>')
    g.append(f'<path d="M174 302C190 314 216 314 232 300L238 318C224 330 212 336 204 338C194 336 182 328 170 318Z" fill="{p["red"]}"/><path d="M196 332L190 354L204 346L218 354L212 332Z" fill="{p["red"]}"/>')
    g.append(P.hatch('M204 338C194 336 182 328 170 318L172 310C184 322 196 328 204 330C214 328 226 320 236 310L238 318C224 330 212 336 204 338Z', 40, 2.2, .7, bbox=(168, 300, 240, 340)))
    L = [(coat, 1.8), ('M168 312L150 338L176 350L196 332', 1.5), ('M240 312L258 338L232 350L212 332', 1.5),
         (arm, 1.7), ('M278 354C264 358 252 360 242 362', 1.5), ('M244 386C258 386 270 384 282 380', 1.5),
         (hand, 1.4), ('M254 338L254 348', .8), ('M264 339L263 348', .8),
         ('M166 284L148 304L176 324L193 306', 1.5), ('M240 284L258 304L230 324L213 306', 1.5),
         ('M174 302C190 314 216 314 232 300', 1.2), ('M170 318C182 328 194 336 204 338C212 336 224 330 238 318', 1.4), ('M196 332L190 354L204 346L218 354L212 332', 1.3),
         ('M172 410L168 450M193 414L187 450M215 414L220 450M236 410L239 450', 1.4),
         ('M122 412C120 420 122 428 128 432M288 412C290 420 288 428 282 432', 1.3)]
    g.append(P.lines(L))
    # head, large, in the manner of a portrait-charge
    h = []
    h.append(f'<path d="{FACE}" fill="{p["paper"]}"/>')
    h.append(P.hatch(HAIR, 24, 2.3, .8, 16, bbox=(96, 40, 340, 224)))
    h.append(P.hatch(HAIR, -52, 4.2, .6, bbox=(96, 40, 340, 224)))
    rng = random.Random(7)
    hs = a_hair_strokes(rng, 200, 160, 54, 54, 120, lo=36, hi=74)
    h.append(f'<g stroke="{ink_}">' + ''.join(f'<path d="{d}" stroke-width="{min(sw, 2.2) * .62:.2f}"/>' for d, sw in hs) + '</g>')
    # shadow side of the face, eye sockets, nose, under the lip
    h.append(P.hatch('M238 168C248 190 250 222 238 246C230 256 218 264 206 266C224 250 232 226 231 202C231 190 234 178 238 168Z', 58, 2.0, .65, 5, bbox=(200, 160, 260, 270)))
    h.append(P.hatch('M246 176C252 196 252 222 240 244C246 222 246 196 246 176Z', -40, 2.4, .6, bbox=(236, 170, 258, 250)))
    h.append(P.hatch('M160 182C170 176 186 178 193 190C184 187 170 187 162 192ZM212 188C218 178 232 174 242 178C240 184 238 188 236 190C228 186 220 188 214 192Z', 35, 1.7, .6, bbox=(155, 170, 246, 196)))
    h.append(P.hatch('M203 184C208 198 212 208 214 216C209 221 204 221 202 217C205 206 205 194 203 184Z', 66, 1.7, .6, bbox=(198, 180, 218, 224)))
    h.append(P.hatch('M186 240C198 247 210 247 220 239C216 252 192 252 186 240Z', 20, 1.7, .6, bbox=(184, 236, 222, 254)))
    h.append(P.hatch('M152 196C152 214 158 232 168 244C162 228 158 212 158 196Z', 70, 2.2, .55, bbox=(148, 190, 172, 248)))
    h.append(P.lines(FACE_LINES))
    h.append(f'<g fill="{ink_}">{BROWS}</g>')
    g.append('<g transform="translate(202 302) scale(1.3) translate(-202 -266)">' + ''.join(h) + '</g>')
    return P.head() + ''.join(s) + '<g filter="url(#bur)">' + ''.join(g) + '</g>'


# The Heiligenstadt scene, shared geometry (drawn in its own coordinates, placed per direction).
SC = dict(
    window='M318 338L528 338L528 618L318 618Z', frame='M306 326L540 326L540 630L306 630Z', sill='M306 630L296 644L550 644L540 630Z',
    hills='M318 520C370 496 430 508 470 500C500 494 520 500 528 498L528 618L318 618Z', field='M318 566C380 548 450 562 528 548L528 618L318 618Z',
    table='M222 652L566 648L596 700L196 706Z', apron='M196 706L596 700L594 724L198 730Z',
    coat='M150 596C150 560 200 548 236 552C276 550 318 566 322 606C330 660 326 720 318 770L150 774C140 720 144 650 150 596Z',
    arm='M300 600C330 604 356 622 372 648L352 668C334 650 316 640 296 640Z',
    tail='M160 770C150 810 150 846 160 872L210 872C206 836 210 800 222 772Z',
    hair='M186 558C170 520 180 468 222 456C266 438 310 468 308 512C312 542 298 562 270 568C240 576 204 574 186 558Z',
    scarf='M204 558C226 570 256 570 276 560L278 576C256 588 224 588 202 576Z',
    sheet1='M380 640L470 634L486 662L392 670Z', sheet2='M470 668L530 662L540 684L478 690Z',
    church='M360 520L360 476L372 440L384 476L384 520Z',
)


def scene_lines(k=1.0):
    L = [(SC['window'], 2.2), (SC['frame'], 1.4), ('M423 338L423 618', 1.8), ('M318 452L528 452', 1.8), ('M306 630L296 644L550 644L540 630', 1.4)]
    L += [('M360 520L360 476L372 440L384 476L384 520', 1.3), ('M372 440L372 428', 1.0), ('M368 432L376 432', .9), ('M366 492L378 492', .9),
          ('M384 506L410 506L416 520', 1.0), ('M340 522L348 510L360 510', 1.0),
          ('M318 520C370 496 430 508 470 500C500 494 520 500 528 498', 1.3), ('M318 566C380 548 450 562 528 548', 1.1),
          ('M452 474C456 470 460 470 463 474', .9), ('M468 464C472 460 476 460 479 464', .9)]
    L += [(SC['table'], 2.0), ('M196 706L198 730L594 724L596 700', 1.8), ('M236 730L230 900', 2.0), ('M250 730L246 900', 1.2),
          ('M566 726L574 900', 2.0), ('M552 726L558 900', 1.2),
          (SC['sheet1'], 1.3), ('M396 648L452 644', .8), ('M400 655L462 651', .8), ('M404 662L440 660', .8), (SC['sheet2'], 1.2),
          ('M500 640C500 632 520 632 520 640L522 652L498 652Z', 1.4), ('M510 632L510 626', 1.2),
          ('M546 660C546 654 566 654 566 660', 1.2), ('M552 656L552 610L560 610L560 656', 1.3), ('M556 610L556 602', 1.0)]
    L += [('M150 640L146 900', 2.2), ('M172 776L170 900', 1.8), ('M316 776L322 900', 2.0), ('M150 776L320 772', 2.0)]
    L += [('M150 596C150 560 200 548 236 552C276 550 318 566 322 606C330 660 326 720 318 770', 2.4), ('M150 596C142 650 142 720 150 774', 2.4),
          ('M300 600C330 604 356 622 372 648', 2.2), ('M296 640C316 640 334 650 352 668', 2.0),
          ('M352 668C360 664 368 656 372 648', 1.5), ('M366 650C374 646 382 648 386 654C382 660 372 664 362 662', 1.4),
          ('M380 652L412 610', 1.2), ('M398 630C398 618 406 606 416 600C418 612 412 624 404 632', 1.0),
          ('M160 770C150 810 150 846 160 872L210 872C206 836 210 800 222 772', 1.8),
          ('M204 558C226 570 256 570 276 560', 1.7), ('M202 576C224 588 256 588 278 576', 1.7), ('M196 548L188 566L208 582', 1.4), ('M284 548L292 564L274 582', 1.4)]
    return [(d, w * k) for d, w in L]


def b_hook():
    p = B_LIGHT
    P = Plate(12, p['ink'])
    ink_ = p['ink']
    bb = (120, 290, 540, 760)
    plate = 'M120 290L540 290L540 760L120 760Z'
    g = []
    g.append(f'<path d="{plate}" fill="{p["paper"]}"/>')
    # the room: one set of upright lines everywhere, a second set where the light does not reach
    g.append(P.hatch(plate + SC['frame'], 88, 2.7, .8, 3, bbox=bb, rule='evenodd'))
    g.append(P.hatch('M120 290L236 290C216 380 184 440 170 520C160 600 152 700 150 760L120 760Z', 28, 3.0, .75, 10, bbox=bb))
    g.append(P.hatch('M236 730L566 726L570 760L232 760Z', 20, 2.4, .8, bbox=(230, 720, 572, 762)))
    g.append(P.hatch('M236 730L566 726L570 760L232 760Z', -60, 2.6, .8, bbox=(230, 720, 572, 762)))
    # window: frame stays paper, the land outside in a few light lines
    g.append(f'<path d="{SC["frame"]}" fill="{p["paper"]}"/><path d="{SC["sill"]}" fill="{p["paper"]}"/>')
    g.append(P.hatch('M306 326L318 338L318 618L306 630ZM306 326L540 326L528 338L318 338Z', 45, 2.2, .6, bbox=(300, 320, 545, 635)))
    g.append(P.hatch(SC['hills'], 8, 3.4, .55, 10, bbox=(316, 490, 530, 620)))
    g.append(P.hatch(SC['field'], -24, 2.8, .55, bbox=(316, 540, 530, 620)))
    g.append(P.hatch('M318 338L528 338L528 420C470 400 400 410 318 392Z', 4, 5.5, .45, 6, bbox=(316, 336, 530, 424)))
    g.append(f'<path d="{SC["church"]}" fill="{p["paper"]}"/>')
    g.append(P.hatch(SC['church'], 80, 1.8, .55, bbox=(358, 438, 386, 522)))
    # table
    g.append(f'<path d="{SC["table"]}" fill="{p["paper"]}"/><path d="{SC["apron"]}" fill="{p["paper"]}"/>')
    g.append(P.hatch(SC['table'], 2, 3.6, .55, bbox=(194, 646, 598, 708)))
    g.append(P.hatch(SC['apron'], 84, 2.0, .8, bbox=(194, 698, 598, 732)))
    g.append(f'<path d="{SC["sheet1"]}" fill="#FBF6EA"/><path d="{SC["sheet2"]}" fill="#FBF6EA"/>')
    # the figure: the darkest thing in the room
    for k in ('coat', 'arm'):
        g.append(f'<path d="{SC[k]}" fill="{p["paper"]}"/>')
        g.append(P.hatch(SC[k], 64, 2.1, .95, 6, bbox=(140, 545, 376, 776)))
        g.append(P.hatch(SC[k], -30, 2.4, .85, -5, bbox=(140, 545, 376, 776)))
    g.append(P.hatch('M150 596C150 570 180 556 210 553C190 600 186 700 190 772L150 774C140 720 144 650 150 596Z', 0, 2.2, .8, bbox=(140, 545, 215, 776)))
    g.append(f'<path d="{SC["hair"]}" fill="{p["paper"]}"/>')
    g.append(P.hatch(SC['hair'], 30, 2.0, .9, 10, bbox=(172, 440, 314, 578)))
    g.append(P.hatch(SC['hair'], -50, 2.4, .8, bbox=(172, 440, 314, 578)))
    rng = random.Random(21)
    hs = a_hair_strokes(rng, 244, 510, 42, 42, 90, target=-28, lo=22, hi=44)
    g.append(f'<g stroke="{ink_}">' + ''.join(f'<path d="{d}" stroke-width="{min(sw, 2.2) * .6:.2f}"/>' for d, sw in hs) + '</g>')
    g.append(f'<path d="{SC["scarf"]}" fill="{p["red"]}"/>')
    g.append(P.lines(scene_lines(.8)))
    body = (f'<g transform="translate(36 290) scale(1.2571) translate(-120 -290)"><clipPath id="pl"><path d="{plate}"/></clipPath>'
            f'<g clip-path="url(#pl)" filter="url(#bur)">' + ''.join(g) + '</g>'
            f'<path d="{plate}" stroke="{ink_}" stroke-width="1.4"/><path d="M114 284L546 284L546 766L114 766Z" stroke="{ink_}" stroke-width=".5"/></g>')
    return P.head() + body


def build_b():
    write('b-mascot.svg', 400, 480, b_mascot(B_LIGHT))
    write('b-mascot-dark.svg', 400, 480, b_mascot(B_LIGHT, medallion=True))
    write('b-hook.svg', 600, 900, b_hook(), bg=B_LIGHT['paper'])


# ───────────────────────── Direction C: flat modern line ─────────────────────────

C_LIGHT = dict(line='#1E1B17', hair='#4A4038', skin='#EBCFB2', coat='#6B4A2B', red='#B4382A', sand='#D4AE84', paper='#FFFFFF', lapel='#D4AE84')
C_DARK = dict(line='#F0EBE3', hair='#5E5248', skin='#EBCFB2', coat='#8A6442', red='#D2543F', sand='#D4AE84', paper='#F0EBE3', lapel='#D4AE84')


def c_mascot(p):
    ln = p['line']
    w = 3.5
    s = [f'<g stroke="{ln}" stroke-width="{w}">']
    # coat: one calm shape, shoulders sloping
    s.append(f'<path d="M96 480C96 396 104 338 148 312L204 296L260 312C296 338 304 396 304 480Z" fill="{p["coat"]}"/>')
    # lapels, as two folded triangles
    s.append(f'<path d="M160 308L132 352L178 372L204 340Z" fill="{p["coat"]}"/><path d="M248 308L276 352L230 372L204 340Z" fill="{p["coat"]}"/>')
    # quill behind the arm
    s.append(f'<path d="M286 404L336 262" /><path d="M306 336C296 304 312 270 342 250C350 284 338 316 318 344Z" fill="{p["paper"]}"/><path d="M312 340L336 268" stroke-width="2"/>')
    # crossed arms: one band and the cuff of the other
    s.append(f'<path d="M92 396C140 376 220 368 286 372C300 374 302 398 288 402C220 406 150 420 104 444Z" fill="{p["coat"]}"/>')
    s.append(f'<path d="M234 418C262 420 292 418 310 412" /><path d="M110 408C116 416 118 424 116 432" stroke-width="2"/>')
    s.append(f'<rect x="254" y="356" width="40" height="34" rx="12" fill="{p["skin"]}"/><path d="M267 358V374M280 358V374" stroke-width="2"/>')
    # collar and scarf
    s.append(f'<path d="M162 250L144 280L180 310L198 284Z" fill="{p["paper"]}"/><path d="M246 250L264 280L228 310L210 284Z" fill="{p["paper"]}"/>')
    s.append(f'<path d="M168 280C188 296 220 296 240 280L246 304C230 322 216 330 204 332C192 330 178 322 162 304Z" fill="{p["red"]}"/>')
    s.append(f'<path d="M192 326L182 362L204 350L226 362L216 326Z" fill="{p["red"]}"/><circle cx="204" cy="322" r="12" fill="{p["red"]}"/>')
    # head (a little too large for the body, as in every good caricature)
    s.append('<g transform="translate(203 276) scale(1.14) translate(-203 -272)">')
    s.append(f'<path d="M132 232C104 220 94 184 108 158C90 132 104 96 134 90C142 58 184 44 212 60C238 38 286 46 296 78C330 76 350 110 332 136C352 160 340 196 312 204C306 224 288 236 270 232L262 160L142 160Z" fill="{p["hair"]}"/>')
    s.append(f'<path d="M142 168C142 150 156 140 174 144C184 132 204 130 214 142C232 134 262 144 262 168L262 206C262 244 236 272 202 272C168 272 142 244 142 206Z" fill="{p["skin"]}"/>')
    s.append('</g></g>')
    s.append('<g transform="translate(203 276) scale(1.14) translate(-203 -272)">')
    # three locks, the only inner detail of the hair
    s.append(f'<g stroke="{p["sand"]}" stroke-width="3"><path d="M150 112C176 92 214 88 244 98"/><path d="M178 78C210 68 250 74 276 96"/><path d="M256 122C280 118 304 128 316 150"/></g>')
    # features: two bars for brows, one raised; eyes glance sideways under flat lids
    ln = C_LIGHT['line']
    s.append(f'<g stroke="{ln}"><path d="M154 188L194 200" stroke-width="9"/><path d="M212 196L252 172" stroke-width="9"/>'
             f'<path d="M203 198V228H216" stroke-width="{w}"/><path d="M180 250H218C224 250 229 246 231 240" stroke-width="{w}"/>'
             f'<path d="M168 210H192M222 204H246" stroke-width="2.6"/></g>')
    s.append(f'<g fill="{ln}"><path d="M178 210H190C190 220 178 220 178 210Z"/><path d="M233 204H245C245 214 233 214 233 204Z"/></g>')
    s.append('</g>')
    return ''.join(s)


def c_hook():
    p = C_LIGHT
    ln, w = p['line'], 3.2
    g = [f'<g stroke="{ln}" stroke-width="{w}">']
    g.append(f'<path d="{SC["frame"]}" fill="#F5F2EC"/><path d="{SC["window"]}" fill="#FFFFFF"/>')
    g.append(f'<path d="{SC["hills"]}" fill="{p["sand"]}"/><path d="{SC["field"]}" fill="#BF9A6C"/>')
    g.append(f'<path d="{SC["church"]}" fill="{p["coat"]}"/><path d="M372 440V426M367 431H377" stroke-width="2"/>')
    g.append(f'<circle cx="480" cy="398" r="20" fill="#F1DDBB" stroke="none"/>')
    g.append(f'<path d="M423 338V618M318 452H528"/><path d="{SC["sill"]}" fill="#F5F2EC"/>')
    g.append(f'<path d="M236 728L228 900M566 724L574 900M150 640L146 900M316 776L322 900M150 776H320"/>')
    g.append(f'<path d="{SC["tail"]}" fill="{p["coat"]}"/><path d="{SC["coat"]}" fill="{p["coat"]}"/>')
    g.append(f'<path d="{SC["table"]}" fill="#BF9A6C"/><path d="{SC["apron"]}" fill="{p["coat"]}"/>')
    g.append(f'<path d="{SC["sheet1"]}" fill="#FFFFFF"/><path d="{SC["sheet2"]}" fill="#FFFFFF"/><path d="M398 650L456 646M402 658L446 655" stroke-width="1.6"/>')
    g.append(f'<path d="M498 652L500 636H520L522 652Z" fill="{p["line"]}"/><path d="M552 656V610H560V656Z" fill="#FFFFFF"/>')
    g.append(f'<path d="{SC["arm"]}" fill="{p["coat"]}"/><path d="M362 662C356 654 366 644 378 646C388 648 388 658 380 662Z" fill="{p["skin"]}"/><path d="M380 652L412 606" stroke-width="2.2"/>')
    g.append(f'<path d="{SC["scarf"]}" fill="{p["red"]}"/>')
    g.append(f'<path d="M190 556C166 540 164 502 184 486C176 456 206 436 232 446C252 428 292 438 298 466C322 476 326 512 306 528C312 548 294 566 274 562C250 574 212 572 190 556Z" fill="{p["hair"]}"/>')
    g.append('</g>')
    g.append(f'<g stroke="{p["sand"]}" stroke-width="2.6"><path d="M206 480C226 466 258 466 278 480"/><path d="M196 516C220 502 268 502 292 514"/></g>')
    return (f'<rect width="600" height="900" fill="#E7D7BC"/><path d="M0 760H600V900H0Z" fill="#D4BE9C"/>'
            '<g transform="translate(330 300) scale(1.42) translate(-330 -326)">' + ''.join(g) + '</g>')


def build_c():
    write('c-mascot.svg', 400, 480, c_mascot(C_LIGHT))
    write('c-mascot-dark.svg', 400, 480, c_mascot(C_DARK))
    write('c-hook.svg', 600, 900, c_hook())



if __name__ == '__main__':
    build_a()
    build_b()
    build_c()
