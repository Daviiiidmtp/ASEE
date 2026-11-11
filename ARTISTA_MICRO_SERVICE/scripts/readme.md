# Scripts del microservicio de Artistas

## `poblar_bd.py`: artistas, canciones y horarios de prueba

Carga en la base de datos del microservicio los artistas de `festival_music.json`,
cada uno con su playlist como canciones, el resto de artistas del cartel (sin canciones)
y los horarios de todos ellos en los festivales.

### Cómo ejecutarlo

Desde la carpeta `ARTISTA_MICRO_SERVICE`, con el entorno virtual activado:

```powershell
python scripts/poblar_bd.py
```

- Usa la misma base de datos que el servicio (`artistas.db`, o la de `ARTISTAS_DATABASE` en el `.env`).
- Si la base de datos no existe, la crea.
- Se puede ejecutar varias veces: si un artista ya existe (mismo id), no lo vuelve a crear
  ni duplica sus canciones, y un horario que ya existe (mismo festival, espacio y artista)
  no se repite.
- Para empezar de cero, borra `artistas.db` y vuelve a ejecutarlo.

### Qué carga

| id | Artista | Canciones |
|---|---|---|
| 1 | Martin Garrix | 5 |
| 2 | Tiësto | 5 |
| 3 | David Guetta | 5 |
| 4 | Armin van Buuren | 5 |
| 5 | Above & Beyond | 5 |
| 6 | Hardwell | 0 |
| 7 | Afrojack | 0 |
| 8 | Steve Aoki | 0 |
| 9 | Skrillex | 0 |
| 10 | Diplo | 0 |
| 11 | Alok | 0 |
| 12 | Anitta | 0 |

Los artistas del 6 al 12 son los del cartel que no están en `festival_music.json`: se
crean sin imagen ni canciones y con el género "Festival".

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

### Horarios

Son los del cartel del backend antiguo. La hora es la de inicio de la actuación.

| Festival (Eventos) | Escenario (Espacios) | Artista | Hora |
|---|---|---|---|
| 1 Subsonic Belgium | 5 Main Stage | Martin Garrix | 22:00 |
| 1 Subsonic Belgium | 5 Main Stage | Tiësto | 00:00 |
| 1 Subsonic Belgium | 5 Main Stage | David Guetta | 02:00 |
| 1 Subsonic Belgium | 6 Trance Stage | Armin van Buuren | 21:00 |
| 1 Subsonic Belgium | 6 Trance Stage | Above & Beyond | 23:00 |
| 2 Subsonic Thailand | 7 Ocean Stage | Hardwell | 21:00 |
| 2 Subsonic Thailand | 7 Ocean Stage | Afrojack | 23:00 |
| 2 Subsonic Thailand | 7 Ocean Stage | Steve Aoki | 01:00 |
| 2 Subsonic Thailand | 8 Jungle Stage | Skrillex | 22:00 |
| 2 Subsonic Thailand | 8 Jungle Stage | Diplo | 00:00 |
| 3 Subsonic Brasil | 9 Carnival Stage | Alok | 21:00 |
| 3 Subsonic Brasil | 9 Carnival Stage | Anitta | 23:00 |
| 3 Subsonic Brasil | 9 Carnival Stage | David Guetta | 01:00 |

Los ids de festival y de espacio son los que crean los `data.sql` de Eventos y de Espacios
al arrancar sobre una base de datos vacía. El script no consulta a Eventos ni a Espacios:
si en tus bases de datos tienen otros ids, cámbialos en la lista `HORARIOS` de `poblar_bd.py`.
