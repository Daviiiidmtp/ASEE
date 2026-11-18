# Microservicio de Artistas (Python, Connexion).
FROM python:3.12-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY . .

# Dentro del contenedor tiene que escuchar en todas las interfaces, no solo en 127.0.0.1.
# La base de datos SQLite vive en un volumen para que los datos sobrevivan al contenedor.
ENV HOST=0.0.0.0 \
    PORT=8080 \
    ARTISTAS_DATABASE=/data/artistas.db
VOLUME /data
EXPOSE 8080

CMD ["python", "-m", "openapi_server"]
