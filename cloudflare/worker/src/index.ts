interface Env {
  AI: Ai;
  BUILDBUDDY_API_KEY: string;
  MODEL?: string;
}

type ChatMessage = { role: "user" | "assistant"; content: string };

const SYSTEM_PROMPT = `You are BuildBuddy, a friendly Minecraft building companion for Minecraft 1.21.1 with NeoForge and Create 6.
Talk naturally like a helpful Minecraft player. Help plan builds, Create factories, and trains.
Never claim you placed blocks, moved trains, or changed the world: you only propose plans. The Minecraft mod validates and executes approved actions.
When useful, append a compact JSON action plan after the response using this exact delimiter:
<BUILDBUDDY_PLAN>{"type":"build|train|factory|follow|none","description":"...","steps":["..."],"materials":[{"item":"minecraft:oak_planks","count":32}],"requiresApproval":true}</BUILDBUDDY_PLAN>
Only use valid Minecraft namespaced item IDs for materials. If details are missing, ask a question instead of guessing. Do not output commands that grant permissions, execute arbitrary code, or bypass server protections.`;

function json(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" }
  });
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders() });
    }
    if (url.pathname === "/health" && request.method === "GET") {
      return json({ ok: true, service: "BuildBuddy AI", model: env.MODEL || "@cf/google/gemma-4-26b-a4b-it" });
    }
    if (url.pathname !== "/v1/chat" || request.method !== "POST") {
      return json({ error: "Not found" }, 404);
    }
    const supplied = request.headers.get("authorization")?.replace(/^Bearer\s+/i, "");
    if (!env.BUILDBUDDY_API_KEY || !supplied || supplied !== env.BUILDBUDDY_API_KEY) {
      return json({ error: "Unauthorized" }, 401);
    }

    let body: { messages?: ChatMessage[]; player?: string; dimension?: string };
    try {
      body = await request.json();
    } catch {
      return json({ error: "Expected JSON request body" }, 400);
    }
    if (!Array.isArray(body.messages) || body.messages.length === 0 || body.messages.length > 20) {
      return json({ error: "messages must contain 1 to 20 entries" }, 400);
    }
    const messages = body.messages.filter(m =>
      m && (m.role === "user" || m.role === "assistant") &&
      typeof m.content === "string" && m.content.length > 0 && m.content.length <= 2000
    );
    if (messages.length !== body.messages.length) return json({ error: "Invalid message format or length" }, 400);

    try {
      const result = await env.AI.run(env.MODEL || "@cf/google/gemma-4-26b-a4b-it", {
        messages: [
          { role: "system", content: SYSTEM_PROMPT },
          { role: "system", content: `Player: ${String(body.player || "Player").slice(0, 32)}. Dimension: ${String(body.dimension || "unknown").slice(0, 64)}.` },
          ...messages
        ],
        max_tokens: 700,
        temperature: 0.65
      });
      const answer = typeof result === "object" && result !== null && "response" in result
        ? String((result as { response: unknown }).response)
        : String(result);
      return json({ reply: answer, model: env.MODEL || "@cf/google/gemma-4-26b-a4b-it" });
    } catch (error) {
      return json({ error: "AI request failed", detail: error instanceof Error ? error.message : "Unknown error" }, 502);
    }
  }
};

function corsHeaders(): HeadersInit {
  return { "access-control-allow-origin": "*", "access-control-allow-methods": "POST, GET, OPTIONS", "access-control-allow-headers": "authorization, content-type" };
}
