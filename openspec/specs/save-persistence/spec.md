# save-persistence Specification

## Purpose
A world can be saved to and loaded from durable storage with versioning, corruption detection, owner-isolated saves and autosave. Loading preserves recorded sporting state and the selected preparation of an already-started tournament; future unstarted tournaments use the current preparation policy. Serialization and storage remain in the application layer, keeping the engine framework-free.
## Requirements
### Requirement: Durable Save And Load

The application SHALL be able to write a world to durable storage and read it back, such that a loaded world is identical to the world that was saved. A save SHALL bundle everything needed to reconstruct the world: the master seed, the world configuration, and the world snapshot. Loading a save SHALL rebuild the world from those inputs. Saving and loading SHALL go through a store port so the storage medium (filesystem now, others later) is an adapter behind it.

#### Scenario: A saved world loads and continues identically

- **WHEN** a world is saved to storage, then loaded from storage, and both the loaded world and the original are advanced by the same number of steps
- **THEN** the two worlds SHALL be observably identical afterward

#### Scenario: Load rebuilds from the stored seed, config, and snapshot

- **WHEN** a save is loaded
- **THEN** the world SHALL be reconstructed from the stored master seed, world configuration, and snapshot, with no dependence on the process that created it

### Requirement: Versioned, Corruption-Detecting Save Format
At complete Package B activation the application SHALL write and admit supported new commercial careers as V9 (or the next free envelope version confirmed before implementation). Pre-feature V2–V8/A careers SHALL be rejected before session publication or commercial migration. The envelope SHALL retain checksum, owner isolation, conditional writes and atomic replacement protections. V9 SHALL persist complete commercial IDs/revisions, terms, progress/reviews, counters, policy revision, receipts and equipment endorsement references needed for deterministic continuation. Invalid/missing required commercial state SHALL fail clearly rather than activate a legacy policy. Harmless historical serializers/default helpers SHALL remain without enabling a parallel legacy gameplay path. Earlier-version binaries SHALL reject the new envelope before ignoring its state.

#### Scenario: Supported commercial career continues (B01, B04)
- **WHEN** a new B career is saved, loaded and advanced through identical actions
- **THEN** its sporting state, terms/progress, reserved intervals, finances and receipts SHALL continue consistently without rerolling offers or duplicating settlement

#### Scenario: Old or corrupt input is non-destructive
- **WHEN** B encounters a V2–V8/A envelope, unsupported future envelope or corrupt V9
- **THEN** it SHALL report incompatibility or corruption accurately without publishing a partial session, converting, deleting or overwriting the input

#### Scenario: Older reader cannot drop commercial obligations
- **WHEN** an earlier binary supporting at most V8 opens a B envelope
- **THEN** it SHALL reject the version before deserializing away new obligations/receipts

#### Scenario: B careers do not require a planned C reset
- **WHEN** later C/D functionality is introduced
- **THEN** B continuation SHALL be designed for additive safe defaults or narrowly compatible version handling rather than a planned mandatory career restart or new binding obligations on existing terms

### Requirement: Multiple Independent Saves

The store SHALL hold multiple independent saves, each addressable by its own id within its owner's scope, without one affecting another. It SHALL be able to list the available saves for an owner (with their metadata) and delete a save. Saves SHALL be scoped to their owner: listing returns only that owner's saves, and loading or deleting a save the caller does not own SHALL report it as not found.

#### Scenario: Independent saves coexist

- **WHEN** one owner saves two different worlds under two different ids
- **THEN** each SHALL load back to its own world, and listing for that owner SHALL report both

#### Scenario: A deleted save is gone

- **WHEN** a save is deleted by its owner
- **THEN** it SHALL no longer be listed and loading it SHALL report it as not found

#### Scenario: Saves are isolated per owner

- **WHEN** two owners each save a world, possibly under the same id
- **THEN** each owner SHALL list and load only their own save, and neither SHALL be able to load or delete the other's

### Requirement: Saved Career Display Metadata

Newly written saves SHALL capture the assigned golfer's actual saved name, current tour tier when available, and existing career lineage identifier as optional listing metadata. Supported older saves lacking those fields SHALL remain listable and loadable without being rewritten for presentation. Save listing SHALL NOT add per-save payload reads. Missing identity, tour, or lineage SHALL remain absent rather than being inferred from name, seed, or progress. Existing ownership, recovery, overwrite, and conflict protections SHALL remain in force.

#### Scenario: New player save

- **WHEN** a player career is saved
- **THEN** its listing metadata SHALL carry that golfer's saved name, current tour when available, season, week, timestamp, save ID, and existing lineage ID

#### Scenario: Historical save

- **WHEN** a supported save has no display metadata
- **THEN** it SHALL remain readable and listable with absent optional values, without a presentation-only rewrite or additional listing payload read

#### Scenario: Recovery provenance

- **WHEN** recovery and named saves belong to the same recorded lineage
- **THEN** they SHALL retain that lineage for presentation without changing autosave overwrite or conflict rules

### Requirement: Autosave At Checkpoints

The application SHALL attempt to autosave to one reserved slot per owner at natural checkpoints — after each season advance and after a player event completes. A successful autosave SHALL be an ordinary, loadable save with the same format and integrity guarantees. A rejected or failed checkpoint SHALL NOT be reported as durably saved. One owner's autosave SHALL NOT affect another's.

#### Scenario: Successful season checkpoint refreshes the autosave

- **WHEN** a session completes a season and its autosave is accepted
- **THEN** the owner's reserved autosave slot SHALL hold the completed world's current state

#### Scenario: Autosaves are independent across owners

- **WHEN** two owners each complete an accepted season checkpoint
- **THEN** each owner's reserved autosave SHALL hold their own world

### Requirement: Career Lineage And Conditional Autosave Writes

Application save provenance SHALL carry a stable career-lineage id, separate from the deterministic world snapshot. A new career SHALL receive a distinct lineage; ordinary save/load, Save As, and adoption of an autosave into a named career SHALL preserve it. The owner's single autosave payload SHALL retain the latest successful generation for each lineage it has checkpointed, including lineages that no longer occupy the slot. When a stored generation exists for a lineage, a session SHALL checkpoint only if its expected generation matches it; a lineage with no stored head MAY first take the slot. Success SHALL advance that generation, while rejection SHALL leave both the stored autosave and the session's generation unchanged. The store SHALL conditionally replace the autosave against its file revision atomically, retrying a bounded number of times if another writer changes the slot during the attempt. Named-save revision conflicts SHALL remain independent of autosave generations.

#### Scenario: Stale session cannot replace newer recovery progress

- **WHEN** two sessions load the same career and one writes a newer autosave before the other attempts a checkpoint from its older generation
- **THEN** the older checkpoint SHALL be rejected without replacing the newer snapshot, even if the sessions are in the same season and week
- **AND THEN** loading the autosave into a new session SHALL restore the newer persisted progress

#### Scenario: Current session advances its own checkpoints

- **WHEN** a session writes successive accepted checkpoints for its lineage
- **THEN** each checkpoint SHALL advance its expected generation and remain eligible for the next write

#### Scenario: Different careers share the slot without forgetting prior generations

- **WHEN** an owner checkpoints a different career, then returns to a previously checkpointed career
- **THEN** the different career SHALL be allowed to occupy the single autosave slot, and a current session of the prior lineage SHALL be allowed to retake it
- **AND THEN** an older session of either checkpointed lineage SHALL remain stale

#### Scenario: Concurrent slot changes preserve the accepted checkpoint

- **WHEN** two sessions attempt conflicting autosave writes concurrently
- **THEN** atomic conditional replacement SHALL prevent an older same-lineage snapshot from replacing the accepted checkpoint

### Requirement: Legacy Save Lineage Compatibility

Supported earlier save envelopes SHALL remain readable. A named save without lineage metadata SHALL receive a stable transitional lineage derived from its owner, save slot and saved-file revision, so independent loads of that exact file share identity. An unlineaged legacy autosave SHALL remain distinguishable from a named career of unproven ancestry. A session loaded from that recovery autosave MAY checkpoint its own lineage, but another career SHALL NOT replace the ambiguous recovery data through ordinary progression. The owner SHALL explicitly delete that autosave before another career can take the slot. Deleting the autosave SHALL also remove its stored lineage-generation history, because that history resides in the single autosave payload.

#### Scenario: Legacy named career loads consistently

- **WHEN** two sessions independently load the same supported named save without lineage metadata
- **THEN** they SHALL receive the same transitional lineage without inferring identity from golfer name, seed, season, week or world similarity

#### Scenario: Ambiguous legacy recovery is preserved

- **WHEN** an unlineaged legacy autosave occupies the slot and a different career attempts to checkpoint
- **THEN** the checkpoint SHALL be rejected and the recovery save SHALL remain readable and unchanged
- **AND THEN** the owner MAY continue saving the named career to its own slot or explicitly delete the autosave before replacing it

#### Scenario: Deleting the autosave resets its history

- **WHEN** the owner explicitly deletes the autosave and a career then checkpoints to the empty slot
- **THEN** the new autosave SHALL start a new stored lineage-generation history without retaining heads from the deleted payload

### Requirement: Engine Stays Serialization-Free

All serialization and storage code SHALL live in the application layer. The simulation engine SHALL carry no serialization framework dependency and no serialization annotations; the snapshot it exposes SHALL be a plain immutable value the application layer serializes by reflection over its structure.

#### Scenario: The engine has no serialization dependency

- **WHEN** the engine package is inspected
- **THEN** it SHALL contain no serialization-framework imports or annotations, and the save format SHALL be produced entirely by the application layer

### Requirement: Deterministic Spatial Continuity

Canonical generated course geometry and version-supported associated semantic plans SHALL be restored by deterministic regeneration from the saved world seed, configuration, and explicitly persisted course-generator version rather than by independently mutable polygon or semantic presentation copies. New saves SHALL record that provenance. A supported historical save lacking generator-version provenance SHALL restore through the documented historical V1 generator, never through the latest generator. Pending playable-event persistence SHALL remain excluded **except** for an explicit, quiescent completed-regulation-round review checkpoint. This exception SHALL retain the existing course/venue/pin/putting provenance and SHALL NOT serialize duplicate mutable course geometry or an incomplete shot.

#### Scenario: Version-pinned V3 save restores its course identity

- **WHEN** a world saved with explicit supported V3 provenance is loaded
- **THEN** its course pool, route/zone/green semantics, progression targets, and canonical geometry SHALL be regenerated with that same version

#### Scenario: Save contains no duplicate terrain authority

- **WHEN** a V3 world or eligible review checkpoint is saved
- **THEN** it SHALL persist generator provenance and necessary world/event state without serializing a separately mutable copy of course polygons or semantic terrain

### Requirement: V4 persistence stores provenance rather than hazard copies

Save persistence SHALL retain the world course-generator version pin needed to reproduce V4 hazard planning. It SHALL NOT store full canonical hazard polygons or duplicate mutable hazard-plan payloads merely because V4 introduces semantic feature metadata. Missing legacy provenance SHALL retain its documented V1 fallback and unsupported pins SHALL fail explicitly.

#### Scenario: V4 save does not need polygon serialization

- **WHEN** a V4 save is written and restored
- **THEN** its role-based hazard terrain SHALL be regenerated from deterministic provenance rather than a saved polygon copy

### Requirement: Intent migration preserves existing saves
Existing world saves SHALL load without requiring a pending-shot intent migration. Static catalogue identifiers introduced for this capability SHALL remain stable for future saved references.

#### Scenario: Legacy save loads into current planning model
- **WHEN** a save created before spatial shot intent is loaded
- **THEN** its world state restores successfully
- **AND THEN** a newly started playable shot receives current guidance and revision data.

### Requirement: Pending-action persistence remains explicit
If a future save format persists a pending shot intent, it SHALL persist its intent and revision through an explicit versioned migration rather than serializing transient request state implicitly.

#### Scenario: Current save contains no pending request
- **WHEN** a current save is written during normal world play
- **THEN** it does not depend on an unvalidated in-flight GraphQL intent object.

### Requirement: Backward-Compatible Pin-Policy Provenance

Save persistence SHALL serialize the world's future pin-placement default and each persisted scheduled/archived event's policy provenance without serializing duplicate cup coordinates or terrain polygons. A supported save made before this provenance existed SHALL deserialize all existing/default policy values as `LEGACY_V1`, not the latest policy. An explicitly migrated or newly created V5 world SHALL restore its policy choices exactly.

#### Scenario: Legacy save does not silently adopt V5

- **WHEN** a save lacking pin-policy fields is loaded
- **THEN** it SHALL retain legacy pin behaviour until the owner explicitly adopts V5 at a permitted boundary

#### Scenario: Migrated future schedule survives save/load

- **WHEN** a V5-adopted career is saved and loaded before one of its future scheduled events begins
- **THEN** that event and schedules generated later SHALL retain V5 while historical events retain their recorded legacy policy

### Requirement: Backward-Compatible Putting-Policy Provenance

Save persistence SHALL serialize each scheduled/archived event's putting policy needed to reproduce its putting route. A compatible save lacking that field SHALL deserialize it as `LEGACY`, never the newest policy. An explicitly enabled `PHYSICAL_V1` event SHALL restore its recorded policy and regenerate its GreenSurface from existing deterministic event/course provenance rather than serializing a duplicate mutable height field or trajectory history.

#### Scenario: Historical save retains legacy putting

- **WHEN** a compatible save created before putting-policy provenance is loaded
- **THEN** its events SHALL resolve as `LEGACY` and shall not silently adopt physical putting.

#### Scenario: Physical event survives save/load

- **WHEN** a save containing an explicit `PHYSICAL_V1` scheduled or archived event is restored
- **THEN** that event SHALL retain `PHYSICAL_V1` and reconstruct the same supported physical-green inputs from provenance.

### Requirement: Handedness save compatibility
Player handedness SHALL be persisted and restored with player identity. Snapshots created before handedness exists SHALL load deterministically as `RIGHT` without changing unrelated player, career, world, or pending-event state. Observable `ShotTrace` airborne paths remain immediate result data and SHALL NOT introduce trace-history or replay persistence.

#### Scenario: Historical save defaults handedness safely
- **WHEN** a compatible existing save lacks a handedness field
- **THEN** loading it SHALL restore the player as `RIGHT`
- **AND THEN** the save's unrelated world and player values SHALL retain their existing meanings.

#### Scenario: Trace does not become save history
- **WHEN** an observable shot returns an airborne trace path
- **THEN** no completed-shot trace history or replay persistence SHALL be required to save or load the world.

### Requirement: Existing Careers Preserve Development State

Supported existing saves SHALL load with their recorded attributes, potential, banked Development Points, calendar position, and development history unchanged. Loading SHALL NOT assign a new starting build or recalculate a golfer from a Starting Background. Current-season purchased allowance SHALL be reconstructed from reliable recorded development changes where available, so saving and reloading cannot reset it. No additional save field SHALL be required when the existing history supplies this information.

#### Scenario: Existing career is not rebuilt

- **WHEN** a career saved before Starting Backgrounds is loaded
- **THEN** its attributes, potential, banked points, and prior development history SHALL equal the saved values

#### Scenario: Same-season reload preserves availability

- **WHEN** a career is saved after one or more development purchases and reloaded before the calendar advances
- **THEN** remaining purchased allowance and point balance SHALL match the uninterrupted career

#### Scenario: Already-high historical gains are grandfathered

- **WHEN** a supported older career has already recorded current-season gains above the new limit
- **THEN** those gains SHALL remain intact, no additional gain to that attribute SHALL be purchasable that season, and a fresh allowance SHALL begin next season

#### Scenario: Supported legacy history is incomplete

- **WHEN** a supported older save lacks reliable records for earlier current-season purchases
- **THEN** existing ratings and points SHALL be preserved, earlier unrecorded purchases SHALL not be guessed from current ratings, and purchases after load SHALL be tracked and limited deterministically

### Requirement: Bounded Completed-Round Review Checkpoint

The application SHALL permit explicit durable saving only while a pending player event is at an authoritative completed-regulation-round review. The checkpoint SHALL restore the same review and permit identical deterministic continuation without replaying completed player or AI rounds, reapplying a cut or repeating prior week effects. It SHALL retain the ordered field, tournament standings and shot statistics, completed player scoring/achievement evidence, cut outcome, event/course policy provenance, paused-week cursor and committed-week participants needed for correct later resolution. No active-round, mid-shot, playoff or finished-awaiting-Finish-Event save capability is added. A review phase by itself SHALL NOT imply a successful save.

#### Scenario: Review checkpoint round trip

- **WHEN** an eligible review is explicitly saved, the backend is restarted and the saved career is loaded
- **THEN** a new session SHALL present that same review, completed cards and after-round standings
- **AND THEN** beginning and completing subsequent play SHALL produce the same scores, achievements and week progression as uninterrupted continuation from the saved review

#### Scenario: Historical save compatibility

- **WHEN** a supported existing save without a pending-review value is loaded
- **THEN** it SHALL retain its prior clean-boundary meaning and existing generator/policy fallbacks, without synthesizing an in-progress event

#### Scenario: Other pending phases remain unsavable

- **WHEN** an explicit save is attempted during an active round, active playoff or finished-but-awaiting-completion event
- **THEN** the existing pending-event restriction SHALL remain in effect

### Requirement: Truthful Review Save Outcome and Recovery

Review saving SHALL use the existing owner scope, named-save conditional revision, career-lineage/autosave-generation protections, checksum/version validation and atomic store write. The existing automatic autosave checkpoints after season and event completion SHALL remain unchanged; no automatic review autosave is required. Save & Return SHALL leave only after durable success is confirmed. A failed, conflicted or ambiguous write SHALL keep the live review available and SHALL NOT be called saved. A browser refresh SHALL recover a live same-session review while that backend session exists; after backend restart only a successfully written save can restore it. Progress made after loading or leaving a saved review is not durable until another accepted checkpoint.

#### Scenario: Named-save conflict at review

- **WHEN** another session has updated the same named career before a review Save & Return
- **THEN** the write SHALL be rejected without replacing the newer save, and the live review SHALL remain available

#### Scenario: Save failure or uncertain response

- **WHEN** a review save fails, conflicts or its response cannot establish durable success
- **THEN** the client SHALL not leave under a claim that saving succeeded and SHALL provide safe reconciliation or retry from the live session

#### Scenario: Later unsaved round is lost on reload

- **WHEN** the player begins the next round from a saved review and later abandons unsaved mid-round play
- **THEN** loading that older save SHALL return to its review, without claiming to restore the unsaved shots

#### Scenario: Recovery safeguards remain in force

- **WHEN** a review save or later event-completion autosave encounters a stale generation, ambiguous legacy recovery file or named-slot revision conflict
- **THEN** the existing protection SHALL prevent an unsafe overwrite and preserve the readable previous checkpoint

### Requirement: Historical Pro Identity Preservation

Loading or saving a supported existing career SHALL NOT rewrite completed tournament result names, player career-record names and locations, achievement history, archived schedules, or dated transaction and career histories to match the new Pro catalogue. New Pro event and venue IDs SHALL apply only to worlds explicitly pinned to the new catalogue policy. A saved completed-round review SHALL retain the same event, host, date and policy provenance on restore.

#### Scenario: Legacy career continues without reinterpretation

- **WHEN** an existing career is loaded, progresses and saves again
- **THEN** its prior Pro naming, host-course and date policy SHALL continue, with historical results and records preserved

#### Scenario: Review checkpoint keeps event provenance

- **WHEN** a new-policy career is saved at an eligible completed-round review and restored
- **THEN** its pending event SHALL retain the same catalogue ID, venue, generated course, date, and round state

### Requirement: Review restoration derives corrected strategy only for unresolved play

A supported saved completed-round review SHALL retain its already-recorded standings, scores, shot evidence, cut and week state. The restored event SHALL regenerate its pinned base course and derive setup-specific strategic information for future unresolved shots from that base course and the tournament's selected preparation. Package A's effective strategic view SHALL remain derived rather than stored as duplicate mutable geometry. Restoring a review SHALL NOT replay completed rounds, recalculate historical results or change permanent venue or generator provenance. New saves SHALL use V8, and supported V2–V7 reads SHALL preserve their established meanings.

#### Scenario: Corrected review resumes without replay

- **WHEN** an eligible V7 or V8 review checkpoint is saved and restored under the corrected implementation
- **THEN** its completed-round sporting evidence SHALL be unchanged
- **AND THEN** subsequent human guidance and simulated decisions SHALL use strategic coordinates matching the checkpoint's retained effective geometry and continue deterministically relative to an uninterrupted session under that same implementation.

#### Scenario: Historical career retains recorded results

- **WHEN** a supported existing career or V2–V7 save is loaded
- **THEN** its pinned generator, course-pool, venue, pin and putting policy meanings and completed historical results SHALL remain unchanged
- **AND THEN** only future unresolved shots MAY use the tournament's retained effective strategic view.

### Requirement: Review checkpoints pin tournament preparation

An event SHALL select its preparation when it begins and SHALL retain it through completion. A saved between-round review SHALL carry one immutable descriptor containing a supported interpretation mode and the exact pin-aggression, wind and width factors needed to continue that event. The descriptor SHALL NOT contain duplicate course polygons or replace recorded standings, scores or shot evidence. A newly started event with no pending review SHALL select the current new-event preparation when it begins, including in an existing career.

When a supported V2–V6 checkpoint has no preparation descriptor, the current binary SHALL select the frozen legacy tier/prestige mapping for that already-started event. If that event is saved again as V8, its checkpoint SHALL explicitly carry `LEGACY_LATERAL` mode and exact retained factors, and subsequent restoration SHALL keep them until completion. A new-preparation V7 or V8 checkpoint SHALL explicitly carry its uncompressed mode and exact factors. A V7 or V8 save containing a pending review but no descriptor, an unsupported mode, non-finite or non-positive factor, or a mode/factor combination inconsistent with its defined policy SHALL be rejected as invalid/corrupt; it SHALL NOT default to legacy or new preparation. A V7 or V8 save without a pending review need not contain the descriptor. Validation SHALL occur before the loaded world becomes an active session.

#### Scenario: Descriptor-free historical review continues as legacy

- **WHEN** a supported V2–V6 save with a pending completed-round review and no descriptor is loaded
- **THEN** future rounds of that event SHALL use the frozen legacy setup for its tier and prestige
- **AND THEN** completed results, standings and shot evidence SHALL remain unchanged.

#### Scenario: Legacy review resaved with provenance stays legacy

- **WHEN** a legacy review loaded from V2–V6 is subsequently saved as V7 or V8 and restored again
- **THEN** its descriptor SHALL explicitly retain legacy interpretation and the exact original factors
- **AND THEN** the event SHALL not switch to uncompressed preparation before completion.

#### Scenario: New review retains its selected preparation

- **WHEN** a newly started tournament is saved at an eligible review and restored from V7 or V8
- **THEN** the exact uncompressed setup selected at event start SHALL govern all remaining rounds and any playoff
- **AND THEN** restored and uninterrupted continuations under the same implementation SHALL agree without replaying completed rounds.

#### Scenario: Missing or malformed V7 review provenance is rejected

- **WHEN** a V7 save contains a pending review with absent, unsupported, malformed or internally inconsistent preparation information
- **THEN** loading SHALL fail as invalid/corrupt before a playable session is created, without silently selecting any other setup.

#### Scenario: The next event receives new preparation

- **WHEN** a retained legacy event in an existing career finishes and a later scheduled tournament begins
- **THEN** the later tournament SHALL select the current uncompressed new-event policy independently of the completed event's descriptor.

### Requirement: Additive allocation policy persistence
The world's nullable fixed total Pro-card target SHALL remain persisted in WorldConfig and restored before allocation, including in V9. Missing/null policy SHALL preserve its established proportional semantics in retained domain fixtures/default handling. Restoration SHALL NOT resize population, rebalance memberships or rewrite unrelated identities, sporting state/history, earnings, achievements or replacement counters. The commercial envelope bump SHALL NOT change this sporting policy. Historical decoding/migration helpers MAY remain for unrelated compatibility tests, but pre-feature V2–V8 gameplay admission SHALL NOT be re-enabled by this requirement.

#### Scenario: Retained target survives B reload
- **WHEN** a supported new standard B career is saved/reloaded
- **THEN** its 480 AI, assigned identities, memberships and 102-total-card policy SHALL survive unchanged

#### Scenario: Historical policy helpers do not admit old commercial careers
- **WHEN** a retained isolated domain fixture lacks the allocation field
- **THEN** null SHALL retain its old proportional meaning without resizing state
- **AND** production B loading SHALL still reject the incompatible pre-feature envelope

### Requirement: Protected incompatible save destinations
Listings SHALL identify incompatible careers without loading/publishing their worlds or hiding them as generic corruption. Every creation/save-as/checkpoint write SHALL inspect destination compatibility under the existing slot lock/revision protection. Incompatible named and reserved autosave files SHALL remain intact unless the owner explicitly deletes/replaces them. Preflight alone SHALL NOT permit a racing write to truncate a file. B SHALL disclose its recommended creation gate when an old reserved autosave requires owner action; no automatic deletion or alternative-slot fallback is permitted implicitly.

#### Scenario: Old reserved autosave blocks implicit overwrite (B01)
- **WHEN** a new B career would write over an incompatible reserved autosave
- **THEN** creation/checkpointing SHALL explain the conflict and preserve its bytes until explicit owner action
- **AND** cancellation SHALL not create a partially published career or alter the old file

#### Scenario: Slot changes after inspection
- **WHEN** another session changes the destination between inspection and write
- **THEN** conditional replacement SHALL reject/reconcile the conflict without discarding the other session's progress or incompatible file

