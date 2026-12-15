import { NextResponse } from "next/server";
import { backendImageCourseProof, backendRefresh } from "@/lib/auth/backend";
import { clearAuthCookies, readAuthCookies, setAccessCookie } from "@/lib/auth/cookies";

export const dynamic = "force-dynamic";

/** Same-origin BFF, existing JWT/refresh boundary, and explicit proof-only runtime opt-in. */
export async function POST(request: Request) {
  if (process.env.PROGOLF_IMAGE_COURSE_PROOF !== "true") return new Response(null, { status: 404 });
  const origin = request.headers.get("origin");
  if (origin) {
    try {
      // Standalone/reverse-proxy requests may carry an internal Request.url host.
      const host =
        request.headers.get("x-forwarded-host")?.split(",")[0].trim() ??
        request.headers.get("host") ??
        new URL(request.url).host;
      if (new URL(origin).host !== host) return new Response(null, { status: 403 });
    } catch {
      return new Response(null, { status: 403 });
    }
  }
  let command: {
    action: string;
    sessionId?: string;
    scenario?: string;
    intent?: unknown;
    expectedShotRevision?: string;
  };
  try {
    command = await request.json();
  } catch {
    return NextResponse.json({ message: "Invalid proof request" }, { status: 400 });
  }
  const { action, sessionId } = command;
  if (
    !["start", "state", "exit", "shot", "putt", "sim-shot"].includes(action) ||
    (action !== "start" && !/^[0-9a-f-]{36}$/i.test(sessionId ?? ""))
  )
    return NextResponse.json({ message: "Invalid proof command" }, { status: 400 });
  const path =
    action === "start"
      ? ""
      : `/${sessionId}` + (["shot", "putt", "sim-shot"].includes(action) ? `/${action}` : "");
  const method = action === "state" ? "GET" : action === "exit" ? "DELETE" : "POST";
  const body =
    action === "start"
      ? { scenario: command.scenario ?? "TEE" }
      : action === "sim-shot"
        ? { expectedShotRevision: command.expectedShotRevision }
        : command.intent;
  const cookies = await readAuthCookies();
  let token: string | null | undefined = cookies.accessToken,
    refreshed: string | null = null;
  const unauthorized = () => {
    const result = NextResponse.json(
      { message: "Sign in to use the development proof; no career is required." },
      { status: 401 },
    );
    clearAuthCookies(result);
    return result;
  };
  try {
    if (!token && cookies.refreshToken) {
      refreshed = await backendRefresh(cookies.refreshToken);
      token = refreshed;
    }
    if (!token) return unauthorized();
    let response = await backendImageCourseProof(token, path, method, body);
    if (response.status === 401 && !refreshed && cookies.refreshToken) {
      refreshed = await backendRefresh(cookies.refreshToken);
      if (refreshed) response = await backendImageCourseProof(refreshed, path, method, body);
    }
    if (response.status === 401) return unauthorized();
    const result = new NextResponse(response.status === 204 ? null : await response.text(), {
      status: response.status,
      headers: { "content-type": "application/json", "cache-control": "no-store" },
    });
    if (refreshed) setAccessCookie(result, refreshed);
    return result;
  } catch {
    return NextResponse.json(
      { message: "Proof backend unavailable. Check the explicit profile/flag and retry." },
      { status: 502 },
    );
  }
}
