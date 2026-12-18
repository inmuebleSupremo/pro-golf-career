import { SponsorshipsView } from "@/components/career/views/sponsorships-view";
export const dynamic = "force-dynamic";
export default async function SponsorshipsPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return <SponsorshipsView id={id} />;
}
