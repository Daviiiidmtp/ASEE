import { ADMIN, CLIENTE, ServicioDePrueba } from './apoyo';

describe('Compras', () => {
  const servicio = new ServicioDePrueba();
  beforeAll(() => servicio.arrancar());
  afterAll(() => servicio.parar());
  beforeEach(() => servicio.reiniciarDatos());

  /** token = null envía la petición sin cabecera Authorization. */
  const comprar = (cuerpo: unknown, token: string | null = CLIENTE) =>
    servicio.peticion('POST', '/merchandising/comprar', { token: token ?? undefined, cuerpo });
  const stockDe = async (idProducto: string): Promise<number> =>
    (await servicio.peticion('GET', `/productos/${idProducto}`)).cuerpo.stock;

  it('responde 401 sin token y 403 a un administrador, sin tocar el stock', async () => {
    const pedido = { id_producto: 'M001', cantidad: 1 };

    expect((await comprar(pedido, null)).estado).toBe(401);
    expect((await comprar(pedido, ADMIN)).estado).toBe(403);
    expect(await stockDe('M001')).toBe(150);
  });

  it('la compra responde con el esquema CompraResponse y descuenta el stock', async () => {
    const { estado, cuerpo } = await comprar({ id_producto: 'M001', cantidad: 2 });

    expect(estado).toBe(200);
    expect(cuerpo).toEqual({
      status: 'success',
      mensaje: 'Compra realizada con éxito por David',
      producto_id: 'M001',
    });
    expect(await stockDe('M001')).toBe(148);
  });

  it('deja la compra registrada con el precio del momento', async () => {
    await comprar({ id_producto: 'M001', cantidad: 2 });

    const compras = await servicio.documentos('compras');
    expect(compras).toHaveLength(1);
    expect(compras[0]).toMatchObject({
      id_usuario: '2',
      id_producto: 'M001',
      nombre_producto: 'Camiseta Oficial',
      cantidad: 2,
      precio_unitario: 29.99,
      total: 59.98,
    });
    expect(compras[0].fecha).toBeInstanceOf(Date);
  });

  it('responde 400 si no hay stock suficiente y no descuenta ni registra nada', async () => {
    const { estado, cuerpo } = await comprar({ id_producto: 'M002', cantidad: 101 });

    expect(estado).toBe(400);
    expect(cuerpo).toEqual({ mensaje: 'Solicitud incorrecta: no hay stock suficiente (disponibles: 100)' });
    expect(await stockDe('M002')).toBe(100);
    expect(await servicio.documentos('compras')).toEqual([]);
  });

  it('se puede comprar justo todo el stock, y después ya no queda', async () => {
    expect((await comprar({ id_producto: 'M002', cantidad: 100 })).estado).toBe(200);
    expect(await stockDe('M002')).toBe(0);
    expect((await comprar({ id_producto: 'M002', cantidad: 1 })).estado).toBe(400);
  });

  it('responde 404 si el producto no existe', async () => {
    const { estado, cuerpo } = await comprar({ id_producto: 'M999', cantidad: 1 });

    expect(estado).toBe(404);
    expect(cuerpo).toEqual({ mensaje: 'Producto no encontrado' });
  });

  it.each([
    ['cantidad 0', { id_producto: 'M001', cantidad: 0 }],
    ['cantidad mayor que int32', { id_producto: 'M001', cantidad: 2147483648 }],
    ['id_producto solo con espacios', { id_producto: '   ', cantidad: 1 }],
    ['cantidad como texto', { id_producto: 'M001', cantidad: '1' }],
    ['falta la cantidad', { id_producto: 'M001' }],
    ['falta el id_producto', { cantidad: 1 }],
  ])('responde 400 si los datos no son válidos: %s', async (_caso, cuerpoInvalido) => {
    expect((await comprar(cuerpoInvalido)).estado).toBe(400);
    expect(await stockDe('M001')).toBe(150);
  });

  it('dos compras simultáneas de la última unidad: solo una sale bien', async () => {
    await servicio.peticion('PUT', '/productos/M002', {
      token: ADMIN,
      cuerpo: { nombre: 'Gorra Black', descripcion: 'Talla Única Ajustable', precio: 19.99, imagen: 'gorra.jpg', stock: 1 },
    });

    const respuestas = await Promise.all([
      comprar({ id_producto: 'M002', cantidad: 1 }),
      comprar({ id_producto: 'M002', cantidad: 1 }),
    ]);

    expect(respuestas.map((respuesta) => respuesta.estado).sort()).toEqual([200, 400]);
    expect(await stockDe('M002')).toBe(0);
    expect(await servicio.documentos('compras')).toHaveLength(1);
  });

  it('comprar no modifica el carrito del cliente', async () => {
    await servicio.peticion('POST', '/carrito/items', { token: CLIENTE, cuerpo: { id_producto: 'M001', cantidad: 1 } });

    await comprar({ id_producto: 'M001', cantidad: 1 });

    const { cuerpo } = await servicio.peticion('GET', '/carrito', { token: CLIENTE });
    expect(cuerpo.items).toHaveLength(1);
    expect(cuerpo.items[0].cantidad).toBe(1);
  });
});
