import { useCallback, useEffect, useMemo, useState } from 'react';
import { onAuthStateChanged } from 'firebase/auth';
import { auth } from '../firebase/firebaseConfig';
import { obtenerUsuario } from '../firebase/userRoleService';
import {
  obtenerCarrito,
  anadirAlCarrito,
  cambiarCantidadCarrito,
  quitarDelCarrito,
  comprarCarrito,
} from '../services/productoService';
import { CarritoContext } from './CarritoContext';

const CARRITO_VACIO = { items: [], total: 0 };

// Guarda el carrito del cliente que ha iniciado sesión. Solo los clientes tienen carrito:
// para el resto (sin sesión, proveedor o admin) se queda vacío y esCliente es false.
export default function CarritoProvider({ children }) {
  const [carrito, setCarrito] = useState(CARRITO_VACIO);
  const [esCliente, setEsCliente] = useState(false);
  const [sesionIniciada, setSesionIniciada] = useState(false);
  const [cargando, setCargando] = useState(false);

  // Averigua el rol del usuario con sesión y carga su carrito. Devuelve true si es cliente.
  // Se llama al iniciar o cerrar sesión y también se puede llamar a mano (p. ej. justo después
  // de registrarse, cuando Usuario aún no tenía el perfil al cambiar la sesión).
  const sincronizar = useCallback(async () => {
    const user = auth.currentUser;
    setSesionIniciada(!!user);
    if (!user) {
      setEsCliente(false);
      setCarrito(CARRITO_VACIO);
      return false;
    }

    setCargando(true);
    try {
      const usuario = await obtenerUsuario();
      const cliente = usuario?.rol === 'cliente';
      setEsCliente(cliente);
      setCarrito(cliente ? await obtenerCarrito() : CARRITO_VACIO);
      return cliente;
    } catch (error) {
      console.error('Error al cargar el carrito:', error);
      setEsCliente(false);
      setCarrito(CARRITO_VACIO);
      return false;
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => onAuthStateChanged(auth, () => { sincronizar(); }), [sincronizar]);

  // Cada operación devuelve el carrito actualizado, así que se guarda tal cual.
  const anadir = useCallback(async (idProducto, cantidad = 1) => {
    setCarrito(await anadirAlCarrito(idProducto, cantidad));
  }, []);

  const cambiarCantidad = useCallback(async (idProducto, cantidad) => {
    setCarrito(await cambiarCantidadCarrito(idProducto, cantidad));
  }, []);

  const quitar = useCallback(async (idProducto) => {
    setCarrito(await quitarDelCarrito(idProducto));
  }, []);

  const recargar = useCallback(async () => {
    setCarrito(await obtenerCarrito());
  }, []);

  // Compra todo y vuelve a pedir el carrito: quedan solo las líneas que no se pudieron comprar.
  const comprar = useCallback(async () => {
    try {
      return await comprarCarrito(carrito);
    } finally {
      await recargar().catch((error) => console.error('Error al recargar el carrito:', error));
    }
  }, [carrito, recargar]);

  const unidades = carrito.items.reduce((suma, item) => suma + item.cantidad, 0);

  const valor = useMemo(() => ({
    carrito, unidades, esCliente, sesionIniciada, cargando,
    sincronizar, anadir, cambiarCantidad, quitar, recargar, comprar,
  }), [carrito, unidades, esCliente, sesionIniciada, cargando, sincronizar, anadir, cambiarCantidad, quitar, recargar, comprar]);

  return <CarritoContext.Provider value={valor}>{children}</CarritoContext.Provider>;
}
