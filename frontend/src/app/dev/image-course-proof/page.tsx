import { notFound } from "next/navigation";
import { ImageCourseProof } from "@/components/play/image-course-proof";

export const dynamic = "force-dynamic";
export default function ImageCourseProofPage() {
  if (process.env.PROGOLF_IMAGE_COURSE_PROOF !== "true") notFound();
  return <ImageCourseProof />;
}
