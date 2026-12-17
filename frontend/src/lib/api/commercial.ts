"use client";
import { useRef } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { gqlRequest } from "./graphql-client";
import {
  CommercialCheckpointDocument,
  CommercialOverviewDocument,
  CommercialDecisionDocument,
  RetryCommercialCheckpointDocument,
} from "@/lib/graphql/operations";

export function useCommercial(id: string, golferId?: string) {
  return useQuery({
    queryKey: ["commercial", id, golferId],
    queryFn: () => gqlRequest(CommercialOverviewDocument, { id, golferId }),
    retry: false,
    networkMode: "always",
    staleTime: 0,
  });
}
export function useCommercialDecision(id: string) {
  const cache = useQueryClient();
  const requests = useRef(new Map<string, string>());
  return useMutation({
    mutationFn: async (input: { targetId: string; revision: number; action: string }) => {
      const key = JSON.stringify(input);
      const requestId = requests.current.get(key) ?? crypto.randomUUID();
      requests.current.set(key, requestId);
      const result = await gqlRequest(CommercialDecisionDocument, { id, requestId, ...input });
      if (result.commercialDecision.status === "DURABLE") requests.current.delete(key);
      return result.commercialDecision;
    },
    networkMode: "always",
    onSettled: () => cache.invalidateQueries({ predicate: (q) => q.queryKey.includes(id) }),
  });
}
export function useRetryCommercial(id: string) {
  const cache = useQueryClient();
  return useMutation({
    mutationFn: () => gqlRequest(RetryCommercialCheckpointDocument, { id }),
    networkMode: "always",
    onSettled: () => cache.invalidateQueries({ predicate: (q) => q.queryKey.includes(id) }),
  });
}

/** Persistent shell reads only the application checkpoint marker, never full contracts/ranking/ledger. */
export function useCommercialCheckpoint(id: string) {
  return useQuery({
    queryKey: ["commercial-checkpoint", id],
    queryFn: () => gqlRequest(CommercialCheckpointDocument, { id }),
    retry: false,
    networkMode: "always",
  });
}
