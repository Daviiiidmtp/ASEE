# Microservicio de Productos (NestJS + MongoDB).

# ---- 1) Compilación de TypeScript
FROM node:22-alpine AS compilacion
WORKDIR /app
# mongodb-memory-server (solo para los tests) descargaría ~600 MB de MongoDB al instalarse
ENV MONGOMS_DISABLE_POSTINSTALL=1
COPY package.json package-lock.json ./
RUN npm ci
COPY nest-cli.json tsconfig.json tsconfig.build.json ./
COPY src ./src
# Compila a dist/ y deja en node_modules solo las dependencias de producción
RUN npm run build && npm prune --omit=dev

# ---- 2) Imagen final: Node, dist/ y las dependencias de producción
FROM node:22-alpine
WORKDIR /app
ENV NODE_ENV=production \
    HOST=0.0.0.0 \
    PORT=8084
COPY --from=compilacion /app/package.json ./
COPY --from=compilacion /app/node_modules ./node_modules
COPY --from=compilacion /app/dist ./dist
EXPOSE 8084
USER node
CMD ["node", "dist/main.js"]
