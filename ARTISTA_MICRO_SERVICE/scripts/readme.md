# Scripts del microservicio de Artistas

## `poblar_bd.py`: artistas y canciones de prueba

Carga en la base de datos del microservicio los artistas de `festival_music.json`,
cada uno con su playlist como canciones.

### Cómo ejecutarlo

Desde la carpeta `ARTISTA_MICRO_SERVICE`, con el entorno virtual activado:

```powershell
python scripts/poblar_bd.py
```

- Usa la misma base de datos que el servicio (`artistas.db`, o la de `ARTISTAS_DATABASE` en el `.env`).
- Si la base de datos no existe, la crea.
- Se puede ejecutar varias veces: si un artista ya existe (mismo id), no lo vuelve a crear
  ni duplica sus canciones.
- Para empezar de cero, borra `artistas.db` y vuelve a ejecutarlo.

### Qué carga

| id | Artista | Canciones |
|---|---|---|
| 1 | Martin Garrix | 5 |
| 2 | Tiësto | 5 |
| 3 | David Guetta | 5 |
| 4 | Armin van Buuren | 5 |
| 5 | Above & Beyond | 5 |

### Cómo se pasa el JSON a la base de datos

| JSON | Artistas (API) | Notas |
|---|---|---|
| `id` | `id_artista` | Se respeta el mismo id. |
| `nombre` | `nombre` | |
| `img` | `imgUrl` | |
| `tags` | `genero_musical` | El JSON no trae género; se guardan sus etiquetas. |
| — | `redes_sociales` | Vacío: el JSON no las trae. |
| `playlist[].titulo` | `Cancion.titulo` | Se cambian `&amp;` y similares por `&`. |
| `playlist[].videoId` | `Cancion.videoId` | |
| `playlist[].url` | `Cancion.url` | |
| `playlist[].num` | — | Solo se usa para crearlas en orden. |

No crea horarios: dependen de un festival (Eventos) y un espacio (Espacios).
