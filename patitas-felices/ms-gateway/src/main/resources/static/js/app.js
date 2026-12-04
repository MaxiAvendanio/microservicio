/*
 * Utilidades compartidas por todas las paginas.
 * Todas las llamadas van al mismo origen (el Gateway en :8080),
 * que las enruta a cada microservicio por Eureka. Asi no hay problemas de CORS.
 */

const API = {
    duenios: '/api/duenio',
    mascotas: '/api/mascotas',
    veterinarios: '/api/veterinarios',
    turnos: '/api/turnos',
    login: '/auth/login',
    registro: '/auth/register'
};

// ---------- Sesion (token JWT) ----------
// ms-auth devuelve el token en el login; lo guardamos en el navegador y lo
// mandamos en cada pedido. El Gateway lo valida con la misma clave secreta.
const CLAVE_TOKEN = 'patitas.token';

function obtenerToken() {
    try { return localStorage.getItem(CLAVE_TOKEN); } catch (e) { return null; }
}

function guardarToken(token) {
    try { localStorage.setItem(CLAVE_TOKEN, token); } catch (e) { /* sin almacenamiento */ }
}

function borrarToken() {
    try { localStorage.removeItem(CLAVE_TOKEN); } catch (e) { /* sin almacenamiento */ }
}

// Lee el payload del JWT (usuario, rol y vencimiento). Solo para mostrarlo:
// la validacion real de la firma la hace el Gateway.
function datosDelToken(token = obtenerToken()) {
    if (!token) return null;
    try {
        const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
        const json = decodeURIComponent(atob(payload).split('')
            .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)).join(''));
        return JSON.parse(json);
    } catch (e) {
        return null;
    }
}

function sesionVigente() {
    const datos = datosDelToken();
    return !!datos && (!datos.exp || datos.exp * 1000 > Date.now());
}

function irAlLogin(motivo) {
    const volver = encodeURIComponent(location.pathname.replace(/^\//, '') + location.search);
    location.href = `login.html?volver=${volver}${motivo ? '&motivo=' + motivo : ''}`;
}

function cerrarSesion() {
    borrarToken();
    location.href = 'login.html?motivo=salida';
}

// ---------- Permisos por rol ----------
// Que secciones ve cada rol. OJO: esto solo oculta cosas en la pantalla;
// la seguridad de verdad la tiene que poner el Gateway (403 si el rol no alcanza).
const SECCIONES_POR_ROL = {
    ADMIN:       ['inicio', 'duenios', 'mascotas', 'veterinarios', 'turnos'],
    VETERINARIO: ['inicio', 'mascotas', 'turnos'],
    CLIENTE:     ['inicio', 'mascotas', 'turnos']
};

function rolActual() {
    const datos = datosDelToken();
    return datos && datos.rol ? String(datos.rol).toUpperCase() : '';
}

function esAdmin() { return rolActual() === 'ADMIN'; }

function puedeVer(seccion) {
    return (SECCIONES_POR_ROL[rolActual()] || ['inicio']).includes(seccion);
}

// Oculta los elementos marcados con data-roles="ADMIN VETERINARIO" si el rol no esta en la lista
function aplicarPermisos(raiz = document) {
    const rol = rolActual();
    raiz.querySelectorAll('[data-roles]').forEach(el => {
        const permitidos = el.dataset.roles.toUpperCase().split(/\s+/);
        if (!permitidos.includes(rol)) el.remove();
    });
}

// ---------- Navbar y footer comunes ----------
function renderLayout(paginaActiva) {
    // Sin token vigente no se puede usar ninguna pagina: al login
    if (!sesionVigente()) {
        borrarToken();
        irAlLogin(obtenerToken() ? 'expirada' : '');
        return;
    }
    const usuario = datosDelToken();

    // Si entra por URL a una seccion que su rol no ve (ej: duenios.html), lo mandamos al inicio
    if (!puedeVer(paginaActiva)) {
        location.replace('index.html');
        return;
    }

    const links = [
        { id: 'inicio', href: 'index.html', icono: 'bi-house', texto: 'Inicio' },
        { id: 'duenios', href: 'duenios.html', icono: 'bi-people', texto: 'Dueños' },
        { id: 'mascotas', href: 'mascotas.html', icono: 'bi-heart', texto: 'Mascotas' },
        { id: 'veterinarios', href: 'veterinarios.html', icono: 'bi-person-badge', texto: 'Veterinarios' },
        { id: 'turnos', href: 'turnos.html', icono: 'bi-calendar-check', texto: 'Turnos' }
    ];
    const items = links.filter(l => puedeVer(l.id)).map(l => `
        <li class="nav-item">
            <a class="nav-link ${l.id === paginaActiva ? 'active' : ''}" href="${l.href}">
                <i class="bi ${l.icono} me-1"></i>${l.texto}
            </a>
        </li>`).join('');

    document.getElementById('navbar').innerHTML = `
        <nav class="navbar navbar-expand-lg navbar-dark navbar-pf shadow-sm">
            <div class="container">
                <a class="navbar-brand" href="index.html"><i class="bi bi-heart-pulse-fill me-2"></i>Patitas Felices</a>
                <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menu"
                        aria-controls="menu" aria-expanded="false" aria-label="Abrir menu">
                    <span class="navbar-toggler-icon"></span>
                </button>
                <div class="collapse navbar-collapse" id="menu">
                    <ul class="navbar-nav ms-auto">${items}</ul>
                    <div class="d-flex align-items-center gap-2 ms-lg-3 mt-2 mt-lg-0">
                        <span class="navbar-text text-white small">
                            <i class="bi bi-person-circle me-1"></i>${escapar(usuario.sub)}
                            ${usuario.rol ? `<span class="badge text-bg-light ms-1">${escapar(usuario.rol)}</span>` : ''}
                        </span>
                        <button class="btn btn-sm btn-outline-light" type="button" onclick="cerrarSesion()">
                            <i class="bi bi-box-arrow-right me-1"></i>Salir
                        </button>
                    </div>
                </div>
            </div>
        </nav>`;

    aplicarPermisos();

    document.getElementById('footer').innerHTML = `
        <footer class="py-3 mt-4 border-top bg-white text-center text-muted">
            Patitas Felices · Sistema Veterinario
        </footer>`;
}

// ---------- Llamadas HTTP ----------
async function api(url, opciones = {}) {
    const headers = { 'Content-Type': 'application/json' };
    const token = obtenerToken();
    const esAuth = url.startsWith('/auth/');
    // Cada pedido a la API lleva el token: "Authorization: Bearer <token>"
    if (token && !esAuth) headers.Authorization = `Bearer ${token}`;

    const config = { ...opciones, headers };
    if (config.body && typeof config.body !== 'string') {
        config.body = JSON.stringify(config.body);
    }

    let respuesta;
    try {
        respuesta = await fetch(url, config);
    } catch (e) {
        throw new Error('No se pudo conectar con el servidor. ¿Está levantado el Gateway?');
    }

    // 401 en la API = token vencido o invalido: volver a iniciar sesion
    if (respuesta.status === 401 && !esAuth) {
        borrarToken();
        irAlLogin('expirada');
        throw new Error('Tu sesión venció. Volvé a iniciar sesión.');
    }

    if (respuesta.status === 204) return null;

    const texto = await respuesta.text();
    let datos = null;
    try { datos = texto ? JSON.parse(texto) : null; } catch (e) { datos = texto; }

    if (!respuesta.ok) {
        throw new Error(mensajeDeError(respuesta.status, datos));
    }
    return datos;
}

function mensajeDeError(status, datos) {
    // ErrorResponse de nuestros GlobalExceptionHandler y del fallback: { mensaje, ... }
    if (datos && typeof datos === 'object' && datos.mensaje) return datos.mensaje;
    if (status === 503 || status === 502 || status === 504) {
        return 'El servicio no está disponible en este momento. Intentá de nuevo en unos minutos.';
    }
    if (status === 404) return 'No se encontró el recurso solicitado.';
    if (status === 401) return 'Usuario o contraseña incorrectos.';
    if (datos && typeof datos === 'object') {
        if (datos.message) return datos.message;
        if (datos.error) return `${status} - ${datos.error}`;
    }
    return `Error ${status} al comunicarse con el servidor.`;
}

// ---------- Avisos (toasts) ----------
function avisar(mensaje, tipo = 'success') {
    let contenedor = document.getElementById('toasts');
    if (!contenedor) {
        contenedor = document.createElement('div');
        contenedor.id = 'toasts';
        contenedor.className = 'toast-container position-fixed bottom-0 end-0 p-3';
        document.body.appendChild(contenedor);
    }
    const icono = tipo === 'success' ? 'bi-check-circle' : 'bi-exclamation-triangle';
    const el = document.createElement('div');
    el.className = `toast align-items-center text-bg-${tipo} border-0`;
    el.setAttribute('role', 'alert');
    el.innerHTML = `
        <div class="d-flex">
            <div class="toast-body"><i class="bi ${icono} me-2"></i>${escapar(mensaje)}</div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Cerrar"></button>
        </div>`;
    contenedor.appendChild(el);
    const toast = new bootstrap.Toast(el, { delay: tipo === 'success' ? 3000 : 6000 });
    el.addEventListener('hidden.bs.toast', () => el.remove());
    toast.show();
}

// Muestra un error dentro de un formulario (div .alert del modal)
function mostrarErrorForm(idAlerta, mensaje) {
    const alerta = document.getElementById(idAlerta);
    if (!mensaje) { alerta.classList.add('d-none'); alerta.textContent = ''; return; }
    alerta.textContent = mensaje;
    alerta.classList.remove('d-none');
}

// ---------- Confirmacion con modal de Bootstrap ----------
function confirmar(mensaje, textoBoton = 'Eliminar') {
    return new Promise(resolve => {
        let modalEl = document.getElementById('modalConfirmar');
        if (!modalEl) {
            modalEl = document.createElement('div');
            modalEl.id = 'modalConfirmar';
            modalEl.className = 'modal fade';
            modalEl.tabIndex = -1;
            modalEl.innerHTML = `
                <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title">Confirmar</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                        </div>
                        <div class="modal-body" id="modalConfirmarTexto"></div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Volver</button>
                            <button type="button" class="btn btn-danger" id="modalConfirmarOk"></button>
                        </div>
                    </div>
                </div>`;
            document.body.appendChild(modalEl);
        }
        document.getElementById('modalConfirmarTexto').textContent = mensaje;
        const ok = document.getElementById('modalConfirmarOk');
        ok.textContent = textoBoton;

        const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        let aceptado = false;
        ok.onclick = () => { aceptado = true; modal.hide(); };
        modalEl.addEventListener('hidden.bs.modal', () => resolve(aceptado), { once: true });
        modal.show();
    });
}

// ---------- Formato y helpers ----------
function escapar(valor) {
    if (valor === null || valor === undefined) return '';
    return String(valor)
        .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
}

function formatearFecha(iso) {
    if (!iso) return '-';
    const [a, m, d] = iso.substring(0, 10).split('-');
    return `${d}/${m}/${a}`;
}

function formatearFechaHora(iso) {
    if (!iso) return '-';
    return `${formatearFecha(iso)} ${iso.substring(11, 16)}`;
}

function hoyISO() {
    const h = new Date();
    const pad = n => String(n).padStart(2, '0');
    return `${h.getFullYear()}-${pad(h.getMonth() + 1)}-${pad(h.getDate())}`;
}

// Fila de "cargando" / "vacio" / "error" para una tabla
function filaMensaje(colspan, mensaje, tipo = 'muted') {
    return `<tr><td colspan="${colspan}" class="text-center text-${tipo} py-4">${escapar(mensaje)}</td></tr>`;
}

function filaCargando(colspan) {
    return `<tr><td colspan="${colspan}" class="text-center py-4">
        <div class="spinner-border spinner-border-sm text-secondary me-2" role="status"></div>Cargando...</td></tr>`;
}

// Lee un formulario a objeto (los campos numericos vacios quedan en null)
function leerFormulario(form) {
    const datos = {};
    for (const campo of form.elements) {
        if (!campo.name) continue;
        let valor = campo.value.trim();
        if (campo.type === 'number' || campo.dataset.tipo === 'numero') {
            valor = valor === '' ? null : Number(valor);
        } else if (valor === '') {
            valor = null;
        }
        datos[campo.name] = valor;
    }
    return datos;
}

function cargarFormulario(form, datos) {
    for (const campo of form.elements) {
        if (!campo.name) continue;
        const valor = datos[campo.name];
        campo.value = valor === null || valor === undefined ? '' : valor;
    }
}

// Validacion visual de Bootstrap: devuelve true si el form es valido
function validarFormulario(form) {
    form.classList.add('was-validated');
    return form.checkValidity();
}

function resetearFormulario(form) {
    form.reset();
    form.classList.remove('was-validated');
}