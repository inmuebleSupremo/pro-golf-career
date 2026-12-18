"use client";
import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
  type ReactNode,
} from "react";
import { useQuery } from "@tanstack/react-query";
import { X } from "lucide-react";
import { gqlRequest } from "@/lib/api/graphql-client";
import { GolferProfileDocument } from "@/lib/graphql/operations";
import { formatMoney, tourTierLabel } from "@/lib/career/labels";
import { BrandLogo } from "@/components/app/brand-logo";
import { NationalityFlag } from "./nationality-flag";

const ProfileContext = createContext<((id: string) => void) | null>(null);

/** One modal per career shell. Selecting a name performs only a lazy, owner-scoped query. */
export function GolferProfileProvider({ id, children }: { id: string; children: ReactNode }) {
  const [selected, setSelected] = useState<string | null>(null);
  const origin = useRef<HTMLElement | null>(null);
  const dialog = useRef<HTMLDialogElement>(null);
  const closeButton = useRef<HTMLButtonElement>(null);
  const open = useCallback((golferId: string) => {
    origin.current = document.activeElement instanceof HTMLElement ? document.activeElement : null;
    setSelected(golferId);
  }, []);
  const close = useCallback(() => setSelected(null), []);
  const query = useQuery({
    queryKey: ["golfer-profile", id, selected],
    queryFn: () => gqlRequest(GolferProfileDocument, { id, golferId: selected! }),
    enabled: selected !== null,
    retry: false,
    networkMode: "always",
    staleTime: 0,
  });
  useEffect(() => {
    const node = dialog.current;
    if (!node) return;
    if (selected !== null && !node.open) {
      node.showModal();
      node.scrollTop = 0;
      closeButton.current?.focus();
    }
    if (selected === null && node.open) {
      node.close();
      origin.current?.focus();
    }
  }, [selected]);
  const profile = query.data?.golferProfile;
  return (
    <ProfileContext.Provider value={open}>
      {children}
      <dialog
        ref={dialog}
        aria-labelledby="golfer-profile-title"
        aria-modal="true"
        onCancel={(event) => {
          event.preventDefault();
          close();
        }}
        className="border-border bg-surface text-foreground backdrop:bg-background/80 m-auto max-h-[90dvh] w-[calc(100vw-2rem)] max-w-2xl overflow-y-auto rounded-xl border p-5 shadow-[var(--shadow-lg)] sm:p-6"
      >
        <div className="mb-4 flex items-start justify-between gap-4">
          <h2 id="golfer-profile-title" className="min-w-0 text-xl font-bold break-words">
            {profile?.name ?? "Golfer profile"}
          </h2>
          <button
            ref={closeButton}
            type="button"
            onClick={close}
            aria-label="Close golfer profile"
            className="text-muted-foreground hover:bg-surface-3 focus-visible:outline-ring grid size-8 shrink-0 place-items-center rounded-md focus-visible:outline-2"
          >
            <X className="size-5" aria-hidden="true" />
          </button>
        </div>
        {query.isFetching && !profile ? (
          <p role="status">Loading golfer profile…</p>
        ) : query.isError ? (
          <p role="alert">
            This golfer’s profile is unavailable. Close the profile to return to your event.
          </p>
        ) : !profile ? (
          <p>No retained golfer profile is available.</p>
        ) : (
          <>
            <div className="text-muted-foreground flex flex-wrap items-center gap-3 text-sm">
              <NationalityFlag nationality={profile.nationality} showLabel />
              <span>Age {profile.age}</span>
              <span>
                {profile.retired
                  ? "Retired"
                  : profile.tour
                    ? `${tourTierLabel(profile.tour)} Tour`
                    : "No current tour"}
              </span>
            </div>
            <dl className="border-border mt-5 grid grid-cols-2 gap-4 border-y py-4 text-sm sm:grid-cols-3">
              <Fact label="Hometown" value={profile.hometown ?? "Unavailable"} />
              <Fact
                label="Handedness"
                value={profile.handedness === "LEFT" ? "Left-handed" : "Right-handed"}
              />
              <Fact
                label="World ranking"
                value={profile.worldRanking ? `#${profile.worldRanking}` : "Unranked"}
                hint="Rolling 2-year ranking points"
              />
              <Fact
                label={
                  profile.tour && !profile.retired
                    ? `${tourTierLabel(profile.tour)} Tour season standing`
                    : "Tour season standing"
                }
                value={
                  profile.tourStanding
                    ? `${profile.tourStandingTied ? "T" : "#"}${profile.tourStanding}`
                    : "—"
                }
                hint={
                  profile.retired || !profile.tour
                    ? "No current tour standing"
                    : profile.tourSeasonPoints
                      ? `${profile.tourSeasonPoints} season points${profile.tourStandingTied ? " · Tied on points" : ""}`
                      : "No season points yet"
                }
              />
              <Fact label="Career victories" value={String(profile.wins)} />
              <Fact label="Major victories" value={String(profile.majors)} />
              <Fact label="Tournament earnings" value={formatMoney(profile.careerEarnings)} />
              {profile.partners?.length ? (
                <div className="col-span-full">
                  <p className="text-muted-foreground text-xs">General commercial partners</p>
                  <ul className="flex flex-wrap gap-3">
                    {profile.partners.map((p) => (
                      <li className="min-w-0 break-words" key={p.brandId}>
                        <BrandLogo
                          decorative
                          brandId={p.brandId}
                          format="symbol"
                          className="bg-foreground text-background max-w-10 rounded-lg p-1"
                        />
                        {p.name}
                      </li>
                    ))}
                  </ul>
                </div>
              ) : null}
            </dl>
            <h3 className="mt-5 text-sm font-semibold">Playing characteristics</h3>
            <p className="text-muted-foreground mt-2 text-sm">
              {profile.playingCharacteristics.join(" · ")}
            </p>
            <h3 className="mt-5 text-sm font-semibold">Recent results</h3>
            {profile.recentResults.length ? (
              <ul className="divide-border mt-2 divide-y text-sm">
                {profile.recentResults.map((result, index) => (
                  <li
                    key={`${result.season}-${result.week}-${index}`}
                    className="flex items-start justify-between gap-4 py-3"
                  >
                    <span className="min-w-0 break-words">
                      {result.eventName}
                      <small className="text-muted-foreground block">
                        Season {result.season}
                        {result.week != null ? ` · Week ${result.week}` : ""}
                      </small>
                    </span>
                    <span className="shrink-0 font-mono">
                      {result.withdrawn ? (
                        "WD"
                      ) : (
                        <>
                          {!result.madeCut ? "MC" : `#${result.position}`} ·{" "}
                          {result.score === 0
                            ? "E"
                            : result.score > 0
                              ? `+${result.score}`
                              : result.score}
                        </>
                      )}
                    </span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="text-muted-foreground mt-2 text-sm">No recorded tournament results.</p>
            )}
          </>
        )}
      </dialog>
    </ProfileContext.Provider>
  );
}
function Fact({ label, value, hint }: { label: string; value: string; hint?: string }) {
  return (
    <div>
      <dt className="text-muted-foreground text-xs">{label}</dt>
      <dd className="mt-1 font-medium break-words">{value}</dd>
      {hint ? <dd className="text-muted-foreground mt-1 text-xs">{hint}</dd> : null}
    </div>
  );
}

/** Reused by all competitive row formats; no mutation, navigation or separate per-screen profile. */
export function GolferName({
  golferId,
  name,
  nationality,
  className = "",
}: {
  golferId?: string | null;
  name: string;
  nationality?: string | null;
  className?: string;
}) {
  const open = useContext(ProfileContext);
  const contents = (
    <>
      <NationalityFlag nationality={nationality} />
      <span className="min-w-0 truncate">{name}</span>
    </>
  );
  return open && golferId ? (
    <button
      type="button"
      onClick={(event) => {
        event.stopPropagation();
        open(golferId);
      }}
      aria-label={`View ${name} profile`}
      className={`focus-visible:outline-ring decoration-border inline-flex max-w-full cursor-pointer items-center gap-2 text-left align-middle underline decoration-dotted underline-offset-4 hover:decoration-current focus-visible:outline-2 ${className}`}
    >
      {contents}
    </button>
  ) : (
    <span className={`inline-flex max-w-full items-center gap-2 align-middle ${className}`}>
      {contents}
    </span>
  );
}

/** Subject-linked prose uses the same modal without parsing a golfer name from a headline. */
export function GolferProfileTrigger({
  golferId,
  children,
}: {
  golferId?: string | null;
  children: ReactNode;
}) {
  const open = useContext(ProfileContext);
  return open && golferId ? (
    <button
      type="button"
      className="focus-visible:outline-ring decoration-border max-w-full cursor-pointer text-left underline decoration-dotted underline-offset-4 hover:decoration-current focus-visible:outline-2"
      aria-label="View news subject golfer profile"
      onClick={() => open(golferId)}
    >
      {children}
    </button>
  ) : (
    <>{children}</>
  );
}
