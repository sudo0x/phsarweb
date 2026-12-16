FROM node:24-alpine AS manifests
WORKDIR /workspace
COPY packages ./packages
COPY templates ./templates
RUN find packages templates -type f ! -name package.json -delete

FROM node:24-alpine AS build
WORKDIR /build
ENV NUXT_TELEMETRY_DISABLED=1
COPY package.json pnpm-lock.yaml pnpm-workspace.yaml ./
COPY --from=manifests /workspace/ ./
RUN npm install --global "$(node -p 'require("./package.json").packageManager')" && pnpm install --frozen-lockfile
COPY . .
RUN node --test checks/*.test.mjs && pnpm check && pnpm build

FROM node:24-alpine
WORKDIR /app
ENV NODE_ENV=production HOST=0.0.0.0 PORT=3000
COPY --from=build /build/.output ./
USER node
EXPOSE 3000
CMD ["node", "server/index.mjs"]
