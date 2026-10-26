FROM python:3-alpine

RUN mkdir -p /usr/src/app /data
WORKDIR /usr/src/app

COPY requirements.txt /usr/src/app/

RUN pip3 install --no-cache-dir -r requirements.txt

COPY . /usr/src/app

# La base de datos vive en un volumen para que los datos sobrevivan al contenedor.
ENV ARTISTAS_DATABASE=/data/artistas.db
VOLUME /data

EXPOSE 8080

ENTRYPOINT ["python3"]

CMD ["-m", "openapi_server"]
