"use client";

import { useEffect, useId, useRef, useState, type Ref } from "react";
import Image from "next/image";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { format } from "date-fns";
import {
  CalendarDays,
  ChevronLeft,
  ChevronRight,
  Flag,
  Layers3,
  MoreVertical,
  Play,
  Plus,
  Trophy,
} from "lucide-react";

import { Button } from "@/components/ui/button";
import { useSaves } from "@/lib/api/queries";
import { useDeleteSave, useLoadCareer } from "@/lib/api/mutations";
import { isUnauthorized } from "@/lib/api/graphql-client";
import {
  customSaveName,
  featuredAndOtherSaves,
  golferName,
  pageCapacity,
  thumbnailFor,
  tourName,
  type Save,
} from "./my-careers-model";

function formatSavedAt(savedAt: string): string {
  const date = new Date(savedAt);
  return Number.isNaN(date.getTime()) ? "Date unavailable" : format(date, "d MMM yyyy, HH:mm");
}

export function HomeMenu() {
  const router = useRouter();
  const { data, isPending, isError, error } = useSaves();
  const [page, setPage] = useState(0);
  const [capacity, setCapacity] = useState(1);
  const listSpace = useRef<HTMLDivElement>(null);
  const firstCard = useRef<HTMLElement>(null);

  useEffect(() => {
    if (isError && isUnauthorized(error)) {
      router.push("/login");
      router.refresh();
    }
  }, [isError, error, router]);

  const saves: Save[] = data?.listSaves ?? [];
  const { featured, others } = featuredAndOtherSaves(saves);

  useEffect(() => {
    if (isPending || isError || !others.length || !listSpace.current || !firstCard.current) return;
    const measure = () => {
      const area = listSpace.current;
      const card = firstCard.current;
      if (!area || !card) return;
      const style = getComputedStyle(area);
      setCapacity(
        pageCapacity(
          area.clientWidth,
          area.clientHeight,
          card.getBoundingClientRect().height,
          parseFloat(style.rowGap) || 0,
        ),
      );
    };
    measure();
    const observer = typeof ResizeObserver === "undefined" ? null : new ResizeObserver(measure);
    if (observer) {
      observer.observe(listSpace.current);
      observer.observe(firstCard.current);
    }
    window.addEventListener("resize", measure);
    return () => {
      observer?.disconnect();
      window.removeEventListener("resize", measure);
    };
  }, [isPending, isError, others.length]);

  const pageCount = Math.max(1, Math.ceil(others.length / capacity));
  const safePage = Math.min(page, pageCount - 1);
  const visible = others.slice(safePage * capacity, (safePage + 1) * capacity);

  return (
    <div className="my-careers mx-auto flex h-full w-full max-w-[var(--container-page)] min-w-0 flex-col px-4 pb-3 sm:px-6 sm:pb-5">
      <header className="relative -mx-4 mb-3 flex h-28 shrink-0 items-center overflow-hidden px-4 sm:-mx-6 sm:mb-4 sm:px-6 2xl:h-32">
        <Image
          src="/scenes/parkland-2.jpg"
          alt=""
          fill
          priority
          sizes="100vw"
          className="object-cover object-center"
        />
        <div className="from-background via-background/80 sm:via-background/70 absolute inset-0 bg-gradient-to-r to-transparent" />
        <div className="relative flex w-full min-w-0 items-center justify-between gap-3">
          <div className="min-w-0">
            <h1 className="text-2xl font-bold tracking-tight sm:text-3xl">My Careers</h1>
            <p className="text-muted-foreground mt-1 max-w-xl text-xs sm:text-sm">
              Continue a saved career, manage your careers, or start a new one.
            </p>
          </div>
          <Button asChild size="lg" className="shrink-0">
            <Link href="/new">
              <Plus className="size-4" aria-hidden="true" />
              New career
            </Link>
          </Button>
        </div>
      </header>
      {isPending ? (
        <HomeSkeleton />
      ) : isError ? (
        isUnauthorized(error) ? null : (
          <p role="alert" className="text-destructive text-sm">
            Couldn&apos;t load your saves. Try again.
          </p>
        )
      ) : saves.length === 0 ? (
        <FirstCareer />
      ) : (
        <>
          {featured ? <ContinueCard save={featured} /> : null}
          <section
            aria-labelledby="saved-careers-heading"
            className="mt-3 flex min-h-0 min-w-0 flex-1 flex-col sm:mt-4"
          >
            <div className="mb-2 flex shrink-0 items-center justify-between gap-3">
              <h2
                id="saved-careers-heading"
                className="flex items-center gap-2 text-base font-semibold sm:text-lg"
              >
                <Layers3 className="text-primary size-5" aria-hidden="true" />
                Saved Careers
              </h2>
              <span className="text-muted-foreground text-xs sm:text-sm">
                {others.length} {others.length === 1 ? "save" : "saves"}
              </span>
            </div>
            {others.length ? (
              <>
                <div
                  ref={listSpace}
                  className="career-list-space grid min-h-0 min-w-0 flex-1 auto-rows-min grid-cols-1 content-start gap-2 min-[800px]:grid-cols-2 sm:gap-3"
                >
                  {visible.map((save, index) => (
                    <SavedCard
                      key={save.saveId}
                      save={save}
                      cardRef={index === 0 ? firstCard : undefined}
                    />
                  ))}
                </div>
                <nav
                  aria-label="Saved career pages"
                  className="mt-2 flex shrink-0 items-center justify-center gap-4 sm:mt-3"
                >
                  <Button
                    variant="secondary"
                    size="icon"
                    aria-label="Previous page"
                    disabled={safePage === 0}
                    onClick={() => setPage(safePage - 1)}
                  >
                    <ChevronLeft className="size-4" aria-hidden="true" />
                  </Button>
                  <span className="text-muted-foreground text-xs tabular-nums sm:text-sm">
                    Page {safePage + 1} of {pageCount}
                  </span>
                  <Button
                    variant="secondary"
                    size="icon"
                    aria-label="Next page"
                    disabled={safePage >= pageCount - 1}
                    onClick={() => setPage(safePage + 1)}
                  >
                    <ChevronRight className="size-4" aria-hidden="true" />
                  </Button>
                </nav>
              </>
            ) : (
              <p className="text-muted-foreground text-sm">
                Your other saved careers will appear here.
              </p>
            )}
          </section>
        </>
      )}
    </div>
  );
}

function CareerFacts({ save }: { save: Save }) {
  const tour = tourName(save);
  const hasGolferName = Boolean(save.playerName?.trim());
  if (!tour && !hasGolferName) return null;
  return (
    <div className="text-muted-foreground flex min-w-0 flex-wrap items-center gap-x-3 gap-y-0.5 text-xs sm:text-sm">
      {tour ? (
        <span className="flex items-center gap-1">
          <Trophy className="text-primary size-3.5" aria-hidden="true" />
          {tour}
        </span>
      ) : null}
      {hasGolferName ? (
        <>
          <span className="flex items-center gap-1">
            <CalendarDays className="size-3.5" aria-hidden="true" />
            Season {save.season}
          </span>
          <span className="flex items-center gap-1">
            <Flag className="size-3.5" aria-hidden="true" />
            Week {save.week}
          </span>
        </>
      ) : null}
    </div>
  );
}

function SaveCaption({ save }: { save: Save }) {
  const custom = customSaveName(save);
  return (
    <p
      className="text-subtle-foreground min-w-0 truncate text-xs"
      title={`${save.saveId === "autosave" ? "Recovery autosave" : "Named save"}${custom ? ` · ${custom}` : ""} · ${formatSavedAt(save.savedAt)}`}
    >
      {save.saveId === "autosave" ? "Recovery autosave" : "Named save"}
      {custom ? ` · ${custom}` : ""} · {formatSavedAt(save.savedAt)}
    </p>
  );
}

function ContinueCard({ save }: { save: Save }) {
  return (
    <section
      aria-label="Continue playing"
      className="border-primary bg-surface relative grid min-h-36 shrink-0 grid-cols-[5.5rem_minmax(0,1fr)] rounded-xl border shadow-[var(--shadow-md)] sm:grid-cols-[12rem_minmax(0,1fr)_auto]"
    >
      <div className="relative min-h-full overflow-hidden">
        <Image
          src="/scenes/my-careers/continue-golf-locker.webp"
          alt=""
          fill
          priority
          sizes="(max-width: 640px) 90px, 192px"
          className="object-cover object-right"
        />
        <div className="to-surface/75 absolute inset-0 bg-gradient-to-r from-transparent" />
      </div>
      <div className="flex min-w-0 flex-col justify-center gap-1 py-3 pr-2 sm:gap-1.5 sm:py-4 sm:pr-4">
        <p className="text-primary text-[0.6875rem] font-bold tracking-wider uppercase">
          Continue playing · {save.saveId === "autosave" ? "Autosave" : "Latest save"}
        </p>
        <h2 className="truncate text-lg font-bold sm:text-2xl" title={golferName(save)}>
          {golferName(save)}
        </h2>
        <CareerFacts save={save} />
        <SaveCaption save={save} />
        <div className="mt-1 flex min-w-0 flex-wrap items-center gap-2 sm:hidden">
          <ResumeButton compatible={save.compatible} saveId={save.saveId} label="Continue" />
          <SaveActions save={save} />
        </div>
      </div>
      <div className="border-divider hidden items-center gap-2 border-l px-4 sm:flex">
        <ResumeButton compatible={save.compatible} saveId={save.saveId} label="Continue" />
        <SaveActions save={save} />
      </div>
    </section>
  );
}

function SavedCard({ save, cardRef }: { save: Save; cardRef?: Ref<HTMLElement> }) {
  return (
    <article
      ref={cardRef}
      className="border-border bg-surface relative flex h-36 min-w-0 gap-3 rounded-xl border p-3 shadow-[var(--shadow-sm)] sm:h-40 sm:gap-4"
    >
      <div className="relative w-18 shrink-0 overflow-hidden rounded-md sm:w-24">
        <Image
          src={thumbnailFor(save)}
          alt=""
          fill
          sizes="(max-width: 640px) 72px, 96px"
          className="object-cover"
        />
      </div>
      <div className="flex min-w-0 flex-1 flex-col justify-between gap-1">
        <div className="min-w-0 pr-8">
          <h3 className="truncate text-base font-semibold sm:text-lg" title={golferName(save)}>
            {golferName(save)}
          </h3>
          <CareerFacts save={save} />
          <SaveCaption save={save} />
        </div>
        <ResumeButton compatible={save.compatible} saveId={save.saveId} label="Resume" variant="secondary" fullWidth />
      </div>
      <div className="absolute top-2 right-2">
        <SaveActions save={save} />
      </div>
    </article>
  );
}

function ResumeButton({
  compatible,
  saveId,
  label,
  variant,
  fullWidth = false,
}: {
  compatible?: boolean;
  saveId: string;
  label: string;
  variant?: "secondary";
  fullWidth?: boolean;
}) {
  const router = useRouter();
  const load = useLoadCareer();
  const [failed, setFailed] = useState(false);
  async function onResume() {
    setFailed(false);
    try {
      const sessionId = await load.mutateAsync(saveId);
      router.push(`/career/${sessionId}`);
    } catch (err) {
      if (isUnauthorized(err)) {
        router.push("/login");
        router.refresh();
      } else setFailed(true);
    }
  }
  return (
    <div className={fullWidth ? "flex w-full flex-col" : "flex flex-col"}>
      <Button
        variant={variant}
        size="sm"
        className={fullWidth ? "w-full" : undefined}
        onClick={onResume}
        disabled={load.isPending || compatible === false}
      >
        <Play className="size-4" aria-hidden="true" />
        {compatible === false ? "Incompatible save — preserved" : load.isPending ? "Opening…" : label}
      </Button>
      {failed ? (
        <span role="alert" className="text-destructive text-xs">
          Couldn&apos;t open
        </span>
      ) : null}
    </div>
  );
}

function SaveActions({ save }: { save: Save }) {
  const router = useRouter();
  const remove = useDeleteSave();
  const dialogId = useId();
  const [open, setOpen] = useState(false);
  const [confirming, setConfirming] = useState(false);
  const menuTrigger = useRef<HTMLButtonElement>(null);
  const cancelAction = useRef<HTMLButtonElement>(null);
  const dialogAction = useRef<HTMLButtonElement>(null);
  useEffect(() => {
    if (confirming) dialogAction.current?.focus();
  }, [confirming]);
  function closeDialog() {
    setConfirming(false);
    menuTrigger.current?.focus();
  }
  async function onDelete() {
    try {
      await remove.mutateAsync(save.saveId);
      setConfirming(false);
      setOpen(false);
    } catch (err) {
      if (isUnauthorized(err)) {
        router.push("/login");
        router.refresh();
      }
    }
  }
  return (
    <>
      <div
        className="relative"
        onKeyDown={(event) => {
          if (event.key === "Escape") setOpen(false);
        }}
      >
        <Button
          ref={menuTrigger}
          variant="ghost"
          size="icon"
          className="max-sm:h-[var(--control-lg)] max-sm:w-[var(--control-lg)]"
          aria-label={`More actions for ${golferName(save)}`}
          aria-expanded={open}
          aria-haspopup="menu"
          onClick={() => setOpen(!open)}
        >
          <MoreVertical className="size-4" aria-hidden="true" />
        </Button>
        {open ? (
          <div
            role="menu"
            className="border-border bg-surface-elevated absolute right-0 bottom-full z-[var(--z-popover)] w-64 max-w-[calc(100vw-2rem)] rounded-md border p-2 shadow-[var(--shadow-md)]"
          >
            <p className="px-2 text-sm font-medium break-words">{golferName(save)}</p>
            <p className="text-muted-foreground mt-1 px-2 text-xs break-words">
              {save.saveId === "autosave" ? "Recovery autosave" : "Named save"}
              {customSaveName(save) ? ` · ${customSaveName(save)}` : ""} ·{" "}
              {formatSavedAt(save.savedAt)}
            </p>
            <button
              role="menuitem"
              className="hover:bg-surface mt-2 w-full rounded-sm px-2 py-2 text-left text-sm"
              onClick={() => {
                setOpen(false);
                setConfirming(true);
              }}
            >
              Delete save
            </button>
          </div>
        ) : null}
      </div>
      {confirming ? (
        <div
          className="bg-background/80 fixed inset-0 z-[var(--z-backdrop)] grid place-items-center p-4"
          onKeyDown={(event) => {
            if (event.key === "Escape") {
              event.preventDefault();
              closeDialog();
            } else if (event.key === "Tab") {
              event.preventDefault();
              if (!remove.isPending && document.activeElement === dialogAction.current) {
                cancelAction.current?.focus();
              } else {
                dialogAction.current?.focus();
              }
            }
          }}
        >
          <div
            role="alertdialog"
            aria-modal="true"
            aria-labelledby={`${dialogId}-title`}
            aria-describedby={`${dialogId}-description`}
            className="border-border bg-surface-elevated w-full max-w-sm rounded-xl border p-5 shadow-[var(--shadow-lg)]"
          >
            <h2 id={`${dialogId}-title`} className="text-lg font-semibold">
              Delete save permanently?
            </h2>
            <p id={`${dialogId}-description`} className="text-muted-foreground mt-2 text-sm">
              {golferName(save)} · {save.saveId === "autosave" ? "Recovery autosave" : "Named save"}
              . This cannot be undone.
            </p>
            {save.saveId === "autosave" ? (
              <p className="text-warning mt-2 text-sm">
                Deleting this recovery save also clears its stored recovery history.
              </p>
            ) : null}
            {remove.isError ? (
              <p role="alert" className="text-destructive mt-2 text-sm">
                Couldn&apos;t delete
              </p>
            ) : null}
            <div className="mt-4 flex justify-end gap-2">
              <Button
                ref={cancelAction}
                variant="ghost"
                size="sm"
                onClick={closeDialog}
                disabled={remove.isPending}
              >
                Cancel
              </Button>
              <Button
                ref={dialogAction}
                variant="destructive"
                size="sm"
                onClick={onDelete}
                disabled={remove.isPending}
              >
                {remove.isPending ? "Deleting…" : "Delete"}
              </Button>
            </div>
          </div>
        </div>
      ) : null}
    </>
  );
}

function FirstCareer() {
  return (
    <div className="flex min-h-0 flex-1 items-center justify-center">
      <div className="border-border bg-surface flex max-w-md flex-col items-center gap-4 rounded-xl border px-6 py-8 text-center shadow-[var(--shadow-md)]">
        <h2 className="text-xl font-bold">Start your first career</h2>
        <p className="text-muted-foreground text-sm">
          Create a golfer and guide them from the Development Tour toward a legacy.
        </p>
        <Button asChild size="lg">
          <Link href="/new">
            <Plus className="size-4" aria-hidden="true" />
            Create your golfer
          </Link>
        </Button>
      </div>
    </div>
  );
}

function HomeSkeleton() {
  return (
    <div aria-hidden="true" className="flex flex-col gap-4">
      <div className="border-border bg-surface h-36 animate-pulse rounded-xl border" />
      <div className="border-border bg-surface h-40 animate-pulse rounded-xl border" />
    </div>
  );
}
