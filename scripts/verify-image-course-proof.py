"""Verify bundled Gate A provenance without the Visual Lab or network."""
from pathlib import Path
import hashlib,json,struct
ROOT=Path(__file__).resolve().parents[1]
RESOURCE=ROOT/'backend/src/main/resources/fixtures/image-course-proof'
def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
manifest=json.loads((RESOURCE/'provenance.json').read_text(encoding='utf-8'))
package=json.loads((RESOURCE/'hole-package.json').read_text(encoding='utf-8'))
assert sha(RESOURCE/'hole-package.json')==manifest['packageSha256']
assert manifest['sourceCommit']=='3511e8a'
assert package['geometry']['tee']=={'x':0,'y':0} and package['geometry']['cup']=={'x':0,'y':572}
assert len(package['geometry']['regions'])==205
assert package['physicalGreen']['columns']==49 and package['physicalGreen']['rows']==45
frontend=json.loads((ROOT/'frontend/src/lib/play/image-course-artwork.json').read_text(encoding='utf-8'))
for asset in manifest['assets']:
    path=ROOT/'frontend/public'/asset['url'].lstrip('/');data=path.read_bytes()
    assert data[:8]==b'\x89PNG\r\n\x1a\n'
    assert sha(path)==asset['sha256']
    assert list(struct.unpack('>II',data[16:24]))==asset['dimensions']
    view=frontend['views'][asset['id']]
    assert view['url']==asset['url'] and [view['width'],view['height']]==asset['dimensions']
    assert view['cropOrigin']==asset['cropRectXYXY'][:2]
assert frontend['teePixel']==[703,1090] and frontend['cupPixel']==[711,152]
print('PASS: accepted Gate A package, source checkpoint, 205 regions, physical recipe, three exact PNG hashes/dimensions and frontend registration metadata.')
