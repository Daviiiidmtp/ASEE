# Scripts del microservicio de Usuario

## `poblar_bd.py`: usuarios de prueba

Crea en la base de datos del microservicio un usuario de cada rol, con todos sus datos de perfil.

### Cómo ejecutarlo

Desde la carpeta `USUARIO_MICRO_SERVICE`, con el entorno virtual activado:

```powershell
python scripts/poblar_bd.py
```

- Usa la misma base de datos que el servicio (`usuarios.db`, o la de `USUARIO_DATABASE_URL` en el `.env`).
- Se puede ejecutar varias veces: si un email ya existe, no lo vuelve a crear.

### Usuarios de prueba

| Rol | Nombre | Email | Contraseña |
|---|---|---|---|
| Cliente | David García López | `cliente@subsonic.com` | `123456` |
| Proveedor | Ana Martínez Ruiz (`food-truck`) | `proveedor@subsonic.com` | `123456` |
| Administrador | Jose Nogales Sánchez | `admin@subsonic.com` | `123456` |

### Sobre las contraseñas

- Las contraseñas **no se guardan en la base de datos del microservicio**: el inicio de sesión lo hace Firebase.
  El script solo crea los perfiles (nombre, rol, teléfono...).
- Para poder iniciar sesión, cada cuenta tiene que existir también en **Firebase Authentication**
  con ese mismo email y contraseña. Se puede crear de tres formas:
  - En la consola de Firebase: *Authentication* → *Users* → *Add user*.
  - Registrándose desde el frontend con ese email.
- Con `AUTH_DEV=1` en el `.env` no hace falta contraseña: el token es directamente el email.

> Son cuentas **solo para pruebas**. No uses estas contraseñas en un entorno real.
