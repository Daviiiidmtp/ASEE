import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { obtenerCatalogo, imagenProducto } from '../../services/productoService';
import { useCarrito } from '../../context/CarritoContext';
import './Tienda.css';

export default function Tienda() {
    const { carrito, unidades, esCliente, sesionIniciada, sincronizar, anadir } = useCarrito();

    const [productos, setProductos] = useState([]);
    const [cargando, setCargando] = useState(true);
    const [errorCatalogo, setErrorCatalogo] = useState('');

    // Producto que se está añadiendo (para mostrar el loader en su botón)
    const [anadiendo, setAnadiendo] = useState(null);
    // Resultado de la última acción: { tipo: 'ok' | 'error', texto }
    const [mensaje, setMensaje] = useState(null);

    useEffect(() => {
        obtenerCatalogo()
            .then(setProductos)
            .catch((error) => {
                console.error('Error al cargar el catálogo:', error);
                setErrorCatalogo(error.message);
            })
            .finally(() => setCargando(false));
    }, []);

    // Unidades de un producto que ya hay en el carrito
    const unidadesEnCarrito = (idProducto) =>
        carrito.items.find((item) => item.producto.id_producto === idProducto)?.cantidad || 0;

    const anadirAlCarrito = async (producto) => {
        if (!sesionIniciada) {
            setMensaje({ tipo: 'error', texto: 'Debes iniciar sesión para comprar merchandising.' });
            return;
        }

        setAnadiendo(producto.id_producto);
        setMensaje(null);
        try {
            // Si acaba de registrarse puede que aún no se supiera su rol: se vuelve a comprobar.
            const cliente = esCliente || await sincronizar();
            if (!cliente) {
                setMensaje({ tipo: 'error', texto: 'Solo los clientes pueden comprar en la tienda.' });
                return;
            }
            await anadir(producto.id_producto, 1);
            setMensaje({ tipo: 'ok', texto: `${producto.nombre} añadido al carrito.` });
        } catch (error) {
            setMensaje({ tipo: 'error', texto: error.message });
        } finally {
            setAnadiendo(null);
        }
    };

    return (
        <div id="tienda" className="bg-gradient">
            <section>
                <div className="section-label">Official Merch</div>
                <h2>TIENDA SUBSONIC</h2>

                {esCliente && (
                    <div className="tienda-barra">
                        <Link to="/carrito" className="btn-nav">
                            <i className="fa-solid fa-cart-shopping"></i> Ver carrito ({unidades})
                        </Link>
                    </div>
                )}

                {mensaje && (
                    <p className={`mensaje-resultado ${mensaje.tipo}`}>
                        {mensaje.texto}
                        {mensaje.tipo === 'ok' && <> <Link to="/carrito">Ir al carrito →</Link></>}
                    </p>
                )}

                {cargando && <p className="tienda-estado">Cargando catálogo...</p>}
                {!cargando && errorCatalogo && <p className="tienda-estado">{errorCatalogo}</p>}
                {!cargando && !errorCatalogo && productos.length === 0 && (
                    <p className="tienda-estado">No hay productos en la tienda.</p>
                )}

                <div className="tienda-grid">
                    {productos.map((producto) => {
                        const enCarrito = unidadesEnCarrito(producto.id_producto);
                        const agotado = producto.stock <= 0;
                        const sinMasStock = enCarrito >= producto.stock;
                        const ocupado = anadiendo === producto.id_producto;

                        let textoBoton = <><i className="fa-solid fa-cart-plus"></i> Añadir al carrito</>;
                        if (ocupado) textoBoton = <><i className="fa-solid fa-circle-notch fa-spin"></i> Añadiendo...</>;
                        else if (agotado) textoBoton = 'Agotado';
                        else if (sinMasStock) textoBoton = 'Sin más stock';

                        return (
                            <div key={producto.id_producto} className="producto-card">
                                {imagenProducto(producto) && (
                                    <img src={imagenProducto(producto)} alt={producto.nombre} />
                                )}
                                <div className="producto-info">
                                    <span>{producto.nombre}</span>
                                    {producto.descripcion && <small>{producto.descripcion}</small>}
                                    <strong>{producto.precio.toFixed(2)} €</strong>
                                    <small className={agotado ? 'producto-agotado' : 'producto-stock'}>
                                        {agotado ? 'Sin stock' : `${producto.stock} disponibles`}
                                        {enCarrito > 0 && ` · ${enCarrito} en tu carrito`}
                                    </small>
                                    <button
                                        className="btn-nav"
                                        onClick={() => anadirAlCarrito(producto)}
                                        disabled={agotado || sinMasStock || anadiendo !== null}
                                    >
                                        {textoBoton}
                                    </button>
                                </div>
                            </div>
                        );
                    })}
                </div>
            </section>
        </div>
    );
}
