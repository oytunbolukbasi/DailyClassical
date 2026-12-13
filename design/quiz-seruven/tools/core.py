"""Round 2 artboard generator for design/quiz-seruven (shared helpers).

  python3 tools/build.py            writes every .dc.html + canvas.json, and local previews for screenshots
  node tools/shot.mjs               screenshots the previews (headless Chrome)

Asset references are written as @@assets/...@@ and resolved to /_blob/<id> for the canvas
(tools/blobs.json) or to a file:// path for the local preview.
"""
import json, os, re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PREVIEW = os.environ.get('DC_PREVIEW', '/tmp/dc-preview')
BLOBS = json.load(open(os.path.join(ROOT, 'tools', 'blobs.json'))) if os.path.exists(os.path.join(ROOT, 'tools', 'blobs.json')) else {}

BOARDS = []   # (file, title, w, h, html, radius, lang)


def A(path):
    return '@@' + path + '@@'


FONTS = ('@font-face{font-family:Literata;font-weight:400;src:url(' + A('assets/f/Literata-Regular.ttf') + ')}\n'
         '@font-face{font-family:Literata;font-weight:400;font-style:italic;src:url(' + A('assets/f/Literata-Italic.ttf') + ')}\n'
         '@font-face{font-family:Literata;font-weight:500;src:url(' + A('assets/f/Literata-Medium.ttf') + ')}\n'
         '@font-face{font-family:Literata;font-weight:600;src:url(' + A('assets/f/Literata-SemiBold.ttf') + ')}\n'
         '.i-chev{-webkit-mask-image:url(' + A('assets/i/chevron-forward-small.svg') + ');mask-image:url(' + A('assets/i/chevron-forward-small.svg') + ')}\n'
         '.i-lock{-webkit-mask-image:url(' + A('assets/i/lock.svg') + ');mask-image:url(' + A('assets/i/lock.svg') + ')}\n'
         '.i-search{-webkit-mask-image:url(' + A('assets/i/search.svg') + ');mask-image:url(' + A('assets/i/search.svg') + ')}\n'
         '.i-today{-webkit-mask-image:url(' + A('assets/i/tab-today.svg') + ');mask-image:url(' + A('assets/i/tab-today.svg') + ')}')

TEMPLATE = '''<!doctype html>
<html lang="__LANG__">
<head>
<meta charset="utf-8">
<title>__TITLE__</title>
<script src="./support.js"></script>
<link rel="stylesheet" href="./dc.css">
</head>
<body>
<x-dc>
<helmet>
<style>
body{margin:0}
__FONTS__
</style>
</helmet>
__BODY__
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{"$preview":{"width":__W__,"height":__H__}}'>
class Component extends DCLogic {
renderVals() { return {}; }
}
</script>
</body>
</html>
'''


def board(file, title, w, h, html, radius=None, lang='tr'):
    BOARDS.append((file, title, w, h, html, radius, lang))


def pair(stem, title, fn, w=402, h=874, radius=48, lang='tr'):
    """One screen in light and dark."""
    board(stem + '-light.dc.html', title + ' · ışık', w, h, fn(False), radius, lang)
    board(stem + '-dark.dc.html', title + ' · karanlık', w, h, fn(True), radius, lang)


# ── icons: the app's 24 pt outline set (1.75 stroke, round caps), inline so they take the text colour ──
_I = {
    'close': ('<path d="M6 6l12 12M18 6L6 18"/>', 2.2),
    'check': ('<path d="M5 12.5l4.5 4.5L19 7"/>', 2),
    'share': ('<path d="M12 3v12M8 7l4-4 4 4M5 12v7a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-7"/>', 1.75),
    'back': ('<path d="M14 5l-7 7 7 7"/>', 1.75),
    'fwd': ('<path d="M10 5l7 7-7 7"/>', 1.75),
    'lock': ('<rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/>', 1.75),
    'reminder': ('<path d="M6 16V11a6 6 0 0 1 12 0v5l1.5 2h-15zM10 20a2 2 0 0 0 4 0"/>', 1.75),
    # new for 1.7
    'note': ('<ellipse cx="9" cy="17" rx="3.4" ry="2.6" transform="rotate(-20 9 17)"/><path d="M12.2 16V4.5c2.6.9 4.6 2.6 4.8 5.6"/>', 1.75),
    'note-fill': ('<ellipse cx="9" cy="17" rx="3.4" ry="2.6" transform="rotate(-20 9 17)" fill="currentColor"/><path d="M12.2 16V4.5c2.6.9 4.6 2.6 4.8 5.6"/>', 1.75),
    'drag': ('<path d="M5 9h14M5 15h14"/>', 1.75),
    'up': ('<path d="M6 14.5l6-6 6 6"/>', 1.75),
    'down': ('<path d="M6 9.5l6 6 6-6"/>', 1.75),
    'stats': ('<path d="M5 20v-8M12 20V5M19 20v-5"/>', 1.75),
    'metronome': ('<path d="M9.8 4h4.4L17 20H7zM7.9 15h8.2M12 15l4.5-8.5"/>', 1.75),
    'archive': ('<rect x="4" y="5" width="16" height="4" rx="1"/><path d="M6 9v9a1 1 0 0 0 1 1h10a1 1 0 0 0 1-1V9M10 13h4"/>', 1.75),
    'freeze': ('<path d="M12 3v18M4.2 7.5l15.6 9M19.8 7.5l-15.6 9M9.5 4.5L12 7l2.5-2.5M9.5 19.5L12 17l2.5 2.5"/>', 1.75),
    'doc': ('<path d="M7 3h7l4 4v13a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1zM14 3v4h4M9 12h6M9 16h4"/>', 1.75),
    'myth': ('<path d="M7.5 18a4 4 0 0 1-.6-7.96A5.5 5.5 0 0 1 17.4 9.6 4.2 4.2 0 0 1 17 18zM9 21h1M13 21h2"/>', 1.75),
    'half': ('<ellipse cx="9" cy="17" rx="3.4" ry="2.6" transform="rotate(-20 9 17)"/><path d="M12.2 16V4.5"/>', 2.1),
    'quill': ('<path d="M5 20c1-6 4-12 14-16-1 7-4 11-10 12M5 20l5-6"/>', 1.75),
}


def ic(name, cls='', label=None):
    p, sw = _I[name]
    a = f'role="img" aria-label="{label}"' if label else 'aria-hidden="true"'
    return (f'<svg class="ico {cls}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="{sw}" '
            f'stroke-linecap="round" stroke-linejoin="round" {a}>{p}</svg>')


def notes(pattern, cls='s20', gap=10):
    """Score glyph, five notes. 1 = filled note (correct, first guess), h = half note (portrait found on guess 2 or 3; still correct),
    0 = dim outline note (missed). Never colour alone: the shapes differ too."""
    n = sum(c in '1h' for c in pattern)
    g = {'1': ic('note-fill', cls), 'h': ic('half', cls), '0': f'<span class="off">{ic("note", cls)}</span>'}
    return (f'<span class="notes" style="gap: {gap}px" role="img" aria-label="{n} / 5">' + ''.join(g[c] for c in pattern) + '</span>')


# ── Revision 3: approved Higgsfield images (web copies in assets/ill/hf) ──
POSE = {k: A(f'assets/ill/hf/mascot-{k}.png') for k in ('M1', 'M2', 'M3', 'M4', 'M5', 'M6', 'S1', 'S2', 'S3')}
SCENE = {k: A(f'assets/ill/hf/scene-{k}.jpg') for k in 'ABCD'}
# medallion fit per pose: (image width / medallion diameter, top offset / diameter)
MFIT = {'M1': (.84, .08), 'M2': (.84, .08), 'M3': (.84, .08), 'M4': (.84, .08), 'M5': (.70, .14), 'M6': (.86, .0), 'S1': (.80, .12), 'S2': (.80, .09), 'S3': (.80, .09)}
# head crop for the small round heads: (image width %, left %, top %)
HFIT = {'M1': (150, -26, -6), 'M2': (150, -27, -7), 'M3': (150, -26, -7), 'M4': (150, -27, -6), 'S1': (175, -40, -25)}


def mas(pose, dark, w, over='', style=''):
    """Mascot in the paper medallion (#E6DCC8, 1.5 px rim #6B5443 at 40%) of diameter w, multiply inside.
    Revision 4: the same medallion in light and dark (owner: white on white looked too raw). Ink lines are never inverted."""
    img = f'<img src="{POSE[pose]}" alt="">'
    f, dy = MFIT[pose]
    iw = round(w * f)
    return (f'<span class="med" style="width: {w}px; height: {w}px; {style}" aria-hidden="true">'
            f'<span class="mas" style="position: absolute; width: {iw}px; left: {(w - iw) // 2}px; top: {round(w * dy)}px">{img}{over}</span></span>')


def mh(dark, cls='', pose='M2'):
    w, l, t = HFIT[pose]
    return f'<span class="mhd {cls}" aria-hidden="true"><img src="{POSE[pose]}" alt="" style="width: {w}%; left: {l}%; top: {t}%"></span>'


def scene(key, bw, bh, zoom=1.0, cx=.5, cy=.6, alt=''):
    """Crop of a 9:16 scene for a bw × bh box (the box needs position: relative and overflow: hidden)."""
    w = bw * zoom
    h = w * 16 / 9
    left = min(0, max(bw - w, bw / 2 - cx * w))
    top = min(0, max(bh - h, bh / 2 - cy * h))
    return f'<img src="{SCENE[key]}" alt="{alt}" style="position: absolute; width: {w:.0f}px; left: {left:.0f}px; top: {top:.0f}px; display: block">'


def phone(body, dark, style='', cls=''):
    return f'<div class="dc phone{" dark" if dark else ""} {cls}" style="{style}">\n{body}\n</div>'


def qnav(step, total=5, close_label='Kapat', back=False):
    seg = ''.join(f'<i class="{"done" if i < step - 1 else "now" if i == step - 1 else ""}"></i>' for i in range(total)) if step else ''
    prog = f'<div class="qprog" role="img" aria-label="{step} / {total}">{seg}</div>' if step else '<span></span>'
    return (f'<div class="qnav"><button class="navc glass" aria-label="{close_label}">{ic("back" if back else "close", "s20")}</button>'
            f'{prog}<span style="width: 44px"></span></div>')


def resolve(html, mode):
    def rep(m):
        p = m.group(1)
        if mode == 'dc':
            if p not in BLOBS:
                MISSING.add(p)
                return '/_blob/MISSING'
            return BLOBS[p]
        return 'file://' + os.path.join(ROOT, p)
    return re.sub(r'@@([^@]+)@@', rep, html)


MISSING = set()


def write_all(canvas):
    os.makedirs(PREVIEW, exist_ok=True)
    jobs = []
    for file, title, w, h, html, radius, lang in BOARDS:
        doc = (TEMPLATE.replace('__LANG__', lang).replace('__TITLE__', title).replace('__FONTS__', FONTS)
               .replace('__W__', str(w)).replace('__H__', str(h)).replace('__BODY__', html))
        with open(os.path.join(ROOT, file), 'w') as f:
            f.write(resolve(doc, 'dc'))
        pv = resolve(doc, 'preview').replace('./dc.css', 'file://' + os.path.join(ROOT, 'dc.css')).replace('<script src="./support.js"></script>', '')
        with open(os.path.join(PREVIEW, file.replace('.dc.html', '.html')), 'w') as f:
            f.write(pv)
        jobs.append(dict(file=file.replace('.dc.html', ''), w=w, h=h))
    json.dump(jobs, open(os.path.join(PREVIEW, 'jobs.json'), 'w'))
    json.dump(canvas, open(os.path.join(ROOT, 'canvas.json'), 'w'), ensure_ascii=False, indent=1)
    if MISSING:
        print('MISSING BLOBS:', sorted(MISSING))
    print(len(BOARDS), 'boards')
ICONS = _I
