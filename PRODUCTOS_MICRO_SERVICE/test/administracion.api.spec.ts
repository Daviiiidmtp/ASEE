import { ADMIN, CLIENTE, ServicioDePrueba } from './apoyo';

const TAZA = { nombre: 'Taza', descripcion: 'Taza de cerámica', precio: 9.5, imagen: 'taza.jpg', stock: 20 };

describe('Administración de productos', () => {
  const servicio = new ServicioDePrueba();
  beforeAll(() => servicio.arrancar());
  afterAll(() => servicio.parar());
  beforeEach(() => servicio.reiniciarDatos());

  describe('permisos', () => {
    it.each([
      ['POST', '/productos'],
      ['PUT', '/productos/M001'],
      ['DELETE', '/productos/M001'],
    ])('%s %s responde 401 sin token', async (metodo, ruta) => {
      const { estado, cuerpo } = await servicio.peticion(metodo, ruta, { cuerpo: TAZA });

      expect(estado).toBe(401);
      expect(cuerpo).toEqual({ mensaje: 'No autorizado' });
    });

    it('responde 401 si Usuario no reconoce el token', async () => {
      const { estado } = await servicio.peticion('POST', '/productos', { token: 'token-inventado', cuerpo: TAZA });

      expect(estado).toBe(401);
    });

    it.each([
      ['POST', '/productos'],
      ['PUT', '/productos/M001'],
      ['DELETE', '/productos/M001'],
    ])('%s %s responde 403 a un cliente y no cambia nada', async (metodo, ruta) => {
      const { estado, cuerpo } = await servicio.peticion(metodo, ruta, { token: CLIENTE, cuerpo: TAZA });

      expect(estado).toBe(403);
      expect(cuerpo).toEqual({ mensaje: 'Acceso denegado (Requiere permisos de Administrador)' });
      expect((await servicio.peticion('GET', '/productos')).cuerpo).toHaveLength(3);
      expect((await servicio.peticion('GET', '/productos/M001')).cuerpo.nombre).toBe('Camiseta Oficial');
    });
  });

  describe('POST /productos', () => {
    it('crea el producto con el siguiente id libre y responde 201', async () => {
      const { estado, cuerpo } = await servicio.peticion('POST', '/productos', { token: ADMIN, cuerpo: TAZA });

      expect(estado).toBe(201);
      expect(cuerpo).toEqual({ id_producto: 'M004', ...TAZA });
      expect((await servicio.peticion('GET', '/productos/M004')).cuerpo).toEqual(cuerpo);
    });

    it('da ids consecutivos a los productos nuevos', async () => {
      await servicio.peticion('POST', '/productos', { token: ADMIN, cuerpo: TAZA });
      const { cuerpo } = await servicio.peticion('POST', '/productos', { token: ADMIN, cuerpo: TAZA });

      expect(cuerpo.id_producto).toBe('M005');
    });

    it('la imagen es opcional (queda en null) y la descripción puede estar vacía', async () => {
      const { estado, cuerpo } = await servicio.peticion('POST', '/productos', {
        token: ADMIN,
        cuerpo: { nombre: 'Pegatina', descripcion: '', precio: 0, stock: 0 },
      });

      expect(estado).toBe(201);
      expect(cuerpo).toMatchObject({ descripcion: '', imagen: null, precio: 0, stock: 0 });
    });

    it('admite el stock máximo de int32 (2147483647)', async () => {
      const { estado, cuerpo } = await servicio.peticion('POST', '/productos', {
        token: ADMIN,
        cuerpo: { ...TAZA, stock: 2147483647 },
      });

      expect(estado).toBe(201);
      expect(cuerpo.stock).toBe(2147483647);
    });

    it.each([
      ['falta el nombre', { ...TAZA, nombre: undefined }],
      ['nombre vacío', { ...TAZA, nombre: '   ' }],
      ['falta la descripción', { ...TAZA, descripcion: undefined }],
      ['precio negativo', { ...TAZA, precio: -1 }],
      ['precio como texto', { ...TAZA, precio: '9.5' }],
      ['falta el stock', { ...TAZA, stock: undefined }],
      ['stock con decimales', { ...TAZA, stock: 1.5 }],
      ['stock negativo', { ...TAZA, stock: -1 }],
      ['stock mayor que int32', { ...TAZA, stock: 2147483648 }],
      ['imagen que no es texto', { ...TAZA, imagen: 3 }],
      ['el cuerpo es una lista', [TAZA]],
    ])('responde 400 si los datos no son válidos: %s', async (_caso, cuerpoInvalido) => {
      const { estado, cuerpo } = await servicio.peticion('POST', '/productos', { token: ADMIN, cuerpo: cuerpoInvalido });

      expect(estado).toBe(400);
      expect(cuerpo.mensaje).toMatch(/^Solicitud incorrecta: /);
      expect((await servicio.peticion('GET', '/productos')).cuerpo).toHaveLength(3);
    });

    it('responde 400 si el cuerpo no es un JSON bien formado', async () => {
      const { estado, cuerpo } = await servicio.peticion('POST', '/productos', {
        token: ADMIN,
        cuerpoEnBruto: '{"nombre": ',
      });

      expect(estado).toBe(400);
      expect(cuerpo).toEqual({ mensaje: 'Solicitud incorrecta' });
    });
  });

  describe('PUT /productos/{id_producto}', () => {
    it('sustituye los datos del producto y conserva su id', async () => {
      const { estado, cuerpo } = await servicio.peticion('PUT', '/productos/M001', { token: ADMIN, cuerpo: TAZA });

      expect(estado).toBe(200);
      expect(cuerpo).toEqual({ id_producto: 'M001', ...TAZA });
      expect((await servicio.peticion('GET', '/productos/M001')).cuerpo).toEqual(cuerpo);
    });

    it('responde 404 si el producto no existe', async () => {
      const { estado, cuerpo } = await servicio.peticion('PUT', '/productos/M999', { token: ADMIN, cuerpo: TAZA });

      expect(estado).toBe(404);
      expect(cuerpo).toEqual({ mensaje: 'Producto no encontrado' });
    });

    it('responde 400 si los datos no son válidos y no modifica el producto', async () => {
      const { estado } = await servicio.peticion('PUT', '/productos/M001', {
        token: ADMIN,
        cuerpo: { ...TAZA, precio: -5 },
      });

      expect(estado).toBe(400);
      expect((await servicio.peticion('GET', '/productos/M001')).cuerpo.precio).toBe(29.99);
    });
  });

  describe('DELETE /productos/{id_producto}', () => {
    it('elimina el producto del catálogo', async () => {
      const { estado, cuerpo } = await servicio.peticion('DELETE', '/productos/M002', { token: ADMIN });

      expect(estado).toBe(200);
      expect(cuerpo).toEqual({ mensaje: 'Producto eliminado correctamente' });
      expect((await servicio.peticion('GET', '/productos/M002')).estado).toBe(404);
      expect((await servicio.peticion('GET', '/productos')).cuerpo).toHaveLength(2);
    });

    it('responde 404 si el producto no existe', async () => {
      const { estado } = await servicio.peticion('DELETE', '/productos/M999', { token: ADMIN });

      expect(estado).toBe(404);
    });

    it('quita el producto eliminado de los carritos de los clientes', async () => {
      await servicio.peticion('POST', '/carrito/items', { token: CLIENTE, cuerpo: { id_producto: 'M001', cantidad: 1 } });
      await servicio.peticion('POST', '/carrito/items', { token: CLIENTE, cuerpo: { id_producto: 'M002', cantidad: 2 } });

      await servicio.peticion('DELETE', '/productos/M002', { token: ADMIN });

      const { cuerpo } = await servicio.peticion('GET', '/carrito', { token: CLIENTE });
      expect(cuerpo.items.map((item: { producto: { id_producto: string } }) => item.producto.id_producto)).toEqual(['M001']);
      expect(cuerpo.total).toBe(29.99);
    });
  });
});
