# BuildBuddy AI Cloudflare backend

This Worker connects the Minecraft mod to Cloudflare Workers AI. The AI binding keeps Cloudflare credentials out of the Minecraft client.

## Deploy

1. Install Node.js 20+ and run `npm install` in this folder.
2. Authenticate Wrangler: `npx wrangler login`.
3. Set a long random API key: `npx wrangler secret put BUILDBUDDY_API_KEY`.
4. Deploy: `npx wrangler deploy`.
5. Test `https://buildbuddy-ai.<your-subdomain>.workers.dev/health`.

The mod will call `POST /v1/chat` with `Authorization: Bearer <key>` and a JSON body containing `messages`, `player`, and `dimension`.

## Security

Never put the Cloudflare account token in Minecraft or in GitHub. The Worker API key is a separate secret shared only with the server-side mod configuration. Configure rate limits before making the endpoint public.
