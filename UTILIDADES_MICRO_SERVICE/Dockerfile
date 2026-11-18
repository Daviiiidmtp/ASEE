FROM python:3.12-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY . .

ENV HOST=0.0.0.0 \
    PORT=8085 \
    PYTHONPATH=/app/src

EXPOSE 8085
CMD ["python", "-m", "utilidades"]
