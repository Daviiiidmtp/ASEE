import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { signOut } from 'firebase/auth';
import { auth } from '../../firebase/firebaseConfig';
import { obtenerTodosUsuarios, obtenerEstadisticasAdmin, obtenerControlProveedoresAdmin, actualizarRolUsuario, obtenerVentasPorEventoAdmin } from '../../firebase/userRoleService';

import { obtenerFestivales, guardarFestival, eliminarFestival } from '../../services/eventoService';
import { obtenerArtistas, guardarHorario, eliminarHorario } from '../../services/artistaService';
import { obtenerEspacios, crearEspacio as crearEspacioServicio, actualizarEspacio as actualizarEspacioServicio, eliminarEspacio as eliminarEspacioServicio } from '../../services/espacioService';

import GestionProductos from './GestionProductos';

import './PerfilAdmin.css';

export default function PerfilAdmin({ datos }) {
  // Estado para controlar qué sección del menú está activa
  const [seccionActiva, setSeccionActiva] = useState('overview');
  
  const [eventos, setEventos] = useState([]);
  const [espacios, setEspacios] = useState([]); 
  const [estadisticas, setEstadisticas] = useState({
    entradas_vendidas: 0,
    ingresos_totales: 0,
    proveedores_activos: 0,
  });

    const [ventasPorEvento, setVentasPorEvento] = useState([]);


  const [nuevoEspacioData, setNuevoEspacioData] = useState({
    id_festival: '',
    tipo: '', 
    tamaño: 'Grande', // valor por defecto
    precio: 0,
    capacidad_maxima: 1,
    ubicacion: '',
    desc: '',
    dimensiones: '',
    servicios: ''
  });
  const [espacioEnEdicion, setEspacioEnEdicion] = useState(null);

  const [proveedores, setProveedores] = useState([]);

  const [cargando, setCargando] = useState(true);
  const [artistas, setArtistas] = useState([]);

    useEffect(() => {
      const cargarDatos = async () => {
        try {
          // Cargar Eventos (microservicio de Eventos) y artistas (microservicio de Artistas)
          setEventos(await obtenerFestivales().catch((error) => {
            console.error("Error cargando festivales:", error);
            return [];
          }));
          setArtistas(await obtenerArtistas().catch(() => []));

          // Cargar Espacios (microservicio de Espacios)
          setEspacios(await obtenerEspacios().catch((error) => {
            console.error("Error cargando espacios:", error);
            return [];
          }));

        } catch (error) {
          console.error("Error cargando datos:", error);
        } finally {
          setCargando(false);
        }
      };
      cargarDatos();
    }, [seccionActiva]); // Importante que dependa de seccionActiva para refrescar

    // Función para obtener cuántas parcelas tiene un festival específico
    const obtenerConteoEspacios = (festivalId) => {
      // Filtramos la lista de espacios que ya tenemos en el estado por el ID del festival
      return espacios.filter(esp => esp.id_festival === festivalId).length;
    };

    useEffect(() => {
      const cargarEstadisticas = async () => {
        try {
          const datos = await obtenerEstadisticasAdmin();
          setEstadisticas(datos);
        } catch (error) {
          console.error('Error al cargar estadisticas admin:', error);
        }
      };

      if (seccionActiva === 'overview' || seccionActiva === 'finanzas') {
        cargarEstadisticas();
      }
    }, [seccionActiva]);

    useEffect(() => {
      const cargarVentasPorEvento = async () => {
        try {
          const datos = await obtenerVentasPorEventoAdmin();
          setVentasPorEvento(Array.isArray(datos) ? datos : []);
        } catch (error) {
          console.error('Error al cargar ventas por evento:', error);
          setVentasPorEvento([]);
        }
      };

      if (seccionActiva === 'finanzas') {
        cargarVentasPorEvento();
      }
    }, [seccionActiva]);

    useEffect(() => {
      const cargarProveedores = async () => {
        try {
          const datos = await obtenerControlProveedoresAdmin();
          setProveedores(Array.isArray(datos) ? datos : []);
        } catch (error) {
          console.error('Error al cargar control de proveedores:', error);
          setProveedores([]);
        }
      };

      if (seccionActiva === 'proveedores') {
        cargarProveedores();
      }
    }, [seccionActiva]);

  const [nuevoEvento, setNuevoEvento] = useState({ 
    titulo: '',
    img: '',
    pais: '',
    ubicacion: '', 
    fechaInicio: '', // AAAA-MM-DD
    fechaFin: '',
    desc: '',
    precioDia: '',
    precioFinde: '',
    horarios: [] // Lista de escenarios: { stage: '', acts: [{ artist, id_artista, id_espacio, time, id_horario }] }
  });

  // Controla si estamos creando (null) o editando un ID específico
  const [eventoEnEdicion, setEventoEnEdicion] = useState(null);

  // Variables temporales para los inputs de artistas
  const [tempStage, setTempStage] = useState('');
  const [tempArtista, setTempArtista] = useState('');
  const [tempHora, setTempHora] = useState('');
  const [tempEspacio, setTempEspacio] = useState('');
  // Acto que se está editando (se sustituye al darle al "+") y resultado del último "+"
  const [actoEnEdicion, setActoEnEdicion] = useState(null);
  const [mensajeHorario, setMensajeHorario] = useState(null); // { ok: boolean, texto: string }
  // Petición en curso: texto del loader de horarios ("Guardando horario...") y del festival
  const [cargandoHorario, setCargandoHorario] = useState(null);
  const [guardandoFestival, setGuardandoFestival] = useState(false);
  // Pases que ya tiene el festival que se edita (para no duplicarlos)
  const [pasesEnEdicion, setPasesEnEdicion] = useState([]);

  const [usuarios, setUsuarios] = useState([]);
  const navigate = useNavigate();

  const totalAdministradores = usuarios.filter((u) => (u.rol || '').toLowerCase() === 'admin').length;
  const totalProveedores = usuarios.filter((u) => (u.rol || '').toLowerCase() === 'proveedor').length;

  const cerrarSesion = async () => {
    await signOut(auth);
    navigate('/');
  };

  // Función para cargar los datos en el formulario al pulsar "Editar"
  const handleEditarClic = (evento) => {
    // La ubicación guarda el país al final: "Dreamville Grounds, Boom, Bélgica"
    const ubicacionSinPais = evento.pais && (evento.ubicacion || '').endsWith(`, ${evento.pais}`)
      ? evento.ubicacion.slice(0, -(evento.pais.length + 2))
      : (evento.ubicacion || '');

    setNuevoEvento({
      titulo: evento.titulo || '',
      img: evento.img || '',
      pais: evento.pais || '',
      ubicacion: ubicacionSinPais,
      fechaInicio: (evento.fechaInicio || '').slice(0, 10),
      fechaFin: (evento.fechaFin || '').slice(0, 10),
      desc: evento.desc || '',
      precioDia: evento.precios?.day ?? '',
      precioFinde: evento.precios?.weekend ?? '',
      horarios: (evento.horarios || []).map((h) => ({ ...h, acts: h.acts.map((a) => ({ ...a })) }))
    });
    setPasesEnEdicion(evento.pases || []);
    setEventoEnEdicion(evento.id);
    setActoEnEdicion(null);
    setMensajeHorario(null);
    window.scrollTo({ top: 0, behavior: 'smooth' }); // Sube al formulario
  };

  // Función para limpiar el formulario y cancelar edición
  const handleCancelarEdicion = () => {
    setNuevoEvento({ 
      titulo: '', img: '', pais: '', ubicacion: '', fechaInicio: '', fechaFin: '', desc: '', 
      precioDia: '', precioFinde: '', horarios: [] 
    });
    setPasesEnEdicion([]);
    setEventoEnEdicion(null);
    setActoEnEdicion(null);
    setMensajeHorario(null);
  };

  // Función para eliminar un artista de un escenario. Si el festival ya existe, el
  // horario se borra al momento en Artistas.
  const handleEliminarActo = async (stageIndex, actIndex) => {
    const acto = nuevoEvento.horarios[stageIndex].acts[actIndex];
    const escenario = nuevoEvento.horarios[stageIndex].stage;

    if (cargandoHorario) return;
    let texto = `Quitado de la lista: ${acto.artist} en ${escenario}.`;
    if (eventoEnEdicion && acto.id_horario) {
      if (!window.confirm(`¿Eliminar el horario de ${acto.artist} en ${escenario} a las ${acto.time}?`)) {
        return;
      }
      setCargandoHorario(`Eliminando el horario de ${acto.artist}...`);
      try {
        await eliminarHorario(acto.id_horario);
        texto = `Horario eliminado: ${acto.artist} en ${escenario} a las ${acto.time}.`;
        setEventos(await obtenerFestivales().catch(() => eventos));
      } catch (error) {
        setMensajeHorario({ ok: false, texto: `No se ha eliminado el horario: ${error.message}` });
        return;
      } finally {
        setCargandoHorario(null);
      }
    }

    // Lo quitamos de la lista; si el escenario se queda vacío, desaparece también
    const nuevosHorarios = nuevoEvento.horarios
      .map((h, i) => (i === stageIndex ? { ...h, acts: h.acts.filter((_, j) => j !== actIndex) } : h))
      .filter(h => h.acts.length > 0);
    setNuevoEvento({ ...nuevoEvento, horarios: nuevosHorarios });
    if (actoEnEdicion === acto) {
      setActoEnEdicion(null);
    }
    setMensajeHorario({ ok: true, texto });
  };

  // Función para poder modificar los artistas de un evento que se quiera editar
  const handleCargarActoParaEditar = (stageIndex, actIndex) => {
    const acto = nuevoEvento.horarios[stageIndex].acts[actIndex];
    const escenario = nuevoEvento.horarios[stageIndex].stage;

    // Subimos los datos a campos temporales. El acto sigue en la lista hasta que se
    // guarde con el "+", que lo sustituye (y conserva su id_horario).
    setTempStage(escenario);
    setTempArtista(String(acto.id_artista));
    setTempHora(acto.time);
    setTempEspacio(acto.id_espacio ? String(acto.id_espacio) : '');
    setActoEnEdicion(acto);
    setMensajeHorario({ ok: true, texto: `Editando ${acto.artist}: cambia los datos y pulsa "+" para guardar.` });
  };

  // Botón "+": guarda el horario. Si el festival ya existe, lo crea o lo actualiza en
  // Artistas al momento; si el festival es nuevo, se guardará al publicarlo.
  const handleGuardarActo = async () => {
    if (cargandoHorario) return;
    if (!tempStage || !tempArtista || !tempHora || !tempEspacio) {
      setMensajeHorario({ ok: false, texto: 'Rellena escenario, artista, hora y espacio.' });
      return;
    }
    if (!Number.isInteger(Number(tempEspacio)) || Number(tempEspacio) < 1) {
      setMensajeHorario({ ok: false, texto: 'El ID del espacio debe ser un número entero mayor que 0.' });
      return;
    }
    const artista = artistas.find(a => String(a.id_artista) === String(tempArtista));
    const acto = {
      artist: artista ? artista.nombre : `Artista ${tempArtista}`,
      id_artista: Number(tempArtista),
      time: tempHora.slice(0, 5),
      id_espacio: Number(tempEspacio),
    };

    // Ya existe si es el acto que se está editando o si el artista ya actúa en ese espacio
    // (Artistas no permite dos horarios del mismo artista en el mismo festival y espacio)
    const todos = nuevoEvento.horarios.flatMap(h => h.acts);
    const existente = actoEnEdicion
      || todos.find(a => a.id_artista === acto.id_artista && a.id_espacio === acto.id_espacio);
    const idHorario = existente?.id_horario;

    let texto;
    if (eventoEnEdicion) {
      setCargandoHorario(`${idHorario ? 'Actualizando' : 'Creando'} el horario de ${acto.artist}...`);
      try {
        const guardado = await guardarHorario({
          id_horario: idHorario,
          id_festival: eventoEnEdicion,
          id_espacio: acto.id_espacio,
          id_artista: acto.id_artista,
          stage: tempStage,
          hora: acto.time,
        });
        acto.id_horario = guardado.id_horario;
        texto = `${idHorario ? 'Horario actualizado' : 'Horario creado'}: ${acto.artist} en ${tempStage} a las ${acto.time} (espacio ${acto.id_espacio}).`;
        setEventos(await obtenerFestivales().catch(() => eventos));
      } catch (error) {
        setMensajeHorario({ ok: false, texto: `No se ha guardado el horario: ${error.message}` });
        return;
      } finally {
        setCargandoHorario(null);
      }
    } else {
      if (idHorario === undefined && existente) {
        texto = `Actualizado en la lista: ${acto.artist} en ${tempStage} a las ${acto.time}. Se guardará al publicar el festival.`;
      } else {
        texto = `Añadido a la lista: ${acto.artist} en ${tempStage} a las ${acto.time}. Se guardará al publicar el festival.`;
      }
    }

    // Sustituye el acto anterior (si lo había) y lo coloca en su escenario
    const nuevosHorarios = nuevoEvento.horarios
      .map(h => ({ ...h, acts: h.acts.filter(a => a !== existente) }))
      .filter(h => h.acts.length > 0);
    const idx = nuevosHorarios.findIndex(h => h.stage === tempStage);
    if (idx > -1) {
      nuevosHorarios[idx] = { ...nuevosHorarios[idx], acts: [...nuevosHorarios[idx].acts, acto] };
    } else {
      nuevosHorarios.push({ stage: tempStage, acts: [acto] });
    }
    setNuevoEvento({ ...nuevoEvento, horarios: nuevosHorarios });
    setTempArtista(''); setTempHora(''); setTempEspacio('');
    setActoEnEdicion(null);
    setMensajeHorario({ ok: true, texto });
  };

  // Función para crear y actualizar la info de los eventos
  const handleCrearEvento = async (e) => {
    e.preventDefault();

    // Al crear hacen falta horarios. Al editar, los horarios ya se guardan con "+" y X.
    if (!eventoEnEdicion && nuevoEvento.horarios.length === 0) {
      alert("Error: Debes añadir al menos un escenario con el botón '+'");
      return;
    }

    if (nuevoEvento.fechaFin < nuevoEvento.fechaInicio) {
      alert("Error: La fecha de fin no puede ser anterior a la de inicio.");
      return;
    }

    // El país se guarda al final de la ubicación
    const ubicacion = nuevoEvento.pais
      ? `${nuevoEvento.ubicacion}, ${nuevoEvento.pais}`
      : nuevoEvento.ubicacion;

    setGuardandoFestival(true);
    try {
      await guardarFestival(
        { ...nuevoEvento, ubicacion, img: nuevoEvento.img || '/subsonic_belgica.jpg' },
        eventoEnEdicion,
        pasesEnEdicion
      );
      alert(eventoEnEdicion ? "¡FESTIVAL ACTUALIZADO CON ÉXITO!" : "¡FESTIVAL PUBLICADO CON ÉXITO!");

      // Recargamos la lista para ver los datos tal como los ha guardado el servidor
      setEventos(await obtenerFestivales());
      handleCancelarEdicion(); // Limpia el formulario y resetea estados
    } catch (error) {
      console.error("Error al guardar el festival:", error);
      alert(`Error: ${error.message}`);
    } finally {
      setGuardandoFestival(false);
    }
  };

  // Función para ELIMINAR un festival
  const handleEliminarFestival = async (id, titulo) => {
    // Pedimos confirmación para no borrar por accidente
    if (window.confirm(`¿Estás seguro de que quieres eliminar permanentemente el festival "${titulo}"?`)) {
      try {
        await eliminarFestival(id);
        alert("¡Festival eliminado con éxito!");
        setEventos(eventos.filter(ev => ev.id !== id));
      } catch (error) {
        console.error("Error al eliminar:", error);
        alert(`No se pudo eliminar el festival: ${error.message}`);
      }
    }
  };

  const handleRolChange = async (email, nuevoRol) => {
    try {
      const usuarioActualizado = await actualizarRolUsuario(email, nuevoRol);
      if (usuarioActualizado) {
        setUsuarios((prevUsuarios) => prevUsuarios.map((u) => (
          u.email === email ? { ...u, rol: usuarioActualizado.rol } : u
        )));
      }
    } catch (error) {
      alert('No se pudo actualizar el rol: ' + error.message);
    }
  };

  const resetFormularioEspacio = () => {
    setNuevoEspacioData({
      id_festival: '',
      tipo: '',
      tamaño: 'Grande',
      precio: 0,
      capacidad_maxima: 1,
      ubicacion: '',
      desc: '',
      dimensiones: '',
      servicios: ''
    });
    setEspacioEnEdicion(null);
  };
  
  // Función para crear parcelas/espacios libres en un festival
  const crearEspacio = async (nuevoEspacio) => {
    try {
      const objetoCreado = await crearEspacioServicio(nuevoEspacio);
      setEspacios(prev => [...prev, objetoCreado]); // Actualiza la tabla automáticamente
      alert("¡Parcela creada con éxito!");
      resetFormularioEspacio();
    } catch (error) {
      console.error("Error:", error);
      alert('Hubo un error al crear el espacio: ' + error.message);
    }
  };

  const actualizarEspacio = async (idEspacio, espacioActualizado) => {
    try {
      const objetoActualizado = await actualizarEspacioServicio(idEspacio, espacioActualizado);
      setEspacios(prev => prev.map((esp) => (esp.id === idEspacio ? objetoActualizado : esp)));
      alert('¡Parcela actualizada con éxito!');
      resetFormularioEspacio();
    } catch (error) {
      console.error('Error:', error);
      alert('Hubo un error al actualizar la parcela: ' + error.message);
    }
  };

  const eliminarEspacio = async (idEspacio) => {
    const confirmado = window.confirm('¿Seguro que quieres eliminar esta parcela? También se eliminan sus alquileres.');
    if (!confirmado) {
      return;
    }

    try {
      await eliminarEspacioServicio(idEspacio);
      setEspacios((prev) => prev.filter((esp) => esp.id !== idEspacio));
      if (espacioEnEdicion?.id === idEspacio) {
        resetFormularioEspacio();
      }
      alert('Parcela eliminada correctamente.');
    } catch (error) {
      console.error('Error:', error);
      alert('No se pudo eliminar la parcela: ' + error.message);
    }
  };

  const cargarEspacioParaEdicion = (espacio) => {
    setNuevoEspacioData({
      id_festival: espacio.id_festival || '',
      tipo: espacio.tipo || '',
      tamaño: espacio.tamaño || 'Grande',
      precio: Number(espacio.precio) || 0,
      capacidad_maxima: Number(espacio.capacidad_maxima) || 1,
      ubicacion: espacio.ubicacion || '',
      desc: espacio.descripcion || '',
      dimensiones: espacio.dimensiones || '',
      servicios: Array.isArray(espacio.servicios) ? espacio.servicios.join(', ') : (espacio.servicios || '')
    });
    setEspacioEnEdicion(espacio);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  // Carga de la lista de usuarios con los datos de la BD.
  useEffect(() => {
    if (seccionActiva === 'usuarios') {
      const cargarUsuarios = async () => {
        try {
          const datosBD = await obtenerTodosUsuarios();
          setUsuarios(datosBD);
        } catch (error) {
          alert("Error al cargar la lista de usuarios: " + error.message);
        }
      };
      cargarUsuarios();
    }
  }, [seccionActiva]);

  return (
    <main className="dashboard-container perfil-admin">
        
      {/* --- BARRA LATERAL (SIDEBAR) --- */}
      <aside className="dashboard-sidebar">
        <div className="user-profile-summary">
          <div className="user-avatar">
            <i className="fa-solid fa-crown"></i>
          </div>
          <h3>{datos.nombre} {datos.apellidos}</h3>
          <p className="user-role">Administrador de la página</p>
        </div>
        
        <div className="sidebar-nav">
          <ul>
            <li>
              <a href="#overview" className={seccionActiva === 'overview' ? 'active' : ''} onClick={(e) => { e.preventDefault(); setSeccionActiva('overview'); }}>
                <i className="fa-solid fa-chart-line"></i> Visión General
              </a>
            </li>
            <li>
              <a href="#eventos" className={seccionActiva === 'eventos' ? 'active' : ''} onClick={(e) => { e.preventDefault(); setSeccionActiva('eventos'); }}>
                <i className="fa-solid fa-calendar-days"></i> Gestión de Eventos
              </a>
            </li>
            <li>
              <a href="#usuarios" className={seccionActiva === 'usuarios' ? 'active' : ''} onClick={(e) => { e.preventDefault(); setSeccionActiva('usuarios'); }}>
                <i className="fa-solid fa-users"></i> Usuarios y Accesos
              </a>
            </li>
            <li>
              <a href="#proveedores" className={seccionActiva === 'proveedores' ? 'active' : ''} onClick={(e) => { e.preventDefault(); setSeccionActiva('proveedores'); }}>
                <i className="fa-solid fa-store"></i> Control Proveedores
              </a>
            </li>
            <li>
              <a href="#espacios" className={seccionActiva === 'espacios' ? 'active' : ''} onClick={(e) => { e.preventDefault(); setSeccionActiva('espacios'); }}>
                <i className="fa-solid fa-map-location-dot"></i> Gestión de Espacios
              </a>
            </li>
            <li>
              <a href="#tienda" className={seccionActiva === 'tienda' ? 'active' : ''} onClick={(e) => { e.preventDefault(); setSeccionActiva('tienda'); }}>
                <i className="fa-solid fa-shirt"></i> Gestión de Tienda
              </a>
            </li>
            <li>
              <a href="#finanzas" className={seccionActiva === 'finanzas' ? 'active' : ''} onClick={(e) => { e.preventDefault(); setSeccionActiva('finanzas'); }}>
                <i className="fa-solid fa-vault"></i> Finanzas y Ventas
              </a>
            </li>
          </ul>
        </div>

        {/* Botón de cerrar sesión anclado al final */}
        <button className="btn-secondary" style={{ marginTop: 'auto', width: '100%' }} onClick={cerrarSesion}>
          Cerrar Sesión
        </button>
      </aside>

      {/* --- ÁREA DE CONTENIDO --- */}
      <section className="dashboard-content">
          
        {/* VISIÓN GENERAL */}
        {seccionActiva === 'overview' && (
          <div className="dashboard-section active">
            <header className="section-header">
              <h2>Panel de Control Maestro</h2>
              <p>Métricas en tiempo real y gestión global del Subsonic Festival.</p>
            </header>

            <div className="resumen-grid">
              <div className="resumen-card">
                <div className="resumen-titulo">Entradas Vendidas</div>
                <div className="resumen-numero">{estadisticas.entradas_vendidas.toLocaleString()}</div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Ingresos Totales</div>
                <div className="resumen-numero">{estadisticas.ingresos_totales.toLocaleString()} <span style={{fontSize: '20px'}}>€</span></div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Proveedores Activos</div>
                <div className="resumen-numero">{estadisticas.proveedores_activos.toLocaleString()}</div>
              </div>
            </div>

            <div className="tickets-grid">
              <div className="ticket-card">
                <div className="ticket-info">
                  <span className="ticket-type admin-badge">Aforo Máximo</span>
                  <h3>Subsonic Belgium</h3>
                  <p className="ticket-date"><i className="fa-solid fa-circle-exclamation"></i> Alerta de seguridad</p>
                  <p className="ticket-location"><i className="fa-solid fa-users"></i> 118,500 / 120,000 asistentes</p>
                </div>
                <div className="ticket-actions">
                  <button className="btn-primary">Gestionar Aforo</button>
                  <button className="btn-secondary">Ver Cámaras</button>
                </div>
              </div>

              <div className="ticket-card">
                <div className="ticket-info">
                  <span className="ticket-type admin-badge">Nueva Solicitud</span>
                  <h3>FoodTruck "Burger Beat"</h3>
                  <p className="ticket-date"><i className="fa-solid fa-store"></i> Zona Norte, Escenario 2</p>
                  <p className="ticket-location"><i className="fa-solid fa-file-invoice"></i> Pendiente de aprobación</p>
                </div>
                <div className="ticket-actions">
                  <button className="btn-primary">Aprobar Permiso</button>
                  <button className="btn-secondary">Revisar Documentación</button>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Secciones vacías preparadas para el resto de pestañas */}
        {seccionActiva === 'eventos' && (
          <div className="dashboard-section">
            <header className="section-header">
              <h2>Gestión de Eventos</h2>
              <p>Crea nuevos festivales y asigna artistas a los escenarios.</p>
            </header>
            {/* Tarjetas resumen */}
            <div className="resumen-grid">
              <div className="resumen-card">
                <div className="resumen-titulo">Eventos Registrados</div>
                <div className="resumen-numero">{eventos.length}</div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Artistas Disponibles</div>
                <div className="resumen-numero">{artistas.length}</div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Escenarios Totales</div>
                <div className="resumen-numero">
                  {eventos.reduce((acc, ev) => acc + (ev.horarios ? ev.horarios.length : 0), 0)}
                </div>
              </div>
            </div>

            {/* Formulario y lista de eventos */}
            <form className="evento-form" onSubmit={handleCrearEvento} style={{display: 'flex', flexDirection: 'column', gap: '15px', background: '#1a1a1a', padding: '25px', borderRadius: '12px', border: '1px solid #333', color: '#fff'}}>
              <h3 style={{color: 'var(--color-admin)', marginBottom: '10px', fontSize: '20px'}}>Datos del Festival</h3>
              
              {/* Campos básicos */}
              <input type="text" placeholder="Título (Ej: Subsonic Belgium)" value={nuevoEvento.titulo} onChange={e => setNuevoEvento({...nuevoEvento, titulo: e.target.value})} required style={{padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} />
              
              {/* --- NUEVO CAMPO PARA LA IMAGEN --- */}
              <input 
                type="text" 
                placeholder="URL de la imagen (Ej: /subsonic_belgica.jpg o https://...)" 
                value={nuevoEvento.img || ''} 
                onChange={e => setNuevoEvento({...nuevoEvento, img: e.target.value})} 
                required 
                style={{padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} 
              />

              <div style={{display: 'flex', gap: '10px'}}>
                <input type="text" placeholder="País" value={nuevoEvento.pais} onChange={e => setNuevoEvento({...nuevoEvento, pais: e.target.value})} required style={{flex: 1, padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} />
                <input type="text" placeholder="Ubicación" value={nuevoEvento.ubicacion} onChange={e => setNuevoEvento({...nuevoEvento, ubicacion: e.target.value})} required style={{flex: 1, padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} />
              </div>

              <div style={{display: 'flex', gap: '10px'}}>
                <label style={{flex: 1, display: 'flex', flexDirection: 'column', gap: '5px', color: '#aaa', fontSize: '13px'}}>
                  Fecha de inicio
                  <input type="date" value={nuevoEvento.fechaInicio} onChange={e => setNuevoEvento({...nuevoEvento, fechaInicio: e.target.value})} required style={{padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} />
                </label>
                <label style={{flex: 1, display: 'flex', flexDirection: 'column', gap: '5px', color: '#aaa', fontSize: '13px'}}>
                  Fecha de fin
                  <input type="date" value={nuevoEvento.fechaFin} min={nuevoEvento.fechaInicio || undefined} onChange={e => setNuevoEvento({...nuevoEvento, fechaFin: e.target.value})} required style={{padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} />
                </label>
              </div>
              
              <textarea placeholder="Descripción detallada..." value={nuevoEvento.desc} onChange={e => setNuevoEvento({...nuevoEvento, desc: e.target.value})} required style={{minHeight: '80px', padding: '10px', borderRadius: '8px', background: '#222', color: '#fff', border: '1px solid #444'}} />

              <div style={{display: 'flex', gap: '10px'}}>
                <input type="number" placeholder="Precio Día (€)" value={nuevoEvento.precioDia} onChange={e => setNuevoEvento({...nuevoEvento, precioDia: e.target.value})} required style={{flex: 1, padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} />
                <input type="number" placeholder="Precio Abono (€)" value={nuevoEvento.precioFinde} onChange={e => setNuevoEvento({...nuevoEvento, precioFinde: e.target.value})} required style={{flex: 1, padding: '10px', borderRadius: '6px', background: '#222', color: '#fff', border: '1px solid #444'}} />
              </div>

              {/* LÓGICA DE ESCENARIOS Y HORARIOS */}
              {/* LÓGICA DE ESCENARIOS Y HORARIOS */}
              <div style={{background: '#222', padding: '15px', borderRadius: '8px', border: '1px solid var(--color-admin)'}}>
                <h4 style={{margin: '0 0 10px 0', color: 'var(--color-admin)'}}>Configurar Escenarios y Horarios</h4>
                <p style={{margin: '0 0 10px 0', color: '#aaa', fontSize: '12px'}}>
                  {eventoEnEdicion
                    ? 'Los horarios se guardan al momento: "+" crea o actualiza y la X elimina.'
                    : 'Los horarios se guardarán al publicar el festival.'}
                </p>
                
                <input type="text" placeholder="Nombre Escenario (ej: Main Stage)" value={tempStage} onChange={e => setTempStage(e.target.value)} style={{width: '100%', marginBottom: '10px', padding: '8px', borderRadius: '4px', background: '#333', color: '#fff', border: '1px solid #555'}} />
                
                <div style={{display: 'flex', gap: '5px'}}>
                  {/* Los artistas vienen del microservicio de Artistas */}
                  <select value={tempArtista} onChange={e => setTempArtista(e.target.value)} style={{flex: 2, padding: '8px', borderRadius: '4px', background: '#333', color: '#fff', border: '1px solid #555'}}>
                    <option value="">{artistas.length ? 'Artista' : 'No hay artistas disponibles'}</option>
                    {artistas.map(a => <option key={a.id_artista} value={a.id_artista}>{a.nombre}</option>)}
                  </select>
                  <input type="time" title="Hora (HH:MM)" value={tempHora} onChange={e => setTempHora(e.target.value)} style={{flex: 1, padding: '8px', borderRadius: '4px', background: '#333', color: '#fff', border: '1px solid #555'}} />
                  {/* id numérico del espacio en el microservicio de Espacios */}
                  <input type="number" min="1" step="1" placeholder="ID espacio" value={tempEspacio} onChange={e => setTempEspacio(e.target.value)} style={{flex: 1, padding: '8px', borderRadius: '4px', background: '#333', color: '#fff', border: '1px solid #555'}} />
                  <button type="button" onClick={handleGuardarActo} disabled={!!cargandoHorario} title="Guardar horario" style={{background: 'var(--color-admin)', color: '#fff', border: 'none', padding: '0 15px', borderRadius: '4px', cursor: cargandoHorario ? 'wait' : 'pointer', opacity: cargandoHorario ? 0.6 : 1, minWidth: '45px'}}>
                    {cargandoHorario ? <i className="fa-solid fa-circle-notch fa-spin"></i> : ' + '}
                  </button>
                </div>

                {/* Loader mientras se guarda o elimina un horario */}
                {cargandoHorario && (
                  <p style={{margin: '10px 0 0', padding: '8px 10px', borderRadius: '4px', fontSize: '13px',
                    background: 'rgba(255, 255, 255, 0.06)', color: '#ddd', border: '1px solid #555'}}>
                    <i className="fa-solid fa-circle-notch fa-spin" style={{marginRight: '8px'}}></i>
                    {cargandoHorario}
                  </p>
                )}

                {/* Resultado del último "+" o X */}
                {!cargandoHorario && mensajeHorario && (
                  <p style={{margin: '10px 0 0', padding: '8px 10px', borderRadius: '4px', fontSize: '13px',
                    background: mensajeHorario.ok ? 'rgba(0, 170, 136, 0.15)' : 'rgba(255, 0, 85, 0.15)',
                    color: mensajeHorario.ok ? '#00ffcc' : '#ff5c8a',
                    border: `1px solid ${mensajeHorario.ok ? '#00aa88' : '#ff0055'}`}}>
                    {mensajeHorario.texto}
                  </p>
                )}

                {/* Vista previa con Editar y Borrar */}
                <div style={{marginTop: '15px', maxHeight: '150px', overflowY: 'auto', fontSize: '13px'}}>
                  {nuevoEvento.horarios && nuevoEvento.horarios.map((h, i) => (
                    <div key={i} style={{marginBottom: '10px', borderLeft: '3px solid var(--color-admin)', paddingLeft: '10px'}}>
                      <div style={{color: 'var(--color-admin)', fontWeight: 'bold', marginBottom: '5px'}}>{h.stage}</div>
                      {h.acts.map((a, j) => (
                        <div key={j} style={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', background: '#333', padding: '4px 8px', borderRadius: '4px', marginBottom: '4px'}}>
                          <span>
                            {a.artist} 
                            <span style={{color: '#aaa', marginLeft: '10px'}}>
                              <i className="fa-regular fa-clock"></i> {a.time}
                            </span>
                            <span style={{color: '#aaa', marginLeft: '10px'}}>
                              <i className="fa-solid fa-location-dot"></i> {a.id_espacio}
                            </span>
                          </span>
                          
                          <div style={{display: 'flex', gap: '8px'}}>
                            {/* BOTÓN EDITAR ACTO (Lápiz) */}
                            <button 
                              type="button" 
                              onClick={() => handleCargarActoParaEditar(i, j)}
                              disabled={!!cargandoHorario}
                              style={{background: 'none', border: 'none', color: 'var(--color-admin)', cursor: cargandoHorario ? 'wait' : 'pointer', opacity: cargandoHorario ? 0.4 : 1}}
                            >
                              <i className="fa-solid fa-pen"></i>
                            </button>

                            {/* BOTÓN BORRAR ACTO (X) */}
                            <button 
                              type="button" 
                              onClick={() => handleEliminarActo(i, j)}
                              disabled={!!cargandoHorario}
                              style={{background: 'none', border: 'none', color: 'var(--color-admin)', cursor: cargandoHorario ? 'wait' : 'pointer', opacity: cargandoHorario ? 0.4 : 1}}
                            >
                              <i className="fa-solid fa-xmark"></i>
                            </button>
                          </div>
                        </div>
                      ))}
                    </div>
                  ))}
                </div>
              </div> {/* <--- Aquí se cierra la caja roja correctamente */}

              <div style={{ display: 'flex', gap: '10px', marginTop: '15px' }}>
                <button type="submit" className="btn-publicar" disabled={guardandoFestival || !!cargandoHorario} style={{ flex: 1, background: 'var(--color-admin)', cursor: guardandoFestival ? 'wait' : 'pointer', opacity: guardandoFestival ? 0.7 : 1 }}>
                  {guardandoFestival
                    ? <><i className="fa-solid fa-circle-notch fa-spin" style={{ marginRight: '8px' }}></i>{eventoEnEdicion ? 'GUARDANDO...' : 'PUBLICANDO...'}</>
                    : (eventoEnEdicion ? "GUARDAR CAMBIOS" : "PUBLICAR FESTIVAL OFICIAL")}
                </button>
                {eventoEnEdicion && (
                  <button type="button" onClick={handleCancelarEdicion} className="btn-secondary" style={{ flex: 0.5, background: 'var(--color-admin-soft)', color: 'white', border: 'none', borderRadius: '4px' }}>
                    CANCELAR
                  </button>
                )}
              </div>
            </form>

            {/* LISTA DE EVENTOS (CON SPINNER Y BOTÓN DE BORRAR) */}
            {cargando ? (
              <div style={{ textAlign: 'center', padding: '40px', color: 'var(--color-admin)' }}>
                <i className="fa-solid fa-circle-notch fa-spin fa-3x"></i>
                <p style={{ marginTop: '15px', fontWeight: 'bold' }}>Cargando festivales desde la base de datos...</p>
              </div>
            ) : (
              <ul style={{ marginTop: '30px', listStyle: 'none', padding: 0 }}>
                {eventos.map(evento => (
                  <li key={evento.id || evento.titulo} style={{ marginBottom: '15px', background: 'var(--gris)', padding: '15px', borderRadius: '8px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', border: '1px solid var(--color-admin-soft)' }}>
                    
                    {/* INFORMACIÓN DEL EVENTO */}
                    <div>
                      <strong style={{ color: 'var(--color-admin)', fontSize: '18px' }}>{evento.titulo}</strong> 
                      <span style={{ color: 'var(--apagado)', marginLeft: '10px' }}>- {evento.ubicacion}</span>
                      <span style={{ display: 'block', fontSize: '13px', color: 'var(--apagado)', marginTop: '5px' }}>
                        <i className="fa-solid fa-microphone"></i> {evento.horarios ? evento.horarios.length : 0} escenarios configurados
                      </span>
                    </div>

                    {/* BOTONERA (EDITAR Y ELIMINAR) */}
                    <div style={{ display: 'flex', gap: '10px' }}>
                      <button 
                        type="button"
                        onClick={() => handleEditarClic(evento)}
                        style={{ background: 'var(--color-admin)', color: 'white', border: 'none', padding: '8px 15px', borderRadius: '5px', cursor: 'pointer', fontWeight: 'bold' }}>
                        <i className="fa-solid fa-pen"></i> Editar
                      </button>
                      
                      <button 
                        type="button"
                        onClick={() => handleEliminarFestival(evento.id, evento.titulo)}
                        style={{ background: 'var(--color-admin-soft)', color: 'white', border: 'none', padding: '8px 15px', borderRadius: '5px', cursor: 'pointer', fontWeight: 'bold' }}>
                        <i className="fa-solid fa-trash"></i> Eliminar
                      </button>
                    </div>

                  </li>
                ))}
              </ul>
            )}
          </div>
        )}

        {seccionActiva === 'usuarios' && (
          <div className="dashboard-section">
            <header className="section-header">
              <h2>Usuarios y Accesos</h2>
              <p>Administra los roles y permisos de las cuentas registradas.</p>
            </header>
            {/* Tarjetas resumen */}
            <div className="resumen-grid">
              <div className="resumen-card">
                <div className="resumen-titulo">Usuarios Totales</div>
                <div className="resumen-numero">{usuarios.length}</div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Administradores</div>
                <div className="resumen-numero">{totalAdministradores}</div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Proveedores</div>
                <div className="resumen-numero">{totalProveedores}</div>
              </div>
            </div>
            {/* Tabla de usuarios */}
            <table className="usuarios-table">
              <thead>
                <tr>
                  <th>Nombre y Apellidos</th>
                  <th>Email</th>
                  <th>Rol</th>
                </tr>
              </thead>
              <tbody>
                {usuarios.map(usuario => (
                  <tr key={usuario.id}><td>{usuario.nombre} {usuario.apellidos}</td><td>{usuario.email}</td><td><select value={usuario.rol} onChange={e => handleRolChange(usuario.email, e.target.value)} style={{ textTransform: 'capitalize' }}><option value="admin">Administrador</option><option value="cliente">Cliente</option><option value="proveedor">Proveedor</option></select></td></tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {seccionActiva === 'proveedores' && (
          <div className="dashboard-section">
            <header className="section-header">
              <h2>Control de Proveedores</h2>
              <p>Consulta los proveedores activos y sus espacios alquilados desde la base de datos.</p>
            </header>
            {/* Tarjetas resumen */}
            <div className="resumen-grid">
              <div className="resumen-card">
                <div className="resumen-titulo">Proveedores Activos</div>
                <div className="resumen-numero">{proveedores.length}</div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Espacios Alquilados</div>
                <div className="resumen-numero">
                  {[...new Set(proveedores.map(p => p.espacio))].length}
                </div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Alquileres Activos</div>
                <div className="resumen-numero">
                  {proveedores.reduce((acc, p) => acc + (p.alquileres_activos || 0), 0)}
                </div>
              </div>
            </div>
            <table className="usuarios-table">
              <thead>
                <tr><th>Proveedor</th><th>Espacio</th><th>Alquileres Activos</th></tr>
              </thead>
              <tbody>
                {proveedores.map(p => (
                  <tr key={p.id}><td>{p.nombre}</td><td>{p.espacio}</td><td>{p.alquileres_activos}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* SECCIÓN DE GESTIÓN DE ESPACIOS */}
        {seccionActiva === 'espacios' && (
          <div className="dashboard-section active">
            <header className="section-header">
              <h2><i className="fa-solid fa-map-location-dot"></i> Gestión de Espacios</h2>
              <p>Configura las parcelas comerciales para los festivales activos.</p>
            </header>
            
            <div className="evento-form" style={{ background: '#1a1a1a', padding: '30px', borderRadius: '12px', border: '1px solid #333' }}>
              <h3 style={{ color: 'var(--color-admin)', marginBottom: '20px', fontSize: '1.2rem', textTransform: 'uppercase', letterSpacing: '1px' }}>
                {espacioEnEdicion ? 'Editar Parcela de Alquiler' : 'Crear Nueva Parcela de Alquiler'}
              </h3>

              <div className="form-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '20px' }}>
                
                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Festival Destino</label>
                  <select 
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px', outline: 'none' }}
                    value={nuevoEspacioData.id_festival}
                    onChange={(e) => setNuevoEspacioData({...nuevoEspacioData, id_festival: e.target.value ? Number(e.target.value) : ''})}
                  >
                    <option value="">-- Selecciona Festival --</option>
                    {eventos.map(ev => <option key={ev.id} value={ev.id}>{ev.titulo}</option>)}
                  </select>
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Tipo de Servicio</label>
                  <select 
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px' }}
                    value={nuevoEspacioData.tipo}
                    onChange={(e) => setNuevoEspacioData({...nuevoEspacioData, tipo: e.target.value})}
                  >
                    <option value="">-- Selecciona Tipo --</option>
                    <option value="Catering">Catering</option>
                    <option value="Bebidas">Bebidas / Coctelería</option>
                    <option value="Food-truck">Food Truck</option>
                    <option value="Merchandising">Merchandising</option>
                    <option value="Alquiler-espacios">Alquiler de espacios</option>
                    {nuevoEspacioData.tipo && !['Catering', 'Bebidas', 'Food-truck', 'Merchandising', 'Alquiler-espacios'].includes(nuevoEspacioData.tipo) && (
                      <option value={nuevoEspacioData.tipo}>{nuevoEspacioData.tipo}</option>
                    )}
                  </select>
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Ubicación (Nombre Parcela)</label>
                  <input 
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px' }}
                    type="text" 
                    placeholder="Ej: Zona Norte A1" 
                    value={nuevoEspacioData.ubicacion}
                    onChange={(e) => setNuevoEspacioData({...nuevoEspacioData, ubicacion: e.target.value})}
                  />
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Tamaño de la parcela</label>
                  <select
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px' }}
                    value={nuevoEspacioData.tamaño}
                    onChange={(e) => setNuevoEspacioData({ ...nuevoEspacioData, tamaño: e.target.value })}
                  >
                    <option value="Grande">Grande</option>
                    <option value="Mediano">Mediano</option>
                    <option value="Pequeño">Pequeño</option>
                    {nuevoEspacioData.tamaño && !['Grande', 'Mediano', 'Pequeño'].includes(nuevoEspacioData.tamaño) && (
                      <option value={nuevoEspacioData.tamaño}>{nuevoEspacioData.tamaño}</option>
                    )}
                  </select>
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Precio de Alquiler (€)</label>
                  <input 
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px', width: '100%', boxSizing: 'border-box' }}
                    type="number" 
                    value={nuevoEspacioData.precio}
                    onChange={(e) => setNuevoEspacioData({...nuevoEspacioData, precio: Number(e.target.value)})}
                  />
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Capacidad máxima (personas o puestos)</label>
                  <input 
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px', width: '100%', boxSizing: 'border-box' }}
                    type="number" 
                    min="1"
                    step="1"
                    value={nuevoEspacioData.capacidad_maxima}
                    onChange={(e) => setNuevoEspacioData({...nuevoEspacioData, capacidad_maxima: Number(e.target.value)})}
                  />
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Dimensiones (Ej: 10x10m)</label>
                  <input 
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px' }}
                    type="text" 
                    placeholder="Ej: 10 x 10 metros" 
                    value={nuevoEspacioData.dimensiones}
                    onChange={(e) => setNuevoEspacioData({...nuevoEspacioData, dimensiones: e.target.value})}
                  />
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Servicios (separados por comas)</label>
                  <input 
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px' }}
                    type="text" 
                    placeholder="Ej: Agua, Electricidad, Drenaje" 
                    value={nuevoEspacioData.servicios}
                    onChange={(e) => setNuevoEspacioData({...nuevoEspacioData, servicios: e.target.value})}
                  />
                </div>

                <div className="form-group" style={{ display: 'flex', flexDirection: 'column', gap: '8px', gridColumn: '1 / -1' }}>
                  <label style={{ color: 'var(--apagado)', fontSize: '0.9rem' }}>Descripción</label>
                  <textarea
                    style={{ padding: '12px', background: '#222', color: 'white', border: '1px solid #444', borderRadius: '8px', minHeight: '100px', resize: 'vertical' }}
                    placeholder="Describe la parcela: servicios, ubicación exacta, accesos, etc."
                    value={nuevoEspacioData.desc}
                    onChange={(e) => setNuevoEspacioData({ ...nuevoEspacioData, desc: e.target.value })}
                  />
                </div>

              </div>
              
              <button 
                className="btn-publicar" 
                style={{ marginTop: '30px', width: '100%', padding: '15px', fontWeight: 'bold' }}
                onClick={() => {
                  if (!nuevoEspacioData.id_festival) {
                    alert("Por favor, selecciona un festival.");
                    return;
                  }
                  if (!nuevoEspacioData.tipo) {
                    alert("Por favor, selecciona el tipo de servicio.");
                    return;
                  }
                  if (!Number.isInteger(Number(nuevoEspacioData.capacidad_maxima)) || Number(nuevoEspacioData.capacidad_maxima) < 1) {
                    alert("La capacidad máxima debe ser un número entero mayor que 0.");
                    return;
                  }

                  // El id lo asigna Espacios al crear; al editar va en la URL
                  const dataAEnviar = {
                    tipo: nuevoEspacioData.tipo,
                    tamaño: nuevoEspacioData.tamaño,
                    ubicacion: nuevoEspacioData.ubicacion,
                    precio: parseFloat(nuevoEspacioData.precio) || 0,
                    capacidad_maxima: Number(nuevoEspacioData.capacidad_maxima),
                    disponibilidad: espacioEnEdicion ? espacioEnEdicion.disponibilidad !== false : true,
                    id_festival: Number(nuevoEspacioData.id_festival),
                    descripcion: nuevoEspacioData.desc,
                    dimensiones: nuevoEspacioData.dimensiones,
                    servicios: typeof nuevoEspacioData.servicios === 'string' 
                      ? nuevoEspacioData.servicios.split(',').map(s => s.trim()).filter(s => s !== "")
                      : nuevoEspacioData.servicios
                  };

                  console.log("Enviando datos corregidos:", dataAEnviar);

                  if (espacioEnEdicion) {
                    actualizarEspacio(espacioEnEdicion.id, dataAEnviar);
                  } else {
                    crearEspacio(dataAEnviar);
                  }
                }}
              >
                <i className="fa-solid fa-cloud-arrow-up"></i> {espacioEnEdicion ? 'GUARDAR CAMBIOS DE LA PARCELA' : 'PUBLICAR ESPACIO PARA PROVEEDORES'}
              </button>

              {espacioEnEdicion && (
                <button
                  className="btn-publicar"
                  style={{ marginTop: '10px', width: '100%', padding: '12px', background: '#333' }}
                  onClick={resetFormularioEspacio}
                >
                  Cancelar edición
                </button>
              )}
            </div>

            <div className="evento-form" style={{ background: '#1a1a1a', padding: '30px', borderRadius: '12px', border: '1px solid #333', marginTop: '20px' }}>
              <h3 style={{ color: 'var(--color-admin)', marginBottom: '20px', fontSize: '1.1rem', textTransform: 'uppercase', letterSpacing: '1px' }}>
                Parcelas ya creadas
              </h3>

              {espacios.length === 0 ? (
                <p style={{ color: '#aaa' }}>Aun no hay parcelas registradas.</p>
              ) : (
                <div style={{ overflowX: 'auto', borderRadius: '8px' }}>
                  <table className="usuarios-table">
                    <thead>
                      <tr>
                        <th>Acciones</th>
                        <th>ID</th>
                        <th>Festival</th>
                        <th>Tipo</th>
                        <th>Tamaño</th>
                        <th>Ubicación</th>
                        <th>Dimensiones</th>
                        <th>Servicios</th>
                        <th>Precio</th>
                        <th>Descripción</th>
                      </tr>
                    </thead>
                    <tbody>
                      {espacios.map((espacio) => {
                        const festivalNombre = eventos.find((ev) => ev.id === espacio.id_festival)?.titulo || espacio.id_festival;
                        const serviciosFormato = Array.isArray(espacio.servicios) 
                          ? espacio.servicios.join(', ') 
                          : (espacio.servicios || '-');

                        return (
                          <tr key={espacio.id}>
                            <td>
                              <div style={{ display: 'flex', flexDirection: 'column', gap: '6px', whiteSpace: 'nowrap' }}>
                                <button
                                  type="button"
                                  onClick={() => cargarEspacioParaEdicion(espacio)}
                                  style={{ background: 'var(--color-admin)', color: 'white', border: 'none', padding: '6px 10px', borderRadius: '5px', cursor: 'pointer', fontWeight: 'bold', fontSize: '12px' }}
                                >
                                  Editar
                                </button>
                                <button
                                  type="button"
                                  onClick={() => eliminarEspacio(espacio.id)}
                                  style={{ background: '#a30036', color: 'white', border: 'none', padding: '6px 10px', borderRadius: '5px', cursor: 'pointer', fontWeight: 'bold', fontSize: '12px' }}
                                >
                                  Eliminar
                                </button>
                              </div>
                            </td>
                            <td>{espacio.id}</td>
                            <td>{festivalNombre}</td>
                            <td>{espacio.tipo}</td>
                            <td>{espacio.tamaño}</td>
                            <td>{espacio.ubicacion}</td>
                            <td>{espacio.dimensiones || '-'}</td>
                            <td>{serviciosFormato}</td>
                            <td>{espacio.precio} €</td>
                            <td>{espacio.descripcion || '-'}</td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        )}

        {/* GESTIÓN DE TIENDA (productos del microservicio de Productos) */}
        {seccionActiva === 'tienda' && <GestionProductos />}

        {seccionActiva === 'finanzas' && (
          <div className="dashboard-section">
            <header className="section-header">
              <h2>Finanzas y Ventas</h2>
              <p>Reportes de facturación y analíticas de venta de entradas.</p>
            </header>
            {/* Tarjetas resumen como en Visión General */}
            <div className="resumen-grid">
              <div className="resumen-card">
                <div className="resumen-titulo">Entradas Vendidas</div>
                <div className="resumen-numero">
                  {estadisticas.entradas_vendidas.toLocaleString()}
                </div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Facturación Total</div>
                <div className="resumen-numero">
                  {estadisticas.ingresos_totales.toLocaleString()} <span style={{fontSize: '20px'}}>€</span>
                </div>
              </div>
              <div className="resumen-card">
                <div className="resumen-titulo">Eventos Registrados</div>
                <div className="resumen-numero">{estadisticas.eventos_registrados || 0}</div>
              </div>
            </div>
            {/* Tabla de detalle */}
            <table className="usuarios-table" style={{ marginTop: '32px' }}>
              <thead>
                <tr>
                  <th>Evento</th>
                  <th>Ventas / Facturación</th>
                  <th>Espacios y Parcelas</th> {/* Nueva columna */}
                </tr>
              </thead>
              <tbody>
                {eventos.map(evento => {
                  // Filtramos espacios que pertenecen a este festival
                  const espaciosDelEvento = espacios.filter(e => e.id_festival === evento.id);
                  const ventasDelEvento = ventasPorEvento.find(v => v.id_festival === evento.id);

                  return (
                    <tr key={evento.id}>
                      <td style={{ fontWeight: 'bold', color: '#ff0055' }}>{evento.titulo}</td>
                      <td>{ventasDelEvento?.volumen_de_visitas ?? 0} tickets / {(ventasDelEvento?.volumen_de_ventas_e_ingresos ?? 0).toLocaleString()}€</td>
                      <td>
                        {espaciosDelEvento.length > 0 ? (
                          <div style={{ display: 'flex', flexDirection: 'column', gap: '5px' }}>
                            {espaciosDelEvento.map(esp => (
                              <div key={esp.id} style={{ 
                                fontSize: '0.75rem', 
                                background: '#1a1a1a', 
                                padding: '5px 10px', 
                                borderRadius: '4px',
                                borderLeft: '3px solid #00ffcc'
                              }}>
                                <span style={{ color: '#00ffcc', fontWeight: 'bold' }}>{esp.tipo.toUpperCase()}:</span> {esp.ubicacion}
                              </div>
                            ))}
                          </div>
                        ) : (
                          <span style={{ color: '#666', fontSize: '0.8rem' }}>Sin parcelas creadas</span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

      </section>
    </main>
  );
}