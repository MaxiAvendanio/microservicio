/*
 * Utilidades compartidas por todas las paginas.
 * Todas las llamadas van al mismo origen (el Gateway en :8080),
 * que las enruta a cada microservicio por Eureka. Asi no hay problemas de CORS.
 */

const API = {
    duenios: '/api/duenio',
    mascotas: '/api/mascotas',
    veterinarios: '/api/veterinarios',
    turnos: '/api/turnos'
};

// ---------- Navbar y footer comunes ----------
function renderLayout(paginaActiva) {
    const links = [
        { id: 'inicio', href: 'index.html', icono: 'bi-house', texto: 'Inicio' },
        { id: 'duenios', href: 'duenios.html', icono: 'bi-people', texto: 'Dueños' },
        { id: 'mascotas', href: 'mascotas.html', icono: 'bi-heart', texto: 'Mascotas' },
        { id: 'veterinarios', href: 'veterinarios.html', icono: 'bi-person-badge', texto: 'Veterinarios' },
        { id: 'turnos', href: 'turnos.html', icono: 'bi-calendar-check', texto: 'Turnos' }
    ];
    const items = links.map(l => `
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
                </div>
            </div>
        </nav>`;

    document.getElementById('footer').innerHTML = `
        <footer class="py-3 mt-4 border-top bg-white text-center text-muted">
            Patitas Felices · Sistema Veterinario
        </footer>`;
}

// ---------- Llamadas HTTP ----------
async function api(url, opciones = {}) {
    const config = { headers: { 'Content-Type': 'application/json' }, ...opciones };
    if (config.body && typeof config.body !== 'string') {
        config.body = JSON.stringify(config.body);
    }

    let respuesta;
    try {
        respuesta = await fetch(url, config);
    } catch (e) {
        throw new Error('No se pudo conectar con el servidor. ¿Está levantado el Gateway?');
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
    // ErrorResponse de nuestros GlobalExceptionHandler: { mensaje, status, ... }
    if (datos && typeof datos === 'object') {
        if (datos.mensaje) return datos.mensaje;
        if (datos.message) return datos.message;
        if (datos.error) return `${status} - ${datos.error}`;
    }
    if (status === 503) return 'El servicio no está disponible en este momento. Intentá de nuevo en unos minutos.';
    if (status === 404) return 'No se encontró el recurso solicitado.';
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
