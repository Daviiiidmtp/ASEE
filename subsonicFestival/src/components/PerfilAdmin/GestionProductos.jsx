import { useEffect, useState } from 'react';
import {
  obtenerProductos,
  crearProducto,
  actualizarProducto,
  eliminarProducto,
} from '../../services/productoService';

const FORMULARIO_VACIO = { nombre: '', descripcion: '', precio: '', imagen: '', stock: '' };

// Pasa el formulario al cuerpo que espera Productos (ProductoRequest)
const aPeticion = (formulario) => ({
  nombre: formulario.nombre.trim(),
  descripcion: formulario.descripcion.trim(),
  precio: Number(formulario.precio),
  imagen: formulario.imagen.trim() || null,
  stock: Number(formulario.stock),
});

// Sección "Gestión de Tienda" del panel de administración: alta, edición y baja de productos.
export default function GestionProductos() {
  const [productos, setProductos] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [formulario, setFormulario] = useState(FORMULARIO_VACIO);
  // id del producto que se está editando (null = se está creando uno nuevo)
  const [idEnEdicion, setIdEnEdicion] = useState(null);
  const [guardando, setGuardando] = useState(false);
  const [eliminando, setEliminando] = useState(null);
  // Resultado de la última acción: { ok: boolean, texto }
  const [mensaje, setMensaje] = useState(null);

  const cargarProductos = () =>
    obtenerProductos()
      .then(setProductos)
      .catch((error) => setMensaje({ ok: false, texto: error.message }))
      .finally(() => setCargando(false));

  useEffect(() => {
    cargarProductos();
  }, []);

  const cambiarCampo = (campo) => (e) => setFormulario({ ...formulario, [campo]: e.target.value });

  const editar = (producto) => {
    setIdEnEdicion(producto.id_producto);
    setFormulario({
      nombre: producto.nombre,
      descripcion: producto.descripcion,
      precio: String(producto.precio),
      imagen: producto.imagen || '',
      stock: String(producto.stock),
    });
    setMensaje(null);
  };

  const cancelarEdicion = () => {
    setIdEnEdicion(null);
    setFormulario(FORMULARIO_VACIO);
  };

  const guardar = async (e) => {
    e.preventDefault();
    const datos = aPeticion(formulario);
    if (!datos.nombre) {
      setMensaje({ ok: false, texto: 'El nombre es obligatorio.' });
      return;
    }
    if (formulario.precio === '' || formulario.stock === '') {
      setMensaje({ ok: false, texto: 'Indica el precio y el stock.' });
      return;
    }

    setGuardando(true);
    setMensaje(null);
    try {
      if (idEnEdicion) {
        await actualizarProducto(idEnEdicion, datos);
        setMensaje({ ok: true, texto: `Producto ${idEnEdicion} actualizado.` });
      } else {
        const creado = await crearProducto(datos);
        setMensaje({ ok: true, texto: `Producto ${creado.id_producto} creado.` });
      }
      cancelarEdicion();
      await cargarProductos();
    } catch (error) {
      setMensaje({ ok: false, texto: error.message });
    } finally {
      setGuardando(false);
    }
  };

  const eliminar = async (producto) => {
    if (!window.confirm(`¿Eliminar "${producto.nombre}"? También se quitará de los carritos de los clientes.`)) return;

    setEliminando(producto.id_producto);
    setMensaje(null);
    try {
      const respuesta = await eliminarProducto(producto.id_producto);
      setMensaje({ ok: true, texto: respuesta.mensaje || 'Producto eliminado.' });
      if (idEnEdicion === producto.id_producto) cancelarEdicion();
      await cargarProductos();
    } catch (error) {
      setMensaje({ ok: false, texto: error.message });
    } finally {
      setEliminando(null);
    }
  };

  return (
    <div className="dashboard-section active">
      <header className="section-header">
        <h2><i className="fa-solid fa-shirt"></i> Gestión de Tienda</h2>
        <p>Productos de merchandising que se venden en la tienda.</p>
      </header>

      <form className="evento-form gestion-productos-form" onSubmit={guardar}>
        <h3>{idEnEdicion ? `Editar producto ${idEnEdicion}` : 'Nuevo producto'}</h3>

        <div className="gestion-productos-campos">
          <label>
            Nombre
            <input type="text" value={formulario.nombre} onChange={cambiarCampo('nombre')} placeholder="Ej: Camiseta Oficial" />
          </label>
          <label>
            Descripción
            <input type="text" value={formulario.descripcion} onChange={cambiarCampo('descripcion')} placeholder="Ej: Tallas XS, S, M, L y XL" />
          </label>
          <label>
            Precio (€)
            <input type="number" min="0" step="0.01" value={formulario.precio} onChange={cambiarCampo('precio')} />
          </label>
          <label>
            Stock
            <input type="number" min="0" step="1" value={formulario.stock} onChange={cambiarCampo('stock')} />
          </label>
          <label>
            Imagen (archivo de /public, opcional)
            <input type="text" value={formulario.imagen} onChange={cambiarCampo('imagen')} placeholder="Ej: camiseta.jpg" />
          </label>
        </div>

        {mensaje && (
          <p className={`mensaje-resultado ${mensaje.ok ? 'ok' : 'error'}`}>{mensaje.texto}</p>
        )}

        <div className="gestion-productos-botones">
          <button type="submit" disabled={guardando}>
            {guardando && <i className="fa-solid fa-circle-notch fa-spin"></i>}{' '}
            {idEnEdicion ? 'Guardar cambios' : 'Crear producto'}
          </button>
          {idEnEdicion && (
            <button type="button" className="btn-secondary" onClick={cancelarEdicion} disabled={guardando}>
              Cancelar
            </button>
          )}
        </div>
      </form>

      {cargando ? (
        <p>Cargando productos...</p>
      ) : (
        <table className="usuarios-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Nombre</th>
              <th>Precio</th>
              <th>Stock</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {productos.length === 0 && (
              <tr><td colSpan="5">No hay productos.</td></tr>
            )}
            {productos.map((producto) => (
              <tr key={producto.id_producto}>
                <td>{producto.id_producto}</td>
                <td>{producto.nombre}</td>
                <td>{producto.precio.toFixed(2)} €</td>
                <td>{producto.stock}</td>
                <td className="gestion-productos-acciones">
                  <button className="btn-secondary" onClick={() => editar(producto)} disabled={eliminando !== null}>
                    <i className="fa-solid fa-pen"></i> Editar
                  </button>
                  <button className="btn-secondary" onClick={() => eliminar(producto)} disabled={eliminando !== null}>
                    {eliminando === producto.id_producto
                      ? <i className="fa-solid fa-circle-notch fa-spin"></i>
                      : <i className="fa-solid fa-trash"></i>} Eliminar
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
