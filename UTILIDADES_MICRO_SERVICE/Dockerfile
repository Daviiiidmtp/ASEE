# Microservicio de Utilidades (FastAPI + MongoDB).
FROM python:3.12-slim

WORKDIR /app
# Primero solo las dependencias: así se quedan en caché si solo cambia el código
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY . .

# Dentro del contenedor tiene que escuchar en todas las interfaces, no solo en 127.0.0.1.
# El resto de la configuración (MongoDB y URLs de los otros microservicios) llega por
# variables de entorno desde docker-compose: el .env local no entra en la imagen.
ENV HOST=0.0.0.0 \
    PORT=8085 \
    PYTHONPATH=/app/src \
    PYTHONUNBUFFERED=1
EXPOSE 8085

CMD ["python", "-m", "utilidades"]
