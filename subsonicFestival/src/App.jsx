import { BrowserRouter, Routes, Route, useLocation } from 'react-router-dom';
import { useEffect } from 'react';
import Navbar from './components/NavBar';
import Footer from './components/Footer';
import Inicio from './pages/Inicio';
import Perfil from './pages/Perfil/Perfil';
import Tienda from './pages/Tienda/Tienda';
import Carrito from './pages/Carrito/Carrito';
import Calendario from './pages/CalendarioEventos/CalendarioEventos';
import DetallesEventos from './components/DetallesEventos/DetallesEventos';
import PerfilAdmin from './components/PerfilAdmin/PerfilAdmin';
import CarritoProvider from './context/CarritoProvider';

function ScrollToHash() {
  const location = useLocation();

  useEffect(() => {
    if (!location.hash) {
      window.scrollTo({ top: 0, behavior: 'smooth' });
      return;
    }

    const id = location.hash.replace('#', '');
    const element = document.getElementById(id);

    if (element) {
      element.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }, [location]);

  return null;
}

function App() {
  return (
    <BrowserRouter>
      {/* El carrito se comparte entre el Navbar, la Tienda y la página del carrito */}
      <CarritoProvider>
        <ScrollToHash />
        {/* El Navbar y Footer están fuera de las Routes para que se vean siempre */}
        <Navbar />

        <Routes>
          <Route path="/" element={<Inicio />} />
          <Route path="/perfil" element={<Perfil />} />
          <Route path="/calendario" element={<Calendario />} />
          <Route path="/evento/:id" element={<DetallesEventos />} />
          <Route path="/tienda" element={<Tienda />} />
          <Route path="/carrito" element={<Carrito />} />
        </Routes>

        <Footer />
      </CarritoProvider>
    </BrowserRouter>
  );
}

export default App;