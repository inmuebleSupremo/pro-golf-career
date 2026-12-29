import { graphql } from "./generated";

/*
 * Typed GraphQL operations. Authored against the generated `graphql()` function so
 * every field is checked against the backend schema at build time (schema drift
 * fails type-check rather than surfacing at runtime).
 */

/** The player's stored saved games, newest first. Proves the data-access layer. */
export const ListSavesDocument = graphql(`
  query ListSaves {
    listSaves {
      formatVersion
      compatible
      saveId
      savedAt
      season
      week
      playerGolferId
      playerName
      currentTour
      careerLineageId
    }
  }
`);

/* --- Onboarding: create-your-golfer orchestration (createWorld → createPlayer → save). --- */

/** Creates a new world session from a seed; returns its id. */
export const CreateWorldDocument = graphql(`
  mutation CreateWorld($seed: Long!) {
    createWorld(seed: $seed) {
      id
      season
      week
      courseGeneratorVersion
    }
  }
`);

/** Creates the player's custom golfer in a world; returns the new golfer id. */
export const CreatePlayerDocument = graphql(`
  mutation CreatePlayer(
    $id: ID!
    $firstName: String!
    $lastName: String!
    $nationality: String!
    $startAge: Int!
    $archetype: String!
    $handedness: String
    $background: String
  ) {
    createPlayer(
      id: $id
      firstName: $firstName
      lastName: $lastName
      nationality: $nationality
      startAge: $startAge
      archetype: $archetype
      handedness: $handedness
      background: $background
    )
  }
`);

/** Persists a world session under a save id. */
export const SaveGameDocument = graphql(`
  mutation SaveGame($id: ID!, $saveId: ID!) {
    save(id: $id, saveId: $saveId)
  }
`);

/** Saves to the active session's trusted career destination. */
export const SaveCareerDocument = graphql(`
  mutation SaveCareer($id: ID!) {
    saveCareer(id: $id) {
      saveId
      savedAt
    }
  }
`);

/* --- Career hub: resume a save, then read the loaded session's overview. --- */

/** Permanently deletes a stored save. */
export const DeleteSaveDocument = graphql(`
  mutation DeleteSave($saveId: ID!) {
    deleteSave(saveId: $saveId)
  }
`);

/** Loads a save into a new session; returns the restored session's status (incl. its new id). */
export const LoadCareerDocument = graphql(`
  mutation LoadCareer($saveId: ID!) {
    load(saveId: $saveId) {
      id
      season
      week
    }
  }
`);

/** The read-only career overview for a session: world status, goals, and schedule in one request. */
export const CareerOverviewDocument = graphql(`
  query CareerOverview($id: ID!) {
    world(id: $id) {
      id
      season
      week
      currentDate
      activePopulation
      hasPendingEvent
      pendingEventFinished
      pendingEventPhase
      courseGeneratorVersion
    }
    currentEvent(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      name
      location
      courseType
      hostName
      hostRegion
      date
      catalogueId
      venueId
    }
    playerScorecard(id: $id) {
      roundNumber
      currentHole
      totalStrokes
    }
    playerSchedule(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      tournamentId
      week
      date
      catalogueId
      venueId
      tier
      prestige
      entered
      name
      location
      courseType
      hostName
      hostRegion
    }
    newsFeed(id: $id, limit: 12) {
      season
      type
      headline
      prominence
      subjectGolferId
    }
    playerSeasonStats(id: $id) {
      season
      events
      wins
      topTens
      cuts
      bestFinish
      earnings
    }
  }
`);

/** The explicit, future-only V5 adoption state for a loaded career. */
export const PinPlacementStatusDocument = graphql(`
  query PinPlacementStatus($id: ID!) {
    pinPlacementStatus(id: $id) {
      defaultVersion
      legacyScheduledEvents
      canAdoptV5
    }
  }
`);

/** The weekly Practice Facility decision surface, read without consuming preparation. */
export const CareerTrainingDocument = graphql(`
  query CareerTraining($id: ID!) {
    world(id: $id) { season week hasPendingEvent }
    careerPreparation(id: $id) {
      standingFocus available consumedSeason consumedWeek committedFocus ready
      progress { focus amount }
      rules {
        trainingBaseProgress simulatedBonusProgress totalSimulatedProgress
        trainingFatigue recoveryReduction readinessSupport
      }
    }
    playerFitness(id: $id) {
      fatigue availability
      injury { type severity rehabWeeksRemaining }
    }
    playerDevelopment(id: $id) {
      options { attribute rating potentialHeadroom nextCost remainingSeasonal }
    }
    playerProfile(id: $id) { retired attributes { attribute value } }
    playerTrainingSession(id: $id) {
      id focus season week status nextChallenge score baseProgress bonusProgress bonusSettled
      fatigueBefore fatigueAfter ratingChanges { attribute before after }
      attributeImprovements { attribute delta season }
      challenges { number putting greenside start { x y } target { x y } cupNumber suggestedClub suggestedFamily distance tolerance slope targetLabel landingZone }
      attempts { number score proximity totalDistance holedTarget finalPosition { x y } }
    }
    playerTrainingChallengePlayable(id: $id)
  }
`);

/** Changes the automatic focus only; it never consumes this week's opportunity. */
export const SetStandingPreparationFocusDocument = graphql(`
  mutation SetStandingPreparationFocus($id: ID!, $focus: String!) {
    setStandingPreparationFocus(id: $id, focus: $focus)
  }
`);

/** The backend commits once and reports the actual reward and physical-state changes. */
export const CommitCareerPreparationWithResultDocument = graphql(`
  mutation CommitCareerPreparationWithResult($id: ID!, $focus: String!) {
    commitCareerPreparationWithResult(id: $id, focus: $focus) {
      committed focus season week baseProgress simulatedBonusProgress progressAwarded
      attributeImprovements { attribute delta season }
      fatigueBefore fatigueAfter fatigueChange readinessPending
    }
  }
`);

export const StartPlayerTrainingDocument = graphql(`
  mutation StartPlayerTraining($id: ID!, $focus: String!) {
    startPlayerTraining(id: $id, focus: $focus) { id status season week focus }
  }
`);

export const AbandonPlayerTrainingDocument = graphql(`
  mutation AbandonPlayerTraining($id: ID!, $trainingId: ID!) {
    abandonPlayerTraining(id: $id, trainingId: $trainingId) { id status bonusProgress }
  }
`);

export const PlayerTrainingRangeShotDocument = graphql(`
  mutation PlayerTrainingRangeShot($id: ID!, $trainingId: ID!, $challengeNumber: Int!, $intent: BallStrikeIntentInput!) {
    playerTrainingRangeShot(id: $id, trainingId: $trainingId, challengeNumber: $challengeNumber, intent: $intent) {
      session { id status nextChallenge score bonusProgress bonusSettled }
      attempt { number score proximity totalDistance holedTarget finalPosition { x y } }
      rangeOutcome {
        carry lateral distanceRemaining finalSurface holed
        trace {
          club origin { x y } aimPoint { x y }
          contact { position { x y } surface }
          airbornePath { progress position { x y } height }
          backspinRpm
          groundPath { kind position { x y } heightYards }
          roll { from { x y } to { x y } }
          transition { kind from { x y } to { x y } }
          finalPoint { x y }
        }
      }
    }
  }
`);

/** The one physical hole backing the current greenside training challenge. */
export const PlayerTrainingGreensideHoleDocument = graphql(`
  query PlayerTrainingGreensideHole($id: ID!) {
    playerTrainingGreensideClubs(id: $id) {
      club label nominalCarry normalReach
      families { family available reason shapes { shape available reason } }
    }
    playerTrainingGreensideHole(id: $id) {
      holeNumber par length fairwayHalfWidth greenHalfWidth greenDepth elevationDelta
      hasGreensideBunker hasWater hasTrees pinLateral pinDepth courseType canonicalBiome
      courseFamily courseGeneratorVersion canonicalGeometrySource layoutSeed puttingPolicy
      effectiveWind { x y magnitude unit }
      physicalGreen {
        slopeSamples { position { x y } elevation downhillX downhillY slope }
        contours { elevation points { x y } }
      }
      geometry {
        tee { x y } cup { x y } playableBoundary { x y }
        regions { surface boundary { x y } }
      }
      ball { position { x y } lie }
    }
  }
`);

export const PlayerTrainingPuttDocument = graphql(`
  mutation PlayerTrainingPutt($id: ID!, $trainingId: ID!, $challengeNumber: Int!, $intent: PhysicalPuttIntentInput!) {
    playerTrainingPutt(id: $id, trainingId: $trainingId, challengeNumber: $challengeNumber, intent: $intent) {
      session { id status nextChallenge score bonusProgress bonusSettled }
      attempt { number score proximity totalDistance holedTarget finalPosition { x y } }
      puttOutcome { trajectory { timeSeconds position { x y } speedYardsPerSecond } finalPosition { x y } holed terminalCondition }
    }
  }
`);

/** One-way adoption of corrected flags for future unstarted events only. */
export const AdoptV5PinPlacementDocument = graphql(`
  mutation AdoptV5PinPlacement($id: ID!) {
    adoptV5PinPlacement(id: $id) {
      defaultVersion
      legacyScheduledEvents
      canAdoptV5
    }
  }
`);

/** Current, aggregated career attention. Individual management spokes remain the decision owners. */
export const CareerInboxDocument = graphql(`
  query CareerInbox($id: ID!) {
    careerInbox(id: $id) {
      items {
        kind
        count
      }
    }
  }
`);

/**
 * A completed season's off-season review — the end-of-season moment. `season` omitted reviews the most
 * recently completed season; null when none has completed yet. The headlines include the player's own
 * milestones (split from the wider tour's by `playerGolferId`).
 */
export const SeasonReviewDocument = graphql(`
  query SeasonReview($id: ID!, $season: Int) {
    seasonReview(id: $id, season: $season) {
      season
      rankStart
      rankEnd
      playerGolferId
      stats {
        season
        events
        wins
        topTens
        cuts
        bestFinish
        earnings
      }
      development {
        attribute
        delta
        season
      }
      headlines {
        season
        type
        headline
        prominence
        subjectGolferId
      }
    }
  }
`);

/** The world's Hall-of-Fame inductions (name-enriched), for the legacy view. */
export const HallOfFameDocument = graphql(`
  query HallOfFame($id: ID!) {
    hallOfFame(id: $id) {
      golferId
      name
      nationality
      season
      score
      careerWins
    }
  }
`);

/** The current World Ranking, name-enriched, for the rankings + rivals spokes. */
export const WorldRankingsDocument = graphql(`
  query WorldRankings($id: ID!, $limit: Int) {
    worldRankings(id: $id, limit: $limit) {
      position
      golferId
      name
      nationality
      rankingValue
    }
  }
`);

/** The world Record Book — the current holder of each record (name-enriched). */
export const RecordsDocument = graphql(`
  query Records($id: ID!) {
    records(id: $id) {
      type
      holderGolferId
      holderName
      value
      season
    }
  }
`);

/** The player's fitness — condition, fatigue, availability, and any injury. */
export const PlayerFitnessDocument = graphql(`
  query PlayerFitness($id: ID!) {
    playerFitness(id: $id) {
      availability
      fitness
      fatigue
      canCompete
      canPlayThroughInjury
      injury {
        type
        severity
        rehabWeeksRemaining
      }
    }
  }
`);

/** The player's golfer profile — identity, attributes, ranking, earnings; null when no player. */
export const PlayerProfileDocument = graphql(`
  query PlayerProfile($id: ID!) {
    playerProfile(id: $id) {
      golferId
      firstName
      lastName
      nationality
      age
      archetype
      handedness
      worldRanking
      careerEarnings
      availableFunds
      tour
      events
      wins
      topTens
      retired
      attributes {
        attribute
        value
        potential
      }
    }
  }
`);

/** The player's current development focus (attribute enum names being prioritised). */
export const PlayerDevelopmentFocusDocument = graphql(`
  query PlayerDevelopmentFocus($id: ID!) {
    playerDevelopmentFocus(id: $id)
  }
`);

/** The player's attribute gains from their most recently developed season (end-of-season report). */
export const DevelopmentReportDocument = graphql(`
  query DevelopmentReport($id: ID!) {
    developmentReport(id: $id) {
      attribute
      delta
      season
    }
  }
`);

/** The player's banked Development Points and the cost-curve constants (for previewing spend costs). */
export const PlayerDevelopmentDocument = graphql(`
  query PlayerDevelopment($id: ID!) {
    playerDevelopment(id: $id) {
      points
      pointsPerRating
      costGrowth
      costReference
      options {
        attribute
        rating
        potentialHeadroom
        nextCost
        remainingSeasonal
        purchasable
        blockingReason
      }
    }
  }
`);

/** Spends banked Development Points to raise attributes; returns the new balance. */
export const SpendDevelopmentPointsDocument = graphql(`
  mutation SpendDevelopmentPoints($id: ID!, $raises: [AttributeRaiseInput!]!) {
    spendDevelopmentPoints(id: $id, raises: $raises)
  }
`);

/** The player's achievements: the full catalogue in display order, each with its unlock state. */
export const AchievementsDocument = graphql(`
  query Achievements($id: ID!) {
    achievements(id: $id) {
      id
      category
      categoryLabel
      title
      description
      secret
      unlocked
      seasonUnlocked
    }
  }
`);

/** The player's career records — headline totals, scoring bests, and per-event history. */
export const CareerRecordsDocument = graphql(`
  query CareerRecords($id: ID!) {
    careerRecords(id: $id) {
      summary {
        events
        wins
        majors
        runnerUps
        topTens
        cutsMade
        bestFinish
        lowestRound {
          commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
          scoreToPar
          eventName
          location
          season
          date
          round
        }
        lowestTournament {
          commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
          scoreToPar
          eventName
          location
          season
          date
          round
        }
        careerEarnings
      }
      events {
        eventName
        catalogueId
        location
        prestige
        tier
        tourTier
        appearances
        wins
        bestPosition
        results {
          commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
          season
          date
          position
          scoreToPar
          won
          madeCut
          location
          hostName
          hostRegion
          prize
          fairwaysHit
          fairwaysPossible
          greensInRegulation
          holesPlayed
          putts
          roundScores
        }
      }
    }
  }
`);

/* --- Manage: schedule & availability (skip/enter events, rest the golfer). --- */

/** The player's full reviewable schedule — the manage view's source of truth for entered state. */
export const PlayerScheduleDocument = graphql(`
  query PlayerSchedule($id: ID!) {
    playerSchedule(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      tournamentId
      week
      tier
      prestige
      entered
      name
      location
      courseType
      hostName
      hostRegion
      puttingPolicy
    }
  }
`);

/** The player's season calendar with per-event results — the calendar page's source of truth. */
export const PlayerCalendarDocument = graphql(`
  query PlayerCalendar($id: ID!) {
    playerResting(id: $id)
    playerCalendar(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      tournamentId
      week
      date
      catalogueId
      venueId
      tier
      prestige
      entered
      name
      location
      hostName
      hostRegion
      puttingPolicy
      played
      result {
        winner {
          position
          name
          golferId
          nationality
          score
          madeCut
          earnings
        }
        topThree {
          position
          name
          golferId
          nationality
          score
          madeCut
          earnings
        }
        playerFinish {
          position
          name
          golferId
          nationality
          score
          madeCut
          earnings
        }
      }
    }
  }
`);

/** Skips a specific upcoming event for the player. */
export const SkipEventDocument = graphql(`
  mutation SkipEvent($id: ID!, $tournamentId: Long!) {
    skipEvent(id: $id, tournamentId: $tournamentId)
  }
`);

/** Re-enters a previously skipped event for the player. */
export const EnterEventDocument = graphql(`
  mutation EnterEvent($id: ID!, $tournamentId: Long!) {
    enterEvent(id: $id, tournamentId: $tournamentId)
  }
`);

/** Sets whether the player's golfer is resting (a blanket sit-out). */
export const SetRestingDocument = graphql(`
  mutation SetResting($id: ID!, $resting: Boolean!) {
    setResting(id: $id, resting: $resting)
  }
`);

/** Records the current season's Schedule review without changing any event entry or rest decision. */
export const AcknowledgeScheduleReviewDocument = graphql(`
  mutation AcknowledgeScheduleReview($id: ID!) {
    acknowledgeScheduleReview(id: $id)
  }
`);

/** Records this season's optional Staff review without changing candidates or staffing decisions. */
export const AcknowledgeStaffReviewDocument = graphql(`
  mutation AcknowledgeStaffReview($id: ID!) {
    acknowledgeStaffReview(id: $id)
  }
`);

/** Sets the player's development focus — an ordered list of Attribute enum names. */
export const SetDevelopmentFocusDocument = graphql(`
  mutation SetDevelopmentFocus($id: ID!, $focus: [String!]!) {
    setDevelopmentFocus(id: $id, focus: $focus)
  }
`);

/* --- Manage: equipment (current loadout, owned bag, and upgrade offers). --- */

/** The player's equipment in one request: current loadout, everything owned, and pending upgrade offers. */
export const EquipmentDocument = graphql(`
  query Equipment($id: ID!) {
    playerLoadout(id: $id) {
      name
      category
      brand
      quality
      cost
      forgiveness
      power
      workability
      feel
      fit
    }
    playerEquipment(id: $id) {
      name
      category
      brand
      quality
      cost
      forgiveness
      power
      workability
      feel
      fit
    }
    pendingEquipment(id: $id) {
      name
      category
      brand
      quality
      cost
      forgiveness
      power
      workability
      feel
      fit
    }
    activeEquipmentDeal(id: $id) {
      offerId sponsorId
      brand
      perSeasonRetainer
      signingBonus
      durationSeasons
      gearTier
      gearFit
      seasonsRemaining
    }
    pendingEquipmentDeals(id: $id) {
      offerId sponsorId
      brand
      perSeasonRetainer
      signingBonus
      durationSeasons
      gearTier
      gearFit
      seasonsRemaining
    }
  }
`);

/** Buys a pending equipment upgrade by index (if affordable); auto-equips it. */
export const BuyEquipmentDocument = graphql(`
  mutation BuyEquipment($id: ID!, $index: Int!) {
    buyEquipment(id: $id, index: $index)
  }
`);

/** Signs a pending equipment brand deal by index (pays signing, kits + equips the brand's bag, locks in). */
export const AcceptEquipmentDealDocument = graphql(`
  mutation AcceptEquipmentDeal($id: ID!, $index: Int!) {
    acceptEquipmentDeal(id: $id, index: $index)
  }
`);

/** Switches the loadout to an already-owned item, by category (enum name) and item name. */
export const SelectLoadoutItemDocument = graphql(`
  mutation SelectLoadoutItem($id: ID!, $category: String!, $name: String!) {
    selectLoadoutItem(id: $id, category: $category, name: $name)
  }
`);

/* --- Manage: staff hiring (candidates awaiting a decision). --- */

/** The player's pending staff candidates awaiting a hire decision. */
export const PendingStaffDocument = graphql(`
  query PendingStaff($id: ID!) {
    pendingStaff(id: $id) {
      role
      name
      nationality
      personality
      quality
      hiringCost
      seasonalSalary
    }
  }
`);

/** The player's current support-team roster, for the Manage Staff page. */
export const PlayerStaffDocument = graphql(`
  query PlayerStaff($id: ID!) {
    playerStaff(id: $id) {
      role
      name
      nationality
      personality
      quality
      seasonalSalary
    }
  }
`);

/** Hires a pending staff candidate by index (if affordable). */
export const HireStaffDocument = graphql(`
  mutation HireStaff($id: ID!, $index: Int!) {
    hireStaff(id: $id, index: $index)
  }
`);

/** Releases a current staff member by role (a StaffRole enum name). */
export const ReleaseStaffDocument = graphql(`
  mutation ReleaseStaff($id: ID!, $role: String!) {
    releaseStaff(id: $id, role: $role)
  }
`);

/* --- Manage: sponsorships (offers awaiting a decision). --- */

/** The player's pending sponsorship offers awaiting a decision. */
export const PendingSponsorshipsDocument = graphql(`
  query PendingSponsorships($id: ID!) {
    pendingSponsorships(id: $id) {
      sponsor
      industry
      perSeasonPayment
      signingBonus
      durationSeasons
      grossValue
    }
  }
`);

/** The player's sponsorship book: the concurrency cap and the currently-active signed agreements. */
export const SponsorshipStatusDocument = graphql(`
  query SponsorshipStatus($id: ID!) {
    sponsorshipStatus(id: $id) {
      maxConcurrent
      active {
        sponsor
        industry
        perSeasonPayment
        seasonsRemaining
      }
    }
  }
`);

/** Accepts a pending sponsorship offer by index; returns false when the concurrency cap blocks it. */
export const AcceptSponsorshipDocument = graphql(`
  mutation AcceptSponsorship($id: ID!, $index: Int!) {
    acceptSponsorship(id: $id, index: $index)
  }
`);

/* --- Play: advance the calendar, then play/sim a pending tournament event. --- */

/** Advances at most the requested season; the request id makes a lost response safe to reconcile. */
export const AdvanceSeasonDocument = graphql(`
  mutation AdvanceSeason($id: ID!, $requestId: ID!, $expectedSeason: Int!) {
    advanceSeason(id: $id, requestId: $requestId, expectedSeason: $expectedSeason) {
      requestId startingSeason state completedSeason
    }
  }
`);

/** The backend-owned state of the latest season simulation in this live session. */
export const SeasonAdvanceOperationDocument = graphql(`
  query SeasonAdvanceOperation($id: ID!) {
    seasonAdvanceOperation(id: $id) {
      requestId startingSeason state completedSeason
    }
  }
`);

/** Advances the session one week; pauses at the player's event (hasPendingEvent). */
export const AdvanceWeekDocument = graphql(`
  mutation AdvanceWeek($id: ID!) {
    advanceWeek(id: $id) {
      id
      season
      week
      hasPendingEvent
    }
  }
`);

/** The play state for a pending event: world status, current shot, and leaderboard, in one request. */
export const PlayStateDocument = graphql(`
  query PlayState($id: ID!) {
    world(id: $id) {
      id
      season
      week
      pendingEventPhase
      lastConfirmedReviewTournamentId
      lastConfirmedReviewRound
      hasPendingEvent
      courseGeneratorVersion
    }
    currentSituation(id: $id) {
      holeNumber
      par
      shotNumber
      strokesThisHole
      distanceToPin
      lie
      pinLateral
      minReach
      maxReach
      shotRevision
      aimEnvelope { minX maxX minY maxY }
      guidance {
        safe { x y }
        primary { x y }
        aggressive { x y }
        clubs { club label nominalCarry normalReach families { family available reason shapes { shape available reason } } }
        strategicOptions { role aimPoint { x y } suggestedClub suggestedFamily routeSummary exposureSummary }
      }
      reachable {
        startDistance
        endDistance
        regions {
          surface
          halfWidth
        }
      }
    }
    currentEvent(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      name
      location
      courseType
      hostName
      hostRegion
    }
    eventLeaderboard(id: $id) {
      position
      golfer {
        id
        name nationality compactName
      }
      score
      roundsPlayed
    }
    playerMadeCut(id: $id)
    playerPressure(id: $id)
    playerScorecard(id: $id) {
      roundNumber
      currentHole
      toPar
      totalStrokes
      holes {
        holeNumber
        par
        strokes
      }
    }
    finishedEvent(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      tournamentId catalogueId tournamentName location tourTier prestige courseType hostName hostRegion
      season week scheduledRounds playerGolferId playerName playerPosition tiedPosition won madeCut
      playerScore prize winnerGolferId winnerName winnerScore winningMargin shotsBehindWinner
      cutApplied cutLineScore playoffOutcome milestone
      rounds { number strokes toPar }
      standings { position golferId name nationality score roundsPlayed tied madeCut }
    }
    roundReview(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      tournamentId catalogueId tournamentName location tourTier prestige
      courseType hostName hostRegion formatRounds formatHasCut
      completedRound nextRound remainingRounds holesInNextRound totalRemainingHoles
      standingsLabel playerGolferId roundStrokes roundToPar cumulativeToPar
      position tiedPosition strokesBehind leadMargin cutStatus checkpointState
      completedRounds { roundNumber strokes toPar holes { holeNumber par strokes } }
      leaderboard { position golfer { id name nationality compactName } score roundsPlayed }
    }
  }
`);

/** Completed-round facts for the immersive review; null outside REVIEW. */
export const RoundReviewDocument = graphql(`
  query RoundReview($id: ID!) {
    roundReview(id: $id) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      tournamentId catalogueId tournamentName location tourTier prestige
      courseType hostName hostRegion formatRounds formatHasCut
      completedRound nextRound remainingRounds holesInNextRound totalRemainingHoles
      standingsLabel playerGolferId roundStrokes roundToPar cumulativeToPar
      position tiedPosition strokesBehind leadMargin cutStatus
      checkpointState
      completedRounds { roundNumber strokes toPar holes { holeNumber par strokes } }
      leaderboard { position golfer { id name nationality compactName } score roundsPlayed }
    }
  }
`);

/** Geometry of a hole in the pending event, for the 2D render: current hole by default, or an explicit hole. */
export const PlayingHoleDocument = graphql(`
  query PlayingHole($id: ID!, $hole: Int) {
    playingHole(id: $id, hole: $hole) {
      holeNumber
      par
      length
      fairwayHalfWidth
      greenHalfWidth
      greenDepth
      elevationDelta
      hasGreensideBunker
      hasWater
      hasTrees
      pinLateral
      pinDepth
      courseType
      canonicalBiome
      courseFamily
      courseGeneratorVersion
      canonicalGeometrySource
      layoutSeed
      effectiveWind { x y magnitude unit }
      puttingPolicy
      physicalGreen {
        slopeSamples { position { x y } elevation downhillX downhillY slope }
        contours { elevation points { x y } }
      }
      geometry {
        tee { x y }
        cup { x y }
        playableBoundary { x y }
        regions { surface boundary { x y } }
      }
      ball { position { x y } lie }
    }
  }
`);

/** Plays the current shot with an individual club and literal canonical aim point. */
export const PlayShotDocument = graphql(`
  mutation PlayShot($id: ID!, $intent: BallStrikeIntentInput!) {
    playShot(id: $id, intent: $intent) {
      stale
      outcome {
        finalSurface
        carry
        lateral
        distanceRemaining
        holed
        hazardEntered
        penaltyStrokes
        strokes
        settlement {
          contact { position { x y } surface }
          recoveryPosition { x y }
          recoveryKind
          ball { position { x y } lie }
        }
        trace {
          club
          origin { x y }
          aimPoint { x y }
          contact { position { x y } surface }
          airbornePath { progress position { x y } height }
          backspinRpm
          groundPath { kind position { x y } heightYards }
          roll { from { x y } to { x y } }
          transition { kind from { x y } to { x y } }
          finalPoint { x y }
        }
        physicalPutt { trajectory { timeSeconds position { x y } speedYardsPerSecond } finalPosition { x y } holed terminalCondition }
      }
    }
  }
`);

export const PracticeRangeDocument = graphql(`
  query PracticeRange($id: ID!) {
    practiceRange(id: $id) {
      ballsHit shotRevision aimHalfWidth fieldHalfWidth targetGreenRadius targets { label position { x y } }
      clubs { club label nominalCarry normalReach families { family available reason shapes { shape available reason } } }
      expectedReaches { club family yards }
    }
  }
`);

export const PracticeShotDocument = graphql(`
  mutation PracticeShot($id: ID!, $bayNumber: Int!, $intent: BallStrikeIntentInput!) {
    practiceShot(id: $id, bayNumber: $bayNumber, intent: $intent) {
      ballNumber totalDistance proximity
      outcome {
        carry finalSurface
        trace {
          club origin { x y } aimPoint { x y }
          contact { position { x y } surface }
          airbornePath { progress position { x y } height }
          backspinRpm
          groundPath { kind position { x y } heightYards }
          roll { from { x y } to { x y } }
          transition { kind from { x y } to { x y } }
          finalPoint { x y }
        }
      }
    }
  }
`);

export const PracticePuttingGreenDocument = graphql(`
  query PracticePuttingGreen($id: ID!) {
    practicePuttingGreen(id: $id) {
      shotRevision puttsHit startingPosition { x y } readyPosition { x y }
      restingBalls { number position { x y } }
      footprint { x y }
      cups { number position { x y } }
      physicalGreen {
        slopeSamples { position { x y } elevation downhillX downhillY slope }
        contours { elevation points { x y } }
      }
    }
  }
`);

export const PlacePracticeBallDocument = graphql(`
  mutation PlacePracticeBall($id: ID!, $position: AimPointInput!, $revision: String!) {
    placePracticeBall(id: $id, position: $position, expectedShotRevision: $revision) {
      shotRevision puttsHit startingPosition { x y } readyPosition { x y }
      restingBalls { number position { x y } }
    }
  }
`);

export const CollectPracticeBallsDocument = graphql(`
  mutation CollectPracticeBalls($id: ID!, $revision: String!) {
    collectPracticeBalls(id: $id, expectedShotRevision: $revision) {
      shotRevision puttsHit startingPosition { x y } readyPosition { x y }
      restingBalls { number position { x y } }
    }
  }
`);

export const PracticePhysicalPuttDocument = graphql(`
  mutation PracticePhysicalPutt($id: ID!, $targetCup: Int!, $intent: PhysicalPuttIntentInput!) {
    practicePhysicalPutt(id: $id, targetCup: $targetCup, intent: $intent) {
      ballNumber holedCup
      outcome { trajectory { timeSeconds position { x y } speedYardsPerSecond } finalPosition { x y } holed terminalCondition }
      state {
        shotRevision puttsHit startingPosition { x y } readyPosition { x y }
        restingBalls { number position { x y } }
      }
    }
  }
`);

/** Uses the existing non-spatial putting model from green or fringe. */
export const PlayPuttDocument = graphql(`
  mutation PlayPutt($id: ID!, $expectedShotRevision: String!) {
    playPutt(id: $id, expectedShotRevision: $expectedShotRevision) {
      stale
      outcome {
        finalSurface carry lateral distanceRemaining holed hazardEntered penaltyStrokes strokes
        settlement { contact { position { x y } surface } recoveryPosition { x y } recoveryKind ball { position { x y } lie } }
        trace {
          club origin { x y } aimPoint { x y } contact { position { x y } surface }
          airbornePath { progress position { x y } height }
          backspinRpm
          groundPath { kind position { x y } heightYards }
          roll { from { x y } to { x y } }
          transition { kind from { x y } to { x y } }
          finalPoint { x y }
        }
        physicalPutt { trajectory { timeSeconds position { x y } speedYardsPerSecond } finalPosition { x y } holed terminalCondition }
      }
    }
  }
`);

/** Plays an eligible physical green putt with an independently chosen line and level-ground pace. */
export const PlayPhysicalPuttDocument = graphql(`
  mutation PlayPhysicalPutt($id: ID!, $intent: PhysicalPuttIntentInput!) {
    playPhysicalPutt(id: $id, intent: $intent) {
      stale
      outcome {
        finalSurface carry lateral distanceRemaining holed hazardEntered penaltyStrokes strokes
        settlement { contact { position { x y } surface } recoveryPosition { x y } recoveryKind ball { position { x y } lie } }
        physicalPutt { trajectory { timeSeconds position { x y } speedYardsPerSecond } finalPosition { x y } holed terminalCondition }
      }
    }
  }
`);

/** Sims the current shot; returns the outcome. */
export const SimShotDocument = graphql(`
  mutation SimShot($id: ID!) {
    simShot(id: $id) {
      finalSurface
      carry
      lateral
      distanceRemaining
      holed
      hazardEntered
      penaltyStrokes
      strokes
      settlement {
        contact { position { x y } surface }
        recoveryPosition { x y }
        recoveryKind
        ball { position { x y } lie }
      }
      trace {
        club
        origin { x y }
        aimPoint { x y }
        contact { position { x y } surface }
        airbornePath { progress position { x y } height }
        backspinRpm
        groundPath { kind position { x y } heightYards }
        roll { from { x y } to { x y } }
        transition { kind from { x y } to { x y } }
        finalPoint { x y }
      }
    }
  }
`);

/** Sims the rest of the current hole. */
export const SimHoleDocument = graphql(`
  mutation SimHole($id: ID!) {
    simHole(id: $id)
  }
`);

/** Sims the rest of the current round. */
export const SimRoundDocument = graphql(`
  mutation SimRound($id: ID!) {
    simRound(id: $id)
  }
`);

/** Sims the remainder of the event (all remaining rounds and any playoff). */
export const SimEventDocument = graphql(`
  mutation SimEvent($id: ID!) {
    simEvent(id: $id)
  }
`);

/** Guarded progression from the authoritative review identity. */
export const BeginNextRoundDocument = graphql(`
  mutation BeginNextRound($id: ID!, $expectedTournamentId: Long!, $expectedCompletedRound: Int!) {
    beginNextRound(id: $id, expectedTournamentId: $expectedTournamentId,
                   expectedCompletedRound: $expectedCompletedRound) {
      outcome
      status { id season week hasPendingEvent pendingEventFinished pendingEventPhase
               lastConfirmedReviewTournamentId lastConfirmedReviewRound }
    }
  }
`);

/** Completes the finished event so its result counts and the paused week resumes. */
export const CompleteEventDocument = graphql(`
  mutation CompleteEvent($id: ID!) {
    completeEvent(id: $id) {
      id
      season
      week
      hasPendingEvent
    }
  }
`);

export const GolferProfileDocument = graphql(`
  query GolferProfile($id: ID!, $golferId: ID!) {
    golferProfile(id: $id, golferId: $golferId) {
      golferId name compactName nationality age hometown tour retired handedness
      worldRanking tourStanding tourSeasonPoints tourStandingTied wins majors careerEarnings playingCharacteristics
      partners { brandId name sector }
      recentResults { eventName season week position score madeCut withdrawn earnings }
    }
  }
`);

export const HistoricalResultsDocument = graphql(`
  query HistoricalResults($id: ID!, $season: Int!) {
    historicalResults(id: $id, season: $season) {
      commercialIdentity { catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds }
      tournamentId name season week
      result {
        winner { position golferId name nationality score madeCut earnings }
        topThree { position golferId name nationality score madeCut earnings }
        playerFinish { position golferId name nationality score madeCut earnings }
      }
    }
  }
`);

export const CommercialOverviewDocument = graphql(`
  query CommercialOverview($id: ID!, $golferId: ID) {
    commercialOverview(id: $id, golferId: $golferId) {
      turn weeks standing checkpointPending decisionsAvailable equipmentBrandId
      equipmentHistory { id brandId mechanicalProfile startSeason endSeason annual signing status reason }
      offers { revision deadline status negotiated predecessor terms { id brandId name sector start end weeks annual signing recoverable goals { kind role target bonus } } }
      agreements { revision status satisfaction warningTurn events cuts wins renewals reason releaseRecovery releaseEarned releaseBonus terms { id brandId name sector start end weeks annual signing recoverable goals { kind role target bonus } } }
      notices { id text turn read }
      finance { sporting commercial commercialNet recoveries income expenditure balance ledger { sequence date type amount balance description } }
    }
  }
`);
export const CommercialDecisionDocument = graphql(`
  mutation CommercialDecision($id: ID!, $requestId: ID!, $targetId: ID!, $revision: Int!, $action: String!) {
    commercialDecision(id: $id, requestId: $requestId, targetId: $targetId, revision: $revision, action: $action) { requestId status message }
  }
`);
export const RetryCommercialCheckpointDocument = graphql(`
  mutation RetryCommercialCheckpoint($id: ID!) {
    retryCommercialCheckpoint(id: $id) { requestId status message }
  }
`);

export const CommercialCheckpointDocument = graphql(`
  query CommercialCheckpoint($id: ID!) { commercialCheckpoint(id: $id) { checkpointPending } }
`);

export const TournamentCommercialFields = graphql(`
  fragment TournamentCommercialFields on TournamentCommercialIdentity {
    catalogueId revision fingerprint displayTitle titleBrandId presentingBrandId officialPartnerIds
  }
`);
