import { createContext, useContext } from 'react';

// Carrito del cliente compartido por toda la app (Navbar, Tienda y página del carrito).
// Lo rellena CarritoProvider.
export const CarritoContext = createContext(null);

export const useCarrito = () => {
  const contexto = useContext(CarritoContext);
  if (!contexto) {
    throw new Error('useCarrito debe usarse dentro de <CarritoProvider>.');
  }
  return contexto;
};
