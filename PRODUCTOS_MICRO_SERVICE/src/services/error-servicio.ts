/**
 * Error de negocio con su código HTTP. FiltroErrores lo convierte en la
 * respuesta {"mensaje": "..."}.
 */
export class ErrorServicio extends Error {
  constructor(
    readonly estado: number,
    mensaje: string,
  ) {
    super(mensaje);
  }

  static peticionInvalida(detalle: string): ErrorServicio {
    return new ErrorServicio(400, `Solicitud incorrecta: ${detalle}`);
  }

  static noAutorizado(): ErrorServicio {
    return new ErrorServicio(401, 'No autorizado');
  }

  static accesoDenegado(mensaje: string): ErrorServicio {
    return new ErrorServicio(403, mensaje);
  }

  static noEncontrado(mensaje: string): ErrorServicio {
    return new ErrorServicio(404, mensaje);
  }

  static errorInterno(): ErrorServicio {
    return new ErrorServicio(500, 'Error interno del servidor');
  }
}
