import { ADMIN, CLIENTE, OTRO_CLIENTE, ServicioDePrueba } from './apoyo';

describe('Carrito del cliente', () => {
  const servicio = new ServicioDePrueba();
  beforeAll(() => servicio.arrancar());
  afterAll(() => servicio.parar());
  beforeEach(() => servicio.reiniciarDatos());

  const añadir = (idProducto: string, cantidad: number, token = CLIENTE) =>
    servicio.peticion('POST', '/carrito/items', { token, cuerpo: { id_producto: idProducto, cantidad } });
  const carrito = (token = CLIENTE) => servicio.peticion('GET', '/carrito', { token });

  describe('permisos', () => {
    it.each([
      ['GET', '/carrito'],
      ['POST', '/carrito/items'],
      ['PUT', '/carrito/items/M001'],
      ['DELETE', '/carrito/items/M001'],
    ])('%s %s responde 401 sin token y 403 a un administrador', async (metodo, ruta) => {
      // Una petición GET no puede llevar cuerpo.
      const cuerpo = metodo === 'GET' ? undefined : { id_producto: 'M001', cantidad: 1 };

      expect((await servicio.peticion(metodo, ruta, { cuerpo })).estado).toBe(401);

      const comoAdmin = await servicio.peticion(metodo, ruta, { token: ADMIN, cuerpo });
      expect(comoAdmin.estado).toBe(403);
      expect(comoAdmin.cuerpo).toEqual({ mensaje: 'Acceso denegado (Solo los clientes pueden realizar esta operación)' });
    });
  });

  describe('GET /carrito', () => {
    it('un cliente que no ha añadido nada tiene el carrito vacío', async () => {
      const { estado, cuerpo } = await carrito();

      expect(estado).toBe(200);
      expect(cuerpo).toEqual({ items: [], total: 0 });
    });

    it('el carrito se conserva entre peticiones y cada cliente tiene el suyo', async () => {
      await añadir('M001', 2);

      expect((await carrito()).cuerpo.total).toBe(59.98);
      expect((await carrito(OTRO_CLIENTE)).cuerpo).toEqual({ items: [], total: 0 });
    });
  });

  describe('POST /carrito/items', () => {
    it('añade el producto y devuelve el carrito con el producto completo, el subtotal y el total', async () => {
      const { estado, cuerpo } = await añadir('M001', 2);

      expect(estado).toBe(200);
      expect(cuerpo).toEqual({
        items: [
          {
            producto: {
              id_producto: 'M001',
              nombre: 'Camiseta Oficial',
              descripcion: 'Tallas: XS/ S / M / L / XL',
              precio: 29.99,
              imagen: 'camiseta.jpg',
              stock: 150,
            },
            cantidad: 2,
            subtotal: 59.98,
          },
        ],
        total: 59.98,
      });
    });

    it('si el producto ya estaba en el carrito, suma las unidades', async () => {
      await añadir('M001', 2);
      const { cuerpo } = await añadir('M001', 1);

      expect(cuerpo.items).toHaveLength(1);
      expect(cuerpo.items[0]).toMatchObject({ cantidad: 3, subtotal: 89.97 });
    });

    it('calcula el total de varios productos redondeado a céntimos', async () => {
      await añadir('M001', 3);
      const { cuerpo } = await añadir('M002', 1);

      expect(cuerpo.items.map((item: { subtotal: number }) => item.subtotal)).toEqual([89.97, 19.99]);
      expect(cuerpo.total).toBe(109.96);
    });

    it('responde 404 si el producto no existe', async () => {
      const { estado, cuerpo } = await añadir('M999', 1);

      expect(estado).toBe(404);
      expect(cuerpo).toEqual({ mensaje: 'Producto no encontrado' });
    });

    it('responde 400 si no hay stock suficiente (también contando lo que ya había en el carrito)', async () => {
      const sinStock = await añadir('M003', 1);
      expect(sinStock.estado).toBe(400);
      expect(sinStock.cuerpo).toEqual({ mensaje: 'Solicitud incorrecta: no hay stock suficiente (disponibles: 0)' });

      await añadir('M002', 100); // Todo el stock de la gorra.
      expect((await añadir('M002', 1)).estado).toBe(400);
      expect((await carrito()).cuerpo.items[0].cantidad).toBe(100);
    });

    it.each([
      ['cantidad 0', { id_producto: 'M001', cantidad: 0 }],
      ['cantidad negativa', { id_producto: 'M001', cantidad: -2 }],
      ['cantidad con decimales', { id_producto: 'M001', cantidad: 1.5 }],
      ['cantidad como texto', { id_producto: 'M001', cantidad: '2' }],
      ['falta la cantidad', { id_producto: 'M001' }],
      ['falta el id_producto', { cantidad: 1 }],
      ['id_producto que no es texto', { id_producto: { $ne: null }, cantidad: 1 }],
    ])('responde 400 si los datos no son válidos: %s', async (_caso, cuerpoInvalido) => {
      const { estado, cuerpo } = await servicio.peticion('POST', '/carrito/items', { token: CLIENTE, cuerpo: cuerpoInvalido });

      expect(estado).toBe(400);
      expect(cuerpo.mensaje).toMatch(/^Solicitud incorrecta: /);
      expect((await carrito()).cuerpo.items).toEqual([]);
    });
  });

  describe('PUT /carrito/items/{id_producto}', () => {
    const cambiarCantidad = (idProducto: string, cuerpo: unknown) =>
      servicio.peticion('PUT', `/carrito/items/${idProducto}`, { token: CLIENTE, cuerpo });

    it('cambia las unidades de un producto del carrito', async () => {
      await añadir('M001', 3);
      await añadir('M002', 1);

      const { estado, cuerpo } = await cambiarCantidad('M001', { cantidad: 1 });

      expect(estado).toBe(200);
      expect(cuerpo.items[0]).toMatchObject({ cantidad: 1, subtotal: 29.99 });
      expect(cuerpo.total).toBe(49.98);
    });

    it('responde 404 si el producto no está en el carrito', async () => {
      const { estado, cuerpo } = await cambiarCantidad('M001', { cantidad: 1 });

      expect(estado).toBe(404);
      expect(cuerpo).toEqual({ mensaje: 'El producto no está en el carrito' });
    });

    it('responde 400 si se piden más unidades que el stock y deja el carrito como estaba', async () => {
      await añadir('M001', 2);

      const { estado } = await cambiarCantidad('M001', { cantidad: 151 });

      expect(estado).toBe(400);
      expect((await carrito()).cuerpo.items[0].cantidad).toBe(2);
    });

    it.each([
      ['cantidad 0', { cantidad: 0 }],
      ['falta la cantidad', {}],
    ])('responde 400 si la cantidad no es válida: %s', async (_caso, cuerpoInvalido) => {
      await añadir('M001', 2);

      expect((await cambiarCantidad('M001', cuerpoInvalido)).estado).toBe(400);
    });
  });

  describe('DELETE /carrito/items/{id_producto}', () => {
    it('quita el producto y devuelve el carrito actualizado', async () => {
      await añadir('M001', 1);
      await añadir('M002', 1);

      const { estado, cuerpo } = await servicio.peticion('DELETE', '/carrito/items/M002', { token: CLIENTE });

      expect(estado).toBe(200);
      expect(cuerpo.items).toHaveLength(1);
      expect(cuerpo.total).toBe(29.99);
    });

    it('responde 404 si el producto no está en el carrito', async () => {
      const { estado, cuerpo } = await servicio.peticion('DELETE', '/carrito/items/M002', { token: CLIENTE });

      expect(estado).toBe(404);
      expect(cuerpo).toEqual({ mensaje: 'El producto no está en el carrito' });
    });
  });
});
