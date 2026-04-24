# =============================================================================
# Stage 1 — Build: Node.js + Vite
# =============================================================================
FROM node:20-alpine AS builder

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci --prefer-offline

COPY . .

# VITE_API_URL must be EMPTY STRING so that:
#   fetch(`${API_URL}/api/v1/auth/login`)  →  fetch(`/api/v1/auth/login`)
# Nginx then proxies /api/* to the backend container internally.
# Do NOT use "/" — that produces double slashes: //api/...
ARG VITE_API_URL=
ENV VITE_API_URL=${VITE_API_URL}

RUN npm run build

# =============================================================================
# Stage 2 — Runtime: Nginx
# =============================================================================
FROM nginx:1.27-alpine AS runtime

RUN rm /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
  CMD wget -qO- http://localhost:80/health || exit 1

CMD ["nginx", "-g", "daemon off;"]
