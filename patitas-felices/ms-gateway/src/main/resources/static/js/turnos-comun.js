// Helpers de turnos usados en inicio y en turnos.html
const ESTADOS = {
    PENDIENTE: { clase: 'text-bg-warning', texto: 'Pendiente' },
    CONFIRMADO: { clase: 'text-bg-success', texto: 'Confirmado' },
    CANCELADO: { clase: 'text-bg-secondary', texto: 'Cancelado' }
};

function badgeEstado(estado) {
    const e = ESTADOS[estado] || { clase: 'text-bg-light', texto: estado || '-' };
    return `<span class="badge ${e.clase}">${e.texto}</span>`;
}
