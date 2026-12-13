"""Build final Higgsfield prompts for Serüven hooks from hooks/hooks.json into hooks/batch-N.json."""
import json, os, sys, urllib.parse
sys.path.insert(0, os.path.dirname(__file__))
import prompts as P
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
H = json.load(open(os.path.join(ROOT, 'hooks', 'hooks.json')))
DONE = {'beethoven-A': 'pilot/A-nano_banana_3-1.png', 'beethoven-B': 'pilot/B-nano_banana_3-1.png',
        'beethoven-C': 'pilot/C2-nano_banana_3-1.png', 'myth-D': 'pilot/D-nano_banana_3-1.png'}
def fp(url):
    if 'File:' not in url: return url
    name = url.split('File:', 1)[1]
    return 'https://commons.wikimedia.org/wiki/Special:FilePath/' + name + '?width=1600'
out = []
for h in H:
    if h['id'] in DONE: continue
    text = (P.style_for(h['period']) + '\n\n' + h['scene'].strip() + '\nRED: the only red is ' + h['red'] + '.\n\n'
            + P.FRAME + '\n\nAVOID: ' + P.neg_for(int(h['year'])))
    out.append(dict(id=h['id'], prompt=text, refs=[fp(r['commons']) for r in h.get('refs', [])][:2]))
N = 20
os.makedirs(os.path.join(ROOT, 'hooks'), exist_ok=True)
for i in range(0, len(out), N):
    json.dump(out[i:i+N], open(os.path.join(ROOT, 'hooks', f'batch-{i//N+1}.json'), 'w'), ensure_ascii=False, indent=1)
json.dump(DONE, open(os.path.join(ROOT, 'hooks', 'done-pilot.json'), 'w'), indent=1)
print(len(out), 'prompts in', (len(out)+N-1)//N, 'batches')
