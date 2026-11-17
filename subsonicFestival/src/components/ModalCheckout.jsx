import { useEffect, useState } from 'react';

export default function ModalCheckout({ isOpen, onClose, ticketData, onConfirm, loading = false, checkoutType = 'festival' }) {
  const [nombre, setNombre] = useState('');
  const [email, setEmail] = useState('');
  const [tarjeta, setTarjeta] = useState('');
  const [errorFormulario, setErrorFormulario] = useState('');
  const esCarrito = checkoutType === 'carrito';

  useEffect(() => {
    if (isOpen) {
      setNombre('');
      setEmail('');
      setTarjeta('');
      setErrorFormulario('');
    }
  }, [isOpen, checkoutType]);

  if (!isOpen) return null; // Si no está abierto, no renderiza nada

  const emailEsValido = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
  const tarjetaNormalizada = tarjeta.replace(/\s+/g, '');
  const tarjetaEsValida = /^\d{16}$/.test(tarjetaNormalizada);
  const formularioValido = nombre.trim().length > 1 && emailEsValido && tarjetaEsValida;

  const confirmarCompra = () => {
    if (!formularioValido) {
      setErrorFormulario('Completa nombre, email y tarjeta (16 dígitos) para continuar.');
      return;
    }

    if (!loading && onConfirm) {
      onConfirm({ nombre: nombre.trim(), email: email.trim(), tarjeta: tarjetaNormalizada });
    }
  };
  
  return (
    <div className="modal-overlay activo" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h3>{esCarrito ? 'FINALIZAR COMPRA' : 'COMPRAR ENTRADA'}</h3>
        <p>Resumen de tu pedido</p>
        
        <div className="checkout-resumen">
          {esCarrito ? (
            // ticketData es el carrito: { items: [{ producto, cantidad, subtotal }], total }
            ticketData?.items?.map(({ producto, cantidad, subtotal }) => (
              <div className="checkout-fila" key={producto.id_producto}>
                <span>{producto.nombre} <small>x{cantidad}</small></span>
                <span>{subtotal.toFixed(2)} €</span>
              </div>
            ))
          ) : (
            <>
              <div className="checkout-fila"><span>Evento</span><span>{ticketData?.evento}</span></div>
              <div className="checkout-fila"><span>Fecha</span><span>{ticketData?.fecha}</span></div>
              <div className="checkout-fila"><span>Lugar</span><span>{ticketData?.lugar}</span></div>
              <div className="checkout-fila"><span>Tipo</span><span>{ticketData?.tipo}</span></div>
            </>
          )}
          <div className="checkout-fila">
            <span>Total</span>
            <span>{esCarrito ? ticketData?.total?.toFixed(2) : ticketData?.precio} €</span>
          </div>
        </div>

        <div className="campo">
          <label>Nombre completo</label>
          <input
            type="text"
            placeholder="Tu nombre"
            value={nombre}
            onChange={(e) => {
              setNombre(e.target.value);
              if (errorFormulario) setErrorFormulario('');
            }}
            required
          />
        </div>
        <div className="campo">
          <label>Email</label>
          <input
            type="email"
            placeholder="tu@email.com"
            value={email}
            onChange={(e) => {
              setEmail(e.target.value);
              if (errorFormulario) setErrorFormulario('');
            }}
            required
          />
        </div>
        <div className="campo">
          <label>Tarjeta</label>
          <input
            type="text"
            placeholder="0000000000000000"
            value={tarjeta}
            onChange={(e) => {
              const soloDigitos = e.target.value.replace(/\D/g, '').slice(0, 16);
              setTarjeta(soloDigitos);
              if (errorFormulario) setErrorFormulario('');
            }}
            required
            inputMode="numeric"
            maxLength={16}
          />
        </div>

        {errorFormulario && <p className="auth-error">{errorFormulario}</p>}
        
        <div className="modal-btns">
          <button className="btn-cerrar" onClick={onClose} disabled={loading}>Cancelar</button>
          <button className="btn-login" onClick={confirmarCompra} disabled={loading}>
            {loading ? 'Procesando...' : 'Confirmar compra →'}
          </button>
        </div>
      </div>
    </div>
  );
}