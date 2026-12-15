import { afterEach, beforeEach, describe, it, expect, vi } from "vitest";
const mocks = vi.hoisted(() => ({
  backend: vi.fn(),
  refresh: vi.fn(),
  read: vi.fn(),
  clear: vi.fn(),
  set: vi.fn(),
}));
vi.mock("@/lib/auth/backend", () => ({
  backendImageCourseProof: mocks.backend,
  backendRefresh: mocks.refresh,
}));
vi.mock("@/lib/auth/cookies", () => ({
  readAuthCookies: mocks.read,
  clearAuthCookies: mocks.clear,
  setAccessCookie: mocks.set,
}));
import { POST } from "./route";
function request(body: object, origin = "http://localhost:3000") {
  return new Request("http://localhost:3000/api/dev/image-course-proof", {
    method: "POST",
    headers: { "content-type": "application/json", origin },
    body: JSON.stringify(body),
  });
}
beforeEach(() => {
  vi.clearAllMocks();
  vi.stubEnv("PROGOLF_IMAGE_COURSE_PROOF", "true");
  mocks.read.mockResolvedValue({ accessToken: "access", refreshToken: "refresh" });
});
afterEach(() => vi.unstubAllEnvs());
describe("development fixture BFF", () => {
  it("does not reach authentication or the backend when disabled", async () => {
    vi.stubEnv("PROGOLF_IMAGE_COURSE_PROOF", "false");
    expect((await POST(request({ action: "start" }))).status).toBe(404);
    expect(mocks.backend).not.toHaveBeenCalled();
    expect(mocks.read).not.toHaveBeenCalled();
  });
  it("requires normal sign-in and rejects cross-origin/path injection", async () => {
    expect((await POST(request({ action: "start" }, "https://elsewhere.invalid"))).status).toBe(
      403,
    );
    expect(
      (await POST(request({ action: "shot", sessionId: "../career", intent: {} }))).status,
    ).toBe(400);
    mocks.read.mockResolvedValue({});
    expect((await POST(request({ action: "start" }))).status).toBe(401);
    expect(mocks.backend).not.toHaveBeenCalled();
  });
  it("forwards only a transient proof endpoint, never a career mutation", async () => {
    mocks.backend.mockResolvedValue(
      new Response(JSON.stringify({ unsaved: true, sessionId: "id" }), { status: 200 }),
    );
    const response = await POST(request({ action: "start", scenario: "TEE" }));
    expect(response.status).toBe(200);
    expect(mocks.backend).toHaveBeenCalledWith("access", "", "POST", { scenario: "TEE" });
    expect(response.headers.get("cache-control")).toBe("no-store");
  });
  it("refreshes the existing authentication session once on backend 401", async () => {
    mocks.backend
      .mockResolvedValueOnce(new Response(null, { status: 401 }))
      .mockResolvedValueOnce(new Response("{}", { status: 200 }));
    mocks.refresh.mockResolvedValue("renewed");
    expect((await POST(request({ action: "start" }))).status).toBe(200);
    expect(mocks.refresh).toHaveBeenCalledTimes(1);
    expect(mocks.set).toHaveBeenCalledWith(expect.anything(), "renewed");
  });
  it("accepts the same public origin when standalone Next receives an internal host URL", async () => {
    mocks.backend.mockResolvedValue(new Response("{}", { status: 200 }));
    const request = new Request("http://0.0.0.0:3000/api/dev/image-course-proof", {
      method: "POST",
      headers: {
        origin: "http://localhost:3000",
        host: "localhost:3000",
        "content-type": "application/json",
      },
      body: JSON.stringify({ action: "start" }),
    });
    expect((await POST(request)).status).toBe(200);
  });
});
