# Frontend de Subsonic Festival (React + Vite) arrancado con "npm run dev".

FROM node:22-alpine
WORKDIR /app

# Primero solo package.json y package-lock.json: las dependencias se quedan
# en caché y no se vuelven a descargar si solo cambia el código.
COPY package*.json ./
RUN npm ci

# El resto del código (node_modules y .env quedan fuera por el .dockerignore).
COPY . .

# Las URLs del API Gateway (VITE_URL_MICRO_SERVICE_*_BASE) llegan como
# variables de entorno desde docker-compose.yml.

EXPOSE 5173

# --host 0.0.0.0: sin esto Vite solo escucha dentro del contenedor y no se
# podría abrir la web desde el navegador del ordenador.
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "5173"]
