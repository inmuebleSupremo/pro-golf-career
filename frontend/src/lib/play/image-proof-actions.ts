import type {
  BallStrikeIntentInput,
  PhysicalPuttIntentInput,
} from "@/lib/graphql/generated/graphql";
import type { Outcome } from "@/components/play/play-shared";

export type ProofSubmission = { outcome: Outcome | null; stale: boolean };
/** Optional transport only. Normal Play Mode continues using its career hooks. */
export interface ImageProofActions {
  strike(intent: BallStrikeIntentInput): Promise<ProofSubmission>;
  putt(intent: PhysicalPuttIntentInput): Promise<ProofSubmission>;
  simShot(): Promise<ProofSubmission>;
  /** Apply returned live state only AFTER Play Mode snapshots the originating shot context. */
  commit(): void;
  exit(): Promise<void>;
  onComplete(): void;
  complete: boolean;
}
