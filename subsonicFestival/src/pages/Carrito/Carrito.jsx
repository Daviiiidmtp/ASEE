import { useState } from 'react';
import { Link } from 'react-router-dom';
import ModalCheckout from '../../components/ModalCheckout';
import { imagenProducto } from '../../services/productoService';
import { useCarrito } from '../../context/CarritoContext';
import './Carrito.css';

const euros = (valor) => `${valor.toFixed(2)} €`;

export default function Carrito() {
  const { carrito, unidades, esCliente, sesionIniciada, cargando, cambiarCantidad, quitar, comprar } = useCarrito();

  // Producto que se está modificando (para el loader de su fila)
  const [ocupado, setOcupado] = useState(null);
  const [comprando, setComprando] = useState(false);
  const [checkoutAbierto, setCheckoutAbierto] = useState(false);
  // Resultado de la última acción: { tipo: 'ok' | 'error', texto }
  const [mensaje, setMensaje] = useState(null);

  // Ejecuta una acción sobre una línea del carrito mostrando su loader y el error si falla
  const conLoader = async (idProducto, accion) => {
    setOcupado(idProducto);
    setMensaje(null);
    try {
      await accion();
    } catch (error) {
      setMensaje({ tipo: 'error', texto: error.message });
    } finally {
      setOcupado(null);
    }
  };

  const cambiar = (item, cantidad) => {
    if (cantidad < 1) return;
    conLoader(item.producto.id_producto, () => cambiarCantidad(item.producto.id_producto, cantidad));
  };

  const eliminar = (item) =>
    conLoader(item.producto.id_producto, () => quitar(item.producto.id_producto));

  const finalizarCompra = async () => {
    setComprando(true);
    setMensaje(null);
    try {
      const { comprados, fallidos } = await comprar();
      setCheckoutAbierto(false);

      if (fallidos.length === 0) {
        setMensaje({ tipo: 'ok', texto: `Compra realizada con éxito: ${comprados.join(', ')}.` });
      } else {
        const errores = fallidos.map((f) => `${f.nombre} (${f.mensaje})`).join('; ');
        const hechos = comprados.length > 0 ? `Comprado: ${comprados.join(', ')}. ` : '';
        setMensaje({ tipo: 'error', texto: `${hechos}No se pudo comprar: ${errores}. Esos productos siguen en tu carrito.` });
      }
    } catch (error) {
      setCheckoutAbierto(false);
      setMensaje({ tipo: 'error', texto: error.message });
    } finally {
      setComprando(false);
    }
  };

  // ------------------------------------------------------------------ casos sin carrito

  let aviso = null;
  if (!sesionIniciada) aviso = 'Inicia sesión como cliente para ver tu carrito.';
  else if (cargando) aviso = 'Cargando carrito...';
  else if (!esCliente) aviso = 'Solo los clientes tienen carrito.';

  return (
    <div id="carrito" className="bg-gradient">
      <section>
        <div className="section-label">Official Merch</div>
        <h2>TU CARRITO</h2>

        {mensaje && <p className={`mensaje-resultado ${mensaje.tipo}`}>{mensaje.texto}</p>}

        {aviso && <p className="carrito-estado">{aviso}</p>}

        {!aviso && carrito.items.length === 0 && (
          <div className="carrito-vacio">
            <p>Tu carrito está vacío.</p>
            <Link to="/tienda" className="btn-nav">Ir a la tienda</Link>
          </div>
        )}

        {!aviso && carrito.items.length > 0 && (
          <div className="carrito-layout">
            <ul className="carrito-lista">
              {carrito.items.map((item) => {
                const { producto, cantidad, subtotal } = item;
                const fila = ocupado === producto.id_producto;
                const bloqueado = ocupado !== null || comprando;

                return (
                  <li key={producto.id_producto} className="carrito-item">
                    {imagenProducto(producto) && (
                      <img src={imagenProducto(producto)} alt={producto.nombre} />
                    )}

                    <div className="carrito-item-info">
                      <span className="carrito-item-nombre">{producto.nombre}</span>
                      <small>{euros(producto.precio)} / unidad · {producto.stock} disponibles</small>
                    </div>

                    <div className="carrito-cantidad">
                      <button
                        onClick={() => cambiar(item, cantidad - 1)}
                        disabled={bloqueado || cantidad <= 1}
                        aria-label="Quitar una unidad"
                      >−</button>
                      <span>
                        {fila ? <i className="fa-solid fa-circle-notch fa-spin"></i> : cantidad}
                      </span>
                      <button
                        onClick={() => cambiar(item, cantidad + 1)}
                        disabled={bloqueado || cantidad >= producto.stock}
                        aria-label="Añadir una unidad"
                      >+</button>
                    </div>

                    <strong className="carrito-subtotal">{euros(subtotal)}</strong>

                    <button
                      className="carrito-eliminar"
                      onClick={() => eliminar(item)}
                      disabled={bloqueado}
                      aria-label={`Quitar ${producto.nombre} del carrito`}
                    >
                      <i className="fa-solid fa-trash"></i>
                    </button>
                  </li>
                );
              })}
            </ul>

            <aside className="carrito-resumen">
              <h3>Resumen</h3>
              <div className="carrito-resumen-fila">
                <span>Productos</span><span>{unidades}</span>
              </div>
              <div className="carrito-resumen-fila carrito-total">
                <span>Total</span><span>{euros(carrito.total)}</span>
              </div>
              <button
                className="btn-nav"
                onClick={() => setCheckoutAbierto(true)}
                disabled={ocupado !== null || comprando}
              >
                Finalizar compra
              </button>
              <Link to="/tienda" className="carrito-seguir">← Seguir comprando</Link>
            </aside>
          </div>
        )}
      </section>

      <ModalCheckout
        isOpen={checkoutAbierto}
        onClose={() => !comprando && setCheckoutAbierto(false)}
        ticketData={carrito}
        onConfirm={finalizarCompra}
        loading={comprando}
        checkoutType="carrito"
      />
    </div>
  );
}
