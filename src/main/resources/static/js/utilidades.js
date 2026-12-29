const ICONOS = {
    inicio: '<path d="m3 10 9-7 9 7v10a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1z"/><path d="M9 21v-7h6v7"/>',
    movimientos: '<path d="M4 7h15m-4-4 4 4-4 4M20 17H5m4-4-4 4 4 4"/>',
    estadisticas: '<path d="M3 3v18h18M8 16v-4m5 4V8m5 8V5"/>',
    categorias: '<path d="M20 13l-7 7a2 2 0 0 1-3 0l-7-7V4h9l8 6a2 2 0 0 1 0 3z"/><path d="M7.5 8.5h.01"/>',
    pago: '<rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 10h18M7 15h4"/>',
    configuracion: '<circle cx="12" cy="12" r="3"/><path d="M10 3h4l.7 2.6 1.5.9 2.6-.7 2 3.5-1.9 1.9v1.6l1.9 1.9-2 3.5-2.6-.7-1.5.9L14 21h-4l-.7-2.6-1.5-.9-2.6.7-2-3.5 1.9-1.9v-1.6L3.2 9.3l2-3.5 2.6.7 1.5-.9z"/>',
    salir: '<path d="M10 17l5-5-5-5m5 5H3m9-8h7a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-7"/>',
    negocio: '<path d="M4 10v10h16V10M3 10l2-6h14l2 6M3 10h18M9 20v-6h6v6"/>',
    ingreso: '<path d="M12 19V5m-6 6 6-6 6 6"/>',
    egreso: '<path d="M12 5v14m-6-6 6 6 6-6"/>',
    balance: '<path d="M3 12h18M6 7h12M8 17h8"/>',
    saldo: '<path d="M20 7H5a2 2 0 0 1 0-4h13v4M3 5v14a2 2 0 0 0 2 2h15V7m0 5h-6a2 2 0 0 0 0 4h6"/><path d="M15 14h.01"/>',
    suma: '<path d="M12 5v14M5 12h14"/>',
    menos: '<path d="M5 12h14"/>',
    flecha: '<path d="M4 12h15m-6-6 6 6-6 6"/>',
    izquierda: '<path d="m15 6-6 6 6 6"/>',
    derecha: '<path d="m9 6 6 6-6 6"/>',
    cerrar: '<path d="m6 6 12 12M6 18 18 6"/>',
    buscar: '<circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 4 4"/>',
    ver: '<path d="M2 12s3-6 10-6 10 6 10 6-3 6-10 6-10-6-10-6Z"/><circle cx="12" cy="12" r="2"/>',
    editar: '<path d="M12 20h9M4 16l11-11a2 2 0 1 1 3 3L7 19l-4 1z"/>',
    anular: '<circle cx="12" cy="12" r="8"/><path d="m6.5 17.5 11-11"/>',
    listado: '<rect x="4" y="3" width="16" height="18" rx="2"/><path d="M8 8h8M8 12h8M8 16h5"/>'
};

export const elegir = (selector, raiz = document) => raiz.querySelector(selector);
export const todos = (selector, raiz = document) => [...raiz.querySelectorAll(selector)];

export function icono(nombre, tamanio = 20) {
    return `<svg width="${tamanio}" height="${tamanio}" viewBox="0 0 24 24" fill="none"
           stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"
           aria-hidden="true" focusable="false">${ICONOS[nombre] ?? ""}</svg>`;
}

export function texto(valor) {
    return String(valor ?? "").replace(/[&<>"']/g,
        caracter => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[caracter]);
}

export function dinero(importe, moneda) {
    return new Intl.NumberFormat("es-AR", {
        style: "currency", currency: moneda, minimumFractionDigits: 2, maximumFractionDigits: 2
    }).format(importe);
}

export function numero(valor) {
    return new Intl.NumberFormat("es-AR", { maximumFractionDigits: 2 }).format(valor);
}

export function fechaVisible(fecha) {
    return fecha.split("-").reverse().join("/");
}

export function fechaHoy() {
    const hoy = new Date();
    return [hoy.getFullYear(), hoy.getMonth() + 1, hoy.getDate()]
        .map((parte, indice) => String(parte).padStart(indice === 0 ? 4 : 2, "0")).join("-");
}

export function mesVisible(mes, corto = false) {
    const nombre = new Intl.DateTimeFormat("es-AR", {
        month: corto ? "short" : "long", year: corto ? "2-digit" : "numeric", timeZone: "UTC"
    }).format(new Date(mes + "-01T00:00:00Z"));
    return nombre[0].toUpperCase() + nombre.slice(1);
}

export function inicioSerie(hasta) {
    const fecha = new Date(hasta + "-01T00:00:00Z");
    fecha.setUTCMonth(fecha.getUTCMonth() - 5);
    return fecha.getUTCFullYear() < 1 ? "0001-01" : fecha.toISOString().slice(0, 7);
}

export const nombreTipo = tipo => tipo === "INGRESO" ? "Ingreso" : "Egreso";
export const claseTipo = tipo => tipo === "INGRESO" ? "ingreso" : "egreso";
export const atributosMes = 'type="month" min="0001-01" max="9999-12" maxlength="7" placeholder="AAAA-MM"'
    + ' pattern="(?!0000)[0-9]{4}-(0[1-9]|1[0-2])" data-formato="Usa el formato AAAA-MM." required';

export function etiquetaTipo(tipo) {
    return `<span class="etiqueta tipo-${claseTipo(tipo)}">${icono(claseTipo(tipo), 13)}${nombreTipo(tipo)}</span>`;
}

export function vacio(titulo, detalle, imagen = "listado") {
    return `<div class="vacio">
        <span class="vacio-icono">${icono(imagen, 22)}</span>
        <strong>${texto(titulo)}</strong>
        ${detalle ? `<p>${texto(detalle)}</p>` : ""}
    </div>`;
}

export function cargando(contenedor, mensaje = "Cargando datos...") {
    contenedor.innerHTML = `<p class="estado-vista" role="status"><span class="indicador-carga"></span>${texto(mensaje)}</p>`;
}

export function errorVista(contenedor, error, reintentar) {
    contenedor.innerHTML = `<div class="error-vista">
        <p class="mensaje mensaje-error" role="alert">${texto(error.message)}</p>
        ${reintentar ? '<button class="boton secundario" type="button">Reintentar</button>' : ""}
    </div>`;
    if (reintentar) elegir("button", contenedor).addEventListener("click", reintentar);
}

let tiempoAviso;
export function avisar(mensaje, error = false) {
    const aviso = elegir("#aviso-global");
    clearTimeout(tiempoAviso);
    aviso.className = "aviso-global " + (error ? "mensaje-error" : "mensaje-exito");
    aviso.textContent = mensaje;
    aviso.hidden = false;
    tiempoAviso = setTimeout(() => { aviso.hidden = true; }, error ? 6500 : 4000);
}

let contadorCampo = 0;
export function mostrarErrorFormulario(formulario, error) {
    const mensaje = elegir("[data-error]", formulario);
    mensaje.textContent = error.message;
    mensaje.hidden = false;
    for (const [nombre, detalle] of Object.entries(error.campos ?? {})) {
        const campo = formulario.elements.namedItem(nombre);
        if (campo instanceof HTMLElement) marcarCampo(campo, detalle);
    }
    elegir("[aria-invalid=true]", formulario)?.focus();
}

function marcarCampo(campo, detalle) {
    let destino = campo.parentElement.querySelector(".campo-error");
    if (!destino) {
        destino = document.createElement("span");
        destino.className = "campo-error";
        destino.id = `campo-error-${++contadorCampo}`;
        campo.after(destino);
        const descripcion = campo.getAttribute("aria-describedby");
        campo.setAttribute("aria-describedby", [descripcion, destino.id].filter(Boolean).join(" "));
    }
    destino.textContent = detalle;
    campo.setAttribute("aria-invalid", "true");
}

function limpiarCampo(campo) {
    campo.removeAttribute("aria-invalid");
    const destino = campo.parentElement.querySelector(".campo-error");
    if (destino) destino.textContent = "";
}

function errorCampo(campo) {
    const validez = campo.validity;
    if (validez.badInput) return "Ingresa un valor válido.";
    if (validez.valueMissing || (campo.required && !campo.value.trim())) return "Completa este campo.";
    if (validez.typeMismatch) return "Ingresa un correo válido.";
    if (validez.tooShort) return `Usa al menos ${campo.minLength} caracteres.`;
    if (validez.tooLong) return `Usa hasta ${campo.maxLength} caracteres.`;
    if (validez.patternMismatch) return campo.dataset.formato || "Ingresa tres letras, como ARS.";
    if (validez.rangeUnderflow || validez.rangeOverflow) return "El valor esta fuera del rango permitido.";
    if (validez.stepMismatch) return "Ingresa hasta dos decimales.";
    return null;
}

export function prepararFormulario(formulario, guardar) {
    formulario.noValidate = true;
    const campos = todos("input[name], select[name], textarea[name]", formulario);
    for (const campo of campos) {
        campo.addEventListener("input", () => limpiarCampo(campo));
    }
    formulario.addEventListener("submit", async evento => {
        evento.preventDefault();
        const boton = evento.submitter ?? elegir('[type="submit"]', formulario);
        if (boton?.disabled) return;
        elegir("[data-error]", formulario).hidden = true;

        let primerInvalido;
        for (const campo of campos) {
            limpiarCampo(campo);
            if (campo.disabled) continue;
            const detalle = errorCampo(campo);
            if (detalle) {
                marcarCampo(campo, detalle);
                primerInvalido ??= campo;
            }
        }
        if (primerInvalido) {
            primerInvalido.focus();
            return;
        }

        if (boton) boton.disabled = true;
        formulario.setAttribute("aria-busy", "true");
        try {
            await guardar(Object.fromEntries(new FormData(formulario)));
        } catch (error) {
            mostrarErrorFormulario(formulario, error);
        } finally {
            if (boton) boton.disabled = false;
            formulario.removeAttribute("aria-busy");
        }
    });
}

export function dialogo(titulo, cuerpo) {
    const raiz = elegir("#dialogo");
    raiz.innerHTML = `<div class="dialogo-interior">
        <div class="dialogo-cabecera">
            <h2 id="dialogo-titulo" tabindex="-1">${texto(titulo)}</h2>
            <button class="boton-icono" type="button" data-cerrar aria-label="Cerrar">${icono("cerrar")}</button>
        </div>
        <div class="dialogo-cuerpo">${cuerpo}</div>
    </div>`;
    for (const boton of todos("[data-cerrar]", raiz)) {
        boton.addEventListener("click", () => raiz.close());
    }
    if (!raiz.open) raiz.showModal();
    elegir("#dialogo-titulo", raiz).focus({ preventScroll: true });
    return elegir(".dialogo-cuerpo", raiz);
}

export function cerrarDialogo() {
    elegir("#dialogo").close();
}

export const mensajeFormulario = '<p class="mensaje mensaje-error" data-error role="alert" hidden></p>';

export function opcionesMoneda() {
    return `<datalist id="monedas">
        <option value="ARS">Peso argentino</option><option value="USD">Dólar estadounidense</option>
        <option value="EUR">Euro</option><option value="BRL">Real brasileño</option>
        <option value="UYU">Peso uruguayo</option><option value="CLP">Peso chileno</option>
    </datalist>`;
}
