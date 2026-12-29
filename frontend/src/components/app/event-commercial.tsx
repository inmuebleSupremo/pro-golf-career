import type { TournamentCommercialFieldsFragment } from "@/lib/graphql/generated/graphql";
import { commercialBrand } from "@/lib/commercial/brands";

export type EventCommercialIdentity = Pick<
  TournamentCommercialFieldsFragment,
  "displayTitle" | "titleBrandId" | "presentingBrandId" | "officialPartnerIds"
>;

/** Display only: callers retain the original sporting name for matching, scenes and actions. */
export function eventDisplayName(sportingName: string, identity?: EventCommercialIdentity | null) {
  return identity?.displayTitle ?? sportingName;
}
function name(id: string) {
  return commercialBrand(id)?.name ?? "Commercial partner unavailable";
}
export function eventPresentingCredit(identity?: EventCommercialIdentity | null) {
  return identity?.presentingBrandId ? `Presented by ${name(identity.presentingBrandId)}` : null;
}
export function EventCommercialCredits({
  identity,
  partners = false,
}: {
  identity?: EventCommercialIdentity | null;
  partners?: boolean;
}) {
  if (!identity) return null;
  return (
    <div className="text-muted-foreground min-w-0 text-xs break-words">
      {identity.presentingBrandId ? <p>Presented by {name(identity.presentingBrandId)}</p> : null}
      {partners && (identity.titleBrandId || identity.officialPartnerIds.length > 0) ? (
        <details className="mt-1">
          <summary className="cursor-pointer">Commercial partners</summary>
          {identity.titleBrandId ? (
            <p className="mt-1">Title sponsor: {name(identity.titleBrandId)}</p>
          ) : null}
          {identity.officialPartnerIds.length ? (
            <>
              <p className="mt-1">Official partners</p>
              <ol aria-label="Official partners">
                {identity.officialPartnerIds.map((id) => (
                  <li key={id}>{name(id)}</li>
                ))}
              </ol>
            </>
          ) : null}
        </details>
      ) : null}
    </div>
  );
}
