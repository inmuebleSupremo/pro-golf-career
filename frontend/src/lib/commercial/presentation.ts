/** Display labels only. Commercial rules and monetary values remain server-owned. */
const sectors: Record<string, string> = {
  "01-golf-equipment": "Golf equipment",
  "02-sportswear-apparel": "Sportswear and apparel",
  "03-automotive": "Automotive",
  "04-financial-services": "Banking and financial services",
  "05-luxury-goods-timepieces": "Luxury goods and timepieces",
  "06-travel-hospitality": "Travel and hospitality",
  "07-technology-telecommunications": "Technology and telecommunications",
  "08-food-beverages": "Food and beverages",
  "09-industrial-energy": "Industrial and energy",
};

const outcomes: Record<string, string> = {
  OPEN: "Open",
  ACCEPTED: "Accepted",
  DECLINED: "Declined",
  WITHDRAWN: "Withdrawn by sponsor",
  INCOMPATIBLE: "Unavailable: conflicting commitment",
  EXPIRED: "Expired",
  VOLUNTARY: "Released by player",
  BREACH: "Contractual breach",
  PERFORMANCE: "Ended after performance reviews",
  RETIREMENT: "Closed on retirement",
  ACTIVE: "Active",
  PENDING: "Signed — starts later",
  CLOSED: "Closed",
  OPENING_BALANCE: "Opening funds (not income)",
  PRIZE_MONEY: "Tournament prize money",
  SPONSORSHIP_INCOME: "Sponsorship retainer",
  SPONSORSHIP_BONUS: "Sponsorship performance bonus",
  SPONSORSHIP_SIGNING: "Sponsorship signing payment",
  COMMERCIAL_RECOVERY: "Signing-payment recovery",
};

function words(value: string) {
  const text = value.replace(/^\d+-/, "").replaceAll(/[-_]/g, " ").toLowerCase();
  return text.charAt(0).toUpperCase() + text.slice(1);
}
export function commercialSectorLabel(value: string) {
  return sectors[value] ?? words(value);
}
export function commercialOutcomeLabel(value: string) {
  return outcomes[value] ?? words(value);
}
