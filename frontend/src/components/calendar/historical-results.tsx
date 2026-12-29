"use client";
import { EventCommercialCredits, eventDisplayName } from "@/components/app/event-commercial";

import { useQuery } from "@tanstack/react-query";
import { gqlRequest } from "@/lib/api/graphql-client";
import { HistoricalResultsDocument } from "@/lib/graphql/operations";
import { GolferName } from "@/components/career/golfer-profile";
import { formatScore } from "@/lib/career/labels";

/** A read-only mode of the existing calendar, not a second career/statistics system. */
export function HistoricalResults({ id, season }: { id: string; season: number }) {
  const query = useQuery({
    queryKey: ["historical-results", id, season],
    queryFn: () => gqlRequest(HistoricalResultsDocument, { id, season }),
    retry: false,
    networkMode: "always",
  });
  if (query.isPending) return <p role="status">Loading retained results…</p>;
  if (query.isError)
    return (
      <p role="alert">
        Historical results are unavailable. Select the current season to return to your schedule.
      </p>
    );
  const events = query.data?.historicalResults ?? [];
  return (
    <section
      className="border-border bg-surface rounded-lg border p-4"
      aria-label={`Season ${season} historical results`}
    >
      <h2 className="text-lg font-semibold">Season {season} results</h2>
      <p className="text-muted-foreground mt-1 text-sm">
        Recorded top finishers. Select a golfer to view their current retained profile.
      </p>
      {!events.length ? (
        <p className="text-muted-foreground mt-4 text-sm">No retained tournament results.</p>
      ) : (
        <ul className="divide-border mt-4 divide-y">
          {events.map((event) => (
            <li key={event.tournamentId} className="grid gap-3 py-4 sm:grid-cols-2">
              <div className="min-w-0">
                <h3 className="font-medium break-words">{eventDisplayName(event.name, event.commercialIdentity)}</h3>
                <EventCommercialCredits identity={event.commercialIdentity} partners />
                {event.week != null ? (
                  <p className="text-muted-foreground text-xs">Week {event.week}</p>
                ) : null}
              </div>
              <ol className="flex min-w-0 flex-col gap-2 text-sm">
                {event.result.topThree.map((finish) => (
                  <li
                    key={finish.golferId ?? finish.position}
                    className="flex items-center justify-between gap-3"
                  >
                    <span className="inline-flex min-w-0 items-center gap-2">
                      <span className="text-muted-foreground font-mono">{finish.position}.</span>
                      <GolferName
                        golferId={finish.golferId}
                        name={finish.name}
                        nationality={finish.nationality}
                      />
                    </span>
                    <span className="shrink-0 font-mono">{formatScore(finish.score)}</span>
                  </li>
                ))}
              </ol>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
