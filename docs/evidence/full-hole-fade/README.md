# Full Hole peripheral fade comparison (initial 0.68 intensity)

These captures document the earlier 0.68 maximum-opacity version. Subsequent owner reviews narrowed the clear central window to 16% and added outer-third darkness, bringing maximum opacity to 0.93 while retaining the smooth curve. The images below are historical evidence of the curve refinement, not captures of the current intensity or central width.

These are headless Chrome screenshots of the existing deterministic `Hole2d` fixtures, not a live authenticated tournament page. Each pair uses identical canonical geometry, camera state and viewport. The baseline SVG was reconstructed from the pre-task `StageSideFocusGradient` stops (`0/.24/.30/.35/.40`, opacities `.92/.92/.82/.34/0`, mirrored); the updated SVG was emitted by the focused renderer test. The two SVGs in every pair were byte-identical outside that gradient. No Docker container was started for these captures.

| Fixture | 1600 × 900 original baseline | 1600 × 900 initial 0.68 revision |
| --- | --- | --- |
| Parkland | [before](parkland-baseline.png) | [after](parkland-updated.png) |
| Coastal Links | [before](coastal-links-baseline.png) | [after](coastal-links-updated.png) |
| Heathland | [before](heathland-baseline.png) | [after](heathland-updated.png) |
| Desert | [before](desert-baseline.png) | [after](desert-updated.png) |

| Fixture | 390 × 844 original baseline | 390 × 844 initial 0.68 revision |
| --- | --- | --- |
| Parkland | [before](parkland-mobile-baseline.png) | [after](parkland-mobile-updated.png) |
| Coastal Links | [before](coastal-links-mobile-baseline.png) | [after](coastal-links-mobile-updated.png) |

Within these historical image pairs, the middle 20% of all four desktop captures has zero pixel difference. Mobile sample pixels on the green, fairway and tee-side playable area also match in parkland and coastal links. Mean grayscale brightness in the leftmost 10% rose from `0.0314` to `0.1317` (parkland), `0.0790` to `0.1300` (coastal links), `0.1013` to `0.2040` (heathland) and `0.1281` to `0.2452` (desert), on a `0` to `1` scale. These measurements describe the initial 0.68 revision only; the final owner-accepted 0.93 fade and 16% clear window are not shown here.
