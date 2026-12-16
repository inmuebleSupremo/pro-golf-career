# Bounded population-size findings — candidate only

The production defaults remain **640 AI golfers, 16% Pro allocation and fields capped at 120**. No saved populations or allocation policy were changed.

## Source-derived structure and calculations

`World.bootstrap()` seeds the strongest golfers into `TourConstants.targetSize(PRO, population)`. `TourSystem.reviewSeasonEnd()` independently recalculates that target from membership size every year. `World.seasonalTransitionBody()` reviews tours before retirements, removes retirees and replaces them one-for-one on Development. A smaller birth cohort does not automatically protect the previous Pro target.

The following is AI-only initial arithmetic, before the separately admitted human and availability effects:

| Candidate | Pro | Development | Nominal ordinary Pro field | Pro cut target before ties | Development field / roster | Outside one full Development field |
|---|---:|---:|---:|---:|---:|---:|
| 640, current policy | 102 | 538 | 102 | 46 | 22.3% | 418 |
| 480, current policy | 77 | 403 | 77 | 35 | 29.8% | 283 |
| **480, retained Pro candidate** | **102** | **378** | **102** | **46** | **31.7%** | **258** |
| 400, retained Pro comparison | 102 | 298 | 102 | 46 | 40.3% | 178 |

These are field capacity calculations, not measured season participation. An entered human can displace an AI; injuries also affect actual fields. No rotation guarantees a start to the remaining golfers. Zero/low-event career counts cannot be established from these calculations.

## Executed membership-only check

`PopulationAllocationStudyTest` registered synthetic memberships and invoked four very cheap ledger reviews, with no golf, scoring or performance benchmark:

| Initial setting | Initial → review 1 → review 2 → review 3 → review 4 |
|---|---|
| 640 / 102 Pro | 102 → 102 → 102 → 102 → 102 |
| 480 / 102 Pro, current target rule | 102 → 92 → 82 → 77 → 77 |
| 400 / 102 Pro, current target rule | 102 → 92 → 82 → 72 → 64 |

The current review sheds ten cards even while above target, then refrains from filling surplus membership. A bootstrap-only override therefore does not hold. Human membership also participates in rounding: 641 members target 103 cards under the current rule. “Approximately 102” needs consistent human accounting in a future policy.

## Recommendation

**480 / approximately 102 Pro / approximately 378 Development is the preferred next candidate.** It preserves the nominal upper-tour field, cut/pay structure and roughly 10% annual relegation turnover while removing 160 Development roster places. The reservoir still comfortably exceeds a full 120-player field. No additional tournament concurrency requires 640: tours draw separate memberships, majors are cross-tour, and a golfer cannot play twice in one week.

A future implementation must pin a Pro-card target/policy per world and use it at both bootstrap and every seasonal review. Do not globally change 0.16 to 0.2125: that would also change existing 640 worlds. Preserve all existing career configurations, populations, replacement counters and policy meanings. Retirements would still thin Pro after review and be refilled in the next review, as today; replacement rookies still join Development.

The 400 retained-Pro comparison is technically plausible but has a thinner development reservoir and a larger change to talent selection. Prefer 480 first. Keeping 102 strongest golfers out of 480 selects 21.25% of the starting cohort instead of 15.94% out of 640. Thus identical field counts do not guarantee identical field quality, ranking strength or individual outcomes. Ranking/eligibility/scoring rules need not change, but populations and field-index-based random coordinates will differ.

Majors can retain their 120 cap, including at least roughly 18 Development entrants when 102 Pro members fill available major places. Actual composition follows existing ranking and availability rules, not a nationality/tour quota. Development entry remains merit/points-led; reducing the reservoir improves the fraction offered places but does not itself solve persistent participation concentration.

All retained-Pro options have the same nominal event-entry workload (20 Development events × 120 plus 16 non-major Pro events × 102 plus 4 majors × 120 = 4,512 entries before availability). Therefore do not promise a 25% tournament simulation speedup. Weekly management, snapshots and future retained identity accumulation can be smaller; these savings were not benchmarked. Retired golfers and sporting archives remain retained.

The smallest useful subsequent empirical check is an owner-approved bounded participation/field-strength census and one seasonal transition under an approved pinned-card candidate. No extensive multi-season simulation was run. No population or tour-policy change is part of this branch.

Sources: [TourConstants](../../backend/src/main/java/com/progolf/sim/tour/TourConstants.java), [review](../../backend/src/main/java/com/progolf/sim/tour/TourSystem.java), [world](../../backend/src/main/java/com/progolf/sim/world/World.java), [original rationale](../../openspec/changes/archive/2026-07-11-add-world-scale/design.md). The historic four-tier rationale and timing are not current performance evidence.
