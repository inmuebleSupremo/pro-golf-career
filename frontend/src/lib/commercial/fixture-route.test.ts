import { afterEach, expect, it, vi } from "vitest";
import { NextRequest } from "next/server";
afterEach(() => { vi.unstubAllEnvs(); vi.resetModules(); });
it("allows development fixture and original image requests without a career session", async () => {
  vi.stubEnv("NODE_ENV", "development"); vi.resetModules();
  const { proxy } = await import("@/proxy");
  for (const path of ["/dev/commercial-brands", "/commercial-brands/assets/01-golf-equipment/ge01-rookspan-golf-primary.png"]) {
    expect(proxy(new NextRequest(`http://localhost:3001${path}`)).headers.get("x-middleware-next")).toBe("1");
  }
});
it("keeps production fixture access gated while allowing public static logos", async () => {
  vi.stubEnv("NODE_ENV", "production"); vi.resetModules();
  const { proxy } = await import("@/proxy");
  expect(proxy(new NextRequest("http://localhost/dev/commercial-brands")).status).toBe(307);
  expect(proxy(new NextRequest("http://localhost/commercial-brands/assets/test.png")).headers.get("x-middleware-next")).toBe("1");
});
