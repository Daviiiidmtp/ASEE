import { ServicioDePrueba } from './apoyo';

describe('Catálogo público', () => {
  const servicio = new ServicioDePrueba();
  beforeAll(() => servicio.arrancar());
  afterAll(() => servicio.parar());
  beforeEach(() => servicio.reiniciarDatos());

  it('GET /productos devuelve los productos de ejemplo ordenados por id, sin pedir token', async () => {
    const { estado, cuerpo } = await servicio.peticion('GET', '/productos');

    expect(estado).toBe(200);
    expect(cuerpo.map((producto: { id_producto: string }) => producto.id_producto)).toEqual(['M001', 'M002', 'M003']);
  });

  it('GET /productos/{id_producto} devuelve exactamente los campos del esquema Producto', async () => {
    const { estado, cuerpo } = await servicio.peticion('GET', '/productos/M001');

    expect(estado).toBe(200);
    expect(cuerpo).toEqual({
      id_producto: 'M001',
      nombre: 'Camiseta Oficial',
      descripcion: 'Tallas: XS/ S / M / L / XL',
      precio: 29.99,
      imagen: 'camiseta.jpg',
      stock: 150,
    });
  });

  it('GET /productos/{id_producto} responde 404 si el producto no existe', async () => {
    const { estado, cuerpo } = await servicio.peticion('GET', '/productos/M999');

    expect(estado).toBe(404);
    expect(cuerpo).toEqual({ mensaje: 'Producto no encontrado' });
  });

  it('GET /merchandising devuelve el catálogo en el formato {status, data} de la tienda', async () => {
    const catalogo = await servicio.peticion('GET', '/merchandising');
    const productos = await servicio.peticion('GET', '/productos');

    expect(catalogo.estado).toBe(200);
    expect(catalogo.cuerpo).toEqual({ status: 'success', data: productos.cuerpo });
  });

  it('una ruta que no existe responde 404 con el formato {mensaje}', async () => {
    const { estado, cuerpo } = await servicio.peticion('GET', '/no-existe');

    expect(estado).toBe(404);
    expect(cuerpo).toEqual({ mensaje: 'Recurso no encontrado' });
  });
});
