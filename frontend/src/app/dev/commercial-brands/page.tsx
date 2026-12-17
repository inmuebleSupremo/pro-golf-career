import { notFound } from "next/navigation";
import { CommercialBrandPreview } from "@/components/dev/commercial-brand-preview";
export default function CommercialBrandsPage() {
  if (process.env.NODE_ENV !== "development") notFound();
  return <CommercialBrandPreview />;
}
