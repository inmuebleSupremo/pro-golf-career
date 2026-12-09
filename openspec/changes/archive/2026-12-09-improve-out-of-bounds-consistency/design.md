# Design

## Authoritative projection

The full-hole camera receives effective `PlayingHole.geometry`. The optional `Course limits` overlay projects each supplied boundary vertex with the same camera projector used by terrain, ball and aim. A viewBox-sized even-odd exterior path applies a neutral, translucent tint and sparse diagonal hatching outside the polygon only. The polygon edge defines the limit without stakes or a separate contour. The overlay never changes gameplay geometry or aim inversion and never intercepts pointers.

The full-hole renderer paints the analytical layer over terrain, vegetation and lighting but beneath aim, shot and ball markers. Around the Green and dedicated putting renderers never paint the overlay. Ordinary play retains the pre-OBS-05 environment (including any older terrain treatment). The accepted OOB contact marker remains above the analytical layer when Course limits is active in Full Hole, and remains available in closer views.

## Control and lifecycle

`Course limits` uses the existing dock's compact secondary-button pattern and `aria-pressed` convention. It is offered only when the existing `selectPlayableView` classification is `full-hole`, off by default. Submission or simulation start, a hole change, and a transition to a closer view dismiss it; returning to Full Hole does not reactivate it. Leaving play unmounts the state. The original Read green control and compact short-game dock row remain in closer views, with no Course limits placeholder. Aim and club controls remain usable while inspecting Course limits. No saved preference or automatic penalty-triggered activation is added.

## Previous contact lifecycle

The settled `Outcome.settlement.contact` is the marker authority. The play sequence retains the last outcome after playback. On the next submission or simulation start the marker hides immediately; replacement outcomes, hole transitions and jumps clear it through existing sequence state. Each camera renders it only if the projected contact lies within its SVG viewBox. A missing settlement contact produces no marker.

## Sporting text

`Situation.strokesThisHole + 1` is the next sporting stroke; `shotNumber` remains the internal physical-shot index. OOB result text keys off settlement contact surface and uses authoritative penalty, carry and restored lie. Expanded details present previous contact separately from current legal ball and current situation. Ordinary results keep their existing language.

## Compatibility and verification

No API or snapshot fields change. A loaded career can inspect the boundary from its supplied effective geometry in Full Hole and subsequent outcomes from existing result fields. Focused rendering and presentational tests cover default absence, full-hole activation, exterior-only masking, camera projection, dismissal on closer-view transition, Read green preservation, marker placement, penalty numbering, repeated/non-tee replay text, and ordinary-result preservation. Backend settlement remains governed by existing tests and specifications.
