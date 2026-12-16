# Golfer identity E2E corrections — GI-01 and GI-02

**Final owner acceptance: GI-01 and GI-02 browser rechecks both passed. The complete workstream is accepted at the agreed verification scope.** Existing naming approval and the owner's completed E2E evidence are retained. This is a scoped acceptance correction, not a new identity assessment.

## Owner E2E evidence and dispositions

The owner reports satisfactory names/flags; profile access from world rankings, live leaderboards, between-round standings and final standings; dismissal without gameplay disruption; current and historical tournament results; historical Calendar navigation; News profile interaction; expanded human nationality choices; confirmation-screen flags; save/reload; stable names/nationalities/hometowns; and normal career continuation. These are owner-reported passes, not independent browser testing by Codex. None needs general repetition.

- Hall of Fame browser access is deferred until relevant eligibility; no defect was observed. Retained implementation/automated evidence remains.
- Comparing the same golfer in Rankings and Rivals was impractical at the current player ranking. No extra progression is required solely for that comparison.
- Real legacy-career migration browser acceptance remains owner-waived; implemented compatibility and previous automated migration verification are retained.
- Preserve the current E2E careers. The earlier clean-slate decision is historical; no further deletion, backup or restore exercise is part of these corrections.

## GI-01 — verified meanings and correction

**World ranking** is global ordering by the sum of decayed tournament ranking awards at the current ranking clock. Awards reflect event tier/prestige, finishing position and field strength. They retain full value for 91 days, then decline to zero at 730 days. Thus earlier-season results can maintain world #1 after a season transition. Sources: [WorldRanking](../../backend/src/main/java/com/progolf/sim/ranking/WorldRanking.java), lines 62–85, 102–113 and 128 onward; [constants](../../backend/src/main/java/com/progolf/sim/ranking/RankingConstants.java), lines 45–47.

**Tour standing** previously exposed the index in the current tour's sorted season-points ledger. Points are accumulated from completed non-withdrawn tournament finishes, using max(0, 100 − 2 × (position − 1)); this is a single seasonal ledger viewed among current tour members, not a world ranking, earnings ranking or previous-season table. Points reset at season-end review. Equal totals are ordered lexicographically by permanent golfer ID, including all zero-point members at season start. It is not membership insertion order. Sources: [SeasonStandings](../../backend/src/main/java/com/progolf/sim/tour/SeasonStandings.java), lines 18–35 and 53–57; [TourSystem](../../backend/src/main/java/com/progolf/sim/tour/TourSystem.java), lines 126–142 and 230–231; [World](../../backend/src/main/java/com/progolf/sim/world/World.java), lines 1387–1388 and the profile read getters.

Consequently, a world #1 / tour #78 combination is consistent with the start-of-season zero/equal-points ordering. Career victories, majors and tournament earnings do not determine that seasonal ordering. The specific Christiaan Nel save was not opened or replayed; source inspection and isolated Season-2 fixtures establish the mechanism, rather than claiming his exact live points were captured. No underlying sporting-calculation defect was established.

The corrected profile:

- Keeps **World ranking**, with “Rolling 2-year ranking points”. Unranked/retired golfers have no displayed rank.
- Uses **Pro Tour season standing** or **Development Tour season standing**.
- Shows an em dash and **No season points yet** while a member has zero points. This includes no results and finishes that earn zero; it does not falsely claim every zero-point golfer has yet to play.
- Shows positive-point standings with the actual season points. Equal positive totals use joint points-place and **T** notation, plus “Tied on points”. This is a profile-only projection: place = one plus the number of current members with strictly more points. It does not alter the engine's existing ID tie-break, entry ordering or promotion/relegation review.
- Shows no current tour standing for retirees or golfers without membership.

Implementation: [read-only points getter](../../backend/src/main/java/com/progolf/sim/world/World.java), [profile projection](../../backend/src/main/java/com/progolf/app/identity/GolferProfiles.java), [profile presentation](../../frontend/src/components/career/golfer-profile.tsx). Only additive profile API facts were needed: season points and a tie marker. No save fields or persistence version changed.

## GI-02 — nationality choices with flags

The native select could not reliably render SVG artwork inside its options. It is replaced only for nationality by a compact disclosure using the existing Radix radio foundation and house tokens. [NationalitySelect](../../frontend/src/components/onboarding/nationality-select.tsx) reuses the established catalogue and NationalityFlag for every choice and the selected value.

All 26 human choices and identifiers remain, including legacy GBR and distinct ENG/SCO/WAL/NIR. Pointer/touch selection, keyboard arrows, Enter/Space confirmation, Escape dismissal, normal focus exit, selected-radio focus and return focus are supported. The radio group carries invalid-state semantics, while the disclosure button references the existing error description. React Hook Form Controller retains validation and choices through Back/confirmation. The existing confirmation flag is unchanged. No new dependency, artwork, country mapping, naming content or wider creation-flow redesign was introduced.

## Focused verification

**7 backend tests passed, zero failures/errors**: five standing-state tests, the existing owner-scoped/read-only profile test and architecture purity. Fixtures cover prior-season global ranking alongside Season-2 zero points, a member without points after peers score, positive standings, tied points without changing engine ordering, Development/unranked/retired/nonmember cases, and unchanged snapshots after reads. No real saved career was used.

From backend/, Java 21:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
mvn -q '-Dtest=GolferStandingPresentationTest,GolferProfileTest,ArchitecturePurityTest' test
```

**23 frontend tests passed across three files**, covering profile states, all existing nationality flags/IDs, selected-value flags, UK home nations, keyboard and pointer interaction, focus/dismissal, validation, confirmation and preservation of existing creation/profile behaviour.

From frontend/:

```powershell
pnpm exec vitest run src/components/career/golfer-profile.test.tsx src/components/onboarding/create-golfer-form.test.tsx src/components/onboarding/nationality-select.test.tsx
pnpm typecheck
pnpm exec eslint src/components/career/golfer-profile.tsx src/components/career/golfer-profile.test.tsx src/components/onboarding/nationality-select.tsx src/components/onboarding/nationality-select.test.tsx src/components/onboarding/create-golfer-form.tsx src/components/onboarding/create-golfer-form.test.tsx src/lib/graphql/operations.ts
```

GraphQL regeneration/TypeScript and focused lint passed. From repository root, strict OpenSpec validation and diff whitespace checks passed. Protected-file SHA checks confirm no change to naming resources/policy/migration, flag assets, save-envelope implementation, tour/ranking engines, population generation or historical-result presentation. The broader previous verification was not repeated. No Docker build, browser automation, extensive simulation or calibration was performed.

## Two owner browser rechecks — passed, observations closed

The owner confirms both rechecks below passed; they are retained as the acceptance record, not requests to repeat:

1. **GI-01:** open a profile around the beginning of a season. Confirm the world-ranking rolling-points explanation and explicit tour season label; zero season points should show an em dash rather than an arbitrary position. Where a positive/tied example is naturally available, confirm points and T notation. No forced career progression or repeat of the already-passed tournament exercises is required.
2. **GI-02:** open golfer creation, inspect flags beside the nationality choices, select a UK home nation and legacy GBR, and check the selected flag. Exercise keyboard arrows/Enter/Escape once, then advance to confirmation and confirm the same flag/name. Starting another career is not required merely to inspect confirmation.

## Repository and operational closeout

Branch feature/golfer-sporting-identities; unchanged HEAD a00625b. All pre-existing uncommitted implementation changes are retained. No Git writes, commits, pushes or merges occurred.

The running pro-golf-career Compose project was verified against its repository, docker-compose.yml and pro-golf-career_backend-data mount before the authorised `stop --timeout 120`. Both were observed exited immediately after that stop. At the final check, neither main container was present, no main-project containers were listed and the original data volume remained present and unused. Codex issued no container-removal command; the reason for the later absence was not established. Users, current saved careers and volumes were preserved; no saved data was read or modified, and unrelated projects were not stopped. The owner subsequently completed both rechecks successfully. Final closeout does not perform Docker lifecycle operations.

No implementation blocker remains. Final owner acceptance is complete at the agreed scope. Git commit/merge remain owner-controlled and have not been performed by Codex. The 480-AI / approximately 102-Pro population/card-policy work remains separately deferred until this workstream is accepted and merged; no population or sporting policy changed here.

**Observation closure:** GI-01 CLOSED — owner passed the ranking/season-standing recheck. GI-02 CLOSED — owner passed nationality-option/selected-value flags and interaction. Retained Hall of Fame/Rivals/legacy dispositions above remain unchanged; no additional progression or migration exercise is required.
