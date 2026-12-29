# Package C — one focused owner browser exercise

**Current owner-directed restoration:** the visible-branding pass was rejected and reversed selectively to the immediately preceding presentation. Earlier Package C data, sponsored titles, frozen history and V10 work remain. See [restoration evidence and changed-file inventory](presentation-restoration.md). Package C and owner task 6.2 remain open/unaccepted; the visible-logo pass is historical, not approved presentation.

**Pending owner execution. No step below is recorded as passed.** The current implementation is a restrained initial treatment; comprehensive commercial UI/UX and final visual refinement remain separate. Use automated evidence for destructive/fault cases rather than damaging owner storage.

## Start and access

The owner may rebuild/restart the existing application from `C:\workspace\pro-golf-career`:

```powershell
docker compose up --build -d
```

Open `http://localhost:3000`, sign in, then My Careers. Open careers through that page after restart rather than reusing an old session URL. A fresh C career uses V10; V9/B and older entries must remain visible as incompatible/preserved. An incompatible reserved autosave blocks a new career with an explanation. No automatic deletion or replacement is permitted. If this account is blocked, use a separate QA account or explicitly accept the controlled admission evidence; no save deletion is required for this exercise.

## Optional prepared careers

Four verified V10 fixtures are available under:

```text
C:\workspace\pro-golf-career\backend\target\tournament-commercial-acceptance\review\
    commercial-c-qa-development.json
    commercial-c-qa-pro.json
    commercial-c-qa-round-review.json
    commercial-c-qa-history.json
```

They use seed 1301, 16 AI, standard 30-week/40-event catalogues and small fields/courses. Pro membership is deliberately crafted. The round-review fixture is after R1 of Carolina Gateway; the history fixture contains that actually processed/completed event in season 1, then rests through the season. These are QA aids, not naturally earned progression or economic evidence; no synthetic assignment revision appears in them.

Install only the four named JSON files, never lock/autosave files, into **your signed-in account**. For local Maven running, copy to that account's folder under `PROGOLF_SAVES_DIR` (default `backend/saves`), refusing overwrite. For the existing Docker setup, these owner-operated commands copy first to `/tmp`:

```powershell
$cFixtures = '.\backend\target\tournament-commercial-acceptance\review'
$cSlots = 'development','pro','round-review','history'
foreach ($suffix in $cSlots) {
    docker compose cp "$cFixtures\commercial-c-qa-$suffix.json" "backend:/tmp/commercial-c-qa-$suffix.json"
}
docker compose exec backend sh -c 'ls -1 /data/saves'
```

Choose your account's folder ID explicitly. A distinctive fresh golfer name can identify the folder with `docker compose exec backend sh -c 'grep -l YOUR_DISTINCT_GOLFER_NAME /data/saves/*/career-*.json'`. Avoid printing credentials or copying into another account. Then:

```powershell
$cReviewOwner = 'YOUR_ACCOUNT_FOLDER_ID'
foreach ($suffix in $cSlots) {
    docker compose exec backend cp -n "/tmp/commercial-c-qa-$suffix.json" "/data/saves/$cReviewOwner/commercial-c-qa-$suffix.json"
}
```

`cp -n` refuses overwrite. Refresh My Careers; no restart is needed after installation. Fixture installation is an owner action, not performed by Codex. If using a QA account with no prior normal career, there may be no save folder yet; create/save one fresh golfer first or create that account's save folder explicitly before copying.

To regenerate only ignored fixture output (Java 21, from `backend/`):

```powershell
mvn '-Dtest=TournamentCommercialAcceptanceFixturesTest' '-Dtournament.acceptance.export=true' test
```

## Short review

1. **Roles and protected identities:** open Development QA → Schedule (`/career/<live-session-id>/calendar`). Weeks 1/2/3 cover title-led **PaceHarbor Carolina Gateway Open**, presenting-led **Sandhills Classic — Presented by Ashcombe Golf**, and official-only **Lowcountry Coastal Open**. Expand “Tournament partner credits”, then the event's “Commercial partners”. Lowcountry partners must be **Westmere Hotels**, then **Coralward Resorts**, with no presenting credit. Existing emblems, entry/skip actions, locations and sporting information should remain recognisable. Open Pro QA and inspect **The Grandmaster Invitational** (week 7) and **Pro Tour Championship** (week 30); these protected headlines must remain unchanged, with generic assigned credits rather than invented specialist roles.
2. **One occurrence through completion:** open round-review QA. Confirm **PaceHarbor Carolina Gateway Open** in review, credits and unchanged emblem. Save/leave/reopen once, then use the existing simulation/continue controls to finish remaining rounds (a cut can lead directly to completion). Check tournament header/details, event conclusion and Finish Event. In Records/Career Records (`/career/<live-session-id>/career-records`), the appearance keeps its captured commercial title while the recurring group may retain **Carolina Gateway Open**. The prebuilt history QA → Schedule → previous season also provides the completed event without playing another season. Do not expect current source changes to rewrite that record; synthetic revision/removal coverage is automated.
3. **Fresh continuation and basic access:** create/save/reload one fresh supported career where the reserved slot permits it. Inspect one long event title and open partner disclosures using keyboard at desktop and one narrow width. Confirm that golf, Finance, personal sponsorship and Equipment remain available and no attendance obligation, personal/event sponsor association, reward or penalty was introduced. Broad visual polish is not a C acceptance prerequisite; record any overflow/readability defect actually observed.

Report which items were confirmed, any issues, and any explicitly accepted automated alternatives (e.g. incompatible autosave faults, historical revision/removal). Do not infer narrow/keyboard or other manual passes from automated tests. Task 6.2 and owner closeout remain pending until this feedback is supplied. No Package D or attendance work begins with this review.
