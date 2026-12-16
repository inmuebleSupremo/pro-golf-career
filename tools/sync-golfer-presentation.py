"""Generate/check UI presentation metadata from the authoritative identity catalogue. No network."""
from pathlib import Path
import json, sys
root = Path(__file__).resolve().parents[1]
source = json.loads((root / 'backend/src/main/resources/identities/catalogue.json').read_text(encoding='utf-8'))
output = root / 'frontend/src/lib/golfer-nationalities.json'
data = {'revision': source['revision'], 'nationalities': [{k: v for k, v in n.items() if k in ['id', 'label', 'flag', 'humanAvailable']} for n in source['nationalities']], 'aliases': {'DEU': 'GER'}, 'availableFlags': sorted(p.stem for p in (root / 'frontend/public/flags').glob('*.svg'))}
if '--check' in sys.argv:
    if json.loads(output.read_text(encoding='utf-8')) != data:
        raise SystemExit('Presentation metadata drift: run python tools/sync-golfer-presentation.py')
    print('Nationality presentation metadata matches the authoritative catalogue and local assets.')
else:
    output.write_text(json.dumps(data, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
