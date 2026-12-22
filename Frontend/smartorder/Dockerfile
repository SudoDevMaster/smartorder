# ========================
# Etapa 1: Build de Angular
# ========================
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install --no-audit --no-fund
COPY . .
# Usa la misma clave que los servicios; sin ella se queda la de desarrollo
ARG API_SECRET
RUN if [ -n "$API_SECRET" ]; then node set-api-secret.js; fi
RUN npm run build

# ========================
# Etapa 2: Servidor web
# ========================
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/smartorder /usr/share/nginx/html
EXPOSE 80
