# Microservicio de Usuario (FastAPI).
FROM python:3.12-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY . .

# La base de datos SQLite vive en un volumen para que los datos sobrevivan al contenedor.
# Las credenciales de Firebase no van en la imagen: se montan en /app/firebase-claves.json.
ENV PORT=8081 \
    USUARIO_DATABASE_URL=sqlite:////data/usuarios.db \
    FIREBASE_CREDENTIALS=/app/firebase-claves.json
VOLUME /data
EXPOSE 8081

CMD ["sh", "-c", "uvicorn usuario.main:app --app-dir src --host 0.0.0.0 --port ${PORT}"]
