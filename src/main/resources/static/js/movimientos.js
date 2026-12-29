import { solicitar } from "./api.js";
import {
    avisar, cargando, cerrarDialogo, claseTipo, dialogo, dinero, elegir, errorVista, etiquetaTipo,
    fechaHoy, fechaVisible, icono, mensajeFormulario, nombreTipo, prepararFormulario, texto, todos, vacio
} from "./utilidades.js";

function opciones(elementos, primera) {
    return `<option value="">${primera}</option>` + elementos.map(elemento =>
        `<option value="${elemento.id}">${texto(elemento.nombre)}${elemento.activo === false
            || elemento.activa === false ? " (inactivo)" : ""}</option>`).join("");
}

function importeMovimiento(movimiento, moneda) {
    const signo = movimiento.tipo === "INGRESO" ? "+" : "-";
    return `<span class="importe ${claseTipo(movimiento.tipo)}">${signo}${dinero(movimiento.importe, moneda)}</span>`;
}

function botonAccion(accion, rotulo, id) {
    return `<button class="boton-icono" type="button" data-${accion}="${id}" title="${rotulo}" aria-label="${rotulo}">
        ${icono(accion, 17)}</button>`;
}

export function tablaMovimientos(movimientos, moneda, historial = false) {
    return `<div class="desplazamiento tabla-movimientos ${historial ? "" : "tabla-recientes"}" tabindex="0" role="region" aria-label="Tabla de movimientos">
      <table class="tabla" role="table">
        <thead><tr><th scope="col">Fecha</th><th scope="col">Descripción</th><th scope="col">Categoría</th>
            <th scope="col">Tipo</th>${historial ? '<th scope="col">Medio de pago</th>' : ""}
            <th scope="col" class="numerico">Importe</th><th scope="col"><span class="sr">Acciones</span></th></tr></thead>
        <tbody>${movimientos.map(movimiento => `<tr>
            <td class="fecha-tabla">${fechaVisible(movimiento.fecha)}</td>
            <td class="descripcion-tabla">${texto(movimiento.descripcion || "Sin descripción")}</td>
            <td>${texto(movimiento.categoria)}</td><td>${etiquetaTipo(movimiento.tipo)}</td>
            ${historial ? `<td>${texto(movimiento.medioPago)}</td>` : ""}
            <td class="numerico">${importeMovimiento(movimiento, moneda)}</td>
            <td><div class="acciones-tabla">
                ${botonAccion("ver", "Ver detalle", movimiento.id)}
                ${historial ? botonAccion("editar", "Editar movimiento", movimiento.id) : ""}
                ${historial ? botonAccion("anular", "Anular movimiento", movimiento.id) : ""}
            </div></td></tr>`).join("")}</tbody>
      </table></div>`;
}

export function activarTabla(raiz, movimientos, estado, alCambiar, historial = false) {
    for (const boton of todos("[data-ver]", raiz)) {
        boton.addEventListener("click", () => abrirDetalle(boton.dataset.ver, estado, alCambiar, historial));
    }
    for (const boton of todos("[data-editar]", raiz)) {
        boton.addEventListener("click", () => abrirMovimiento(estado, { id: boton.dataset.editar, alCambiar }));
    }
    for (const boton of todos("[data-anular]", raiz)) {
        const movimiento = movimientos.find(fila => String(fila.id) === boton.dataset.anular);
        boton.addEventListener("click", () => confirmarAnulacion(movimiento, alCambiar));
    }
}

async function abrirDetalle(id, estado, alCambiar, historial) {
    const caja = dialogo("Detalle del movimiento", "");
    cargando(caja);
    try {
        const movimiento = await solicitar("/movimientos/" + id);
        if (!caja.isConnected || !elegir("#dialogo").open) return;
        const acciones = historial && !movimiento.anulado ? `<div class="dialogo-acciones">
            <button class="boton peligro-suave" data-anular-detalle type="button">Anular</button>
            <button class="boton primario" data-editar-detalle type="button">Editar</button>
        </div>` : "";
        const contenido = dialogo("Detalle del movimiento", `
            <div class="detalle-importe">
                ${etiquetaTipo(movimiento.tipo)} ${importeMovimiento(movimiento, estado.negocio.moneda)}
            </div>
            <dl class="datos-detalle">
                <div><dt>Fecha</dt><dd>${fechaVisible(movimiento.fecha)}</dd></div>
                <div><dt>Categoría</dt><dd>${texto(movimiento.categoria)}</dd></div>
                <div><dt>Medio de pago</dt><dd>${texto(movimiento.medioPago)}</dd></div>
                <div><dt>Estado</dt><dd>${movimiento.anulado ? "Anulado" : "Registrado"}</dd></div>
                <div class="ancho-completo"><dt>Descripción</dt><dd>${texto(movimiento.descripcion || "Sin descripción")}</dd></div>
            </dl>${acciones}`);
        elegir("[data-editar-detalle]", contenido)?.addEventListener("click", () =>
            abrirMovimiento(estado, { id: movimiento.id, alCambiar }));
        elegir("[data-anular-detalle]", contenido)?.addEventListener("click", () => confirmarAnulacion(movimiento, alCambiar));
    } catch (error) {
        if (caja.isConnected) errorVista(caja, error, () => abrirDetalle(id, estado, alCambiar, historial));
    }
}

async function confirmarAnulacion(movimiento, alCambiar) {
    const cuerpo = dialogo("Anular movimiento", `<form class="formulario">
        ${mensajeFormulario}
        <p>Se anulará <strong>${texto(movimiento.descripcion || nombreTipo(movimiento.tipo))}</strong> del
            ${fechaVisible(movimiento.fecha)}. Se retirará del historial y de los totales.</p>
        <div class="dialogo-acciones">
            <button type="button" class="boton secundario" data-cerrar>Cancelar</button>
            <button type="submit" class="boton peligro">Anular movimiento</button>
        </div>
    </form>`);
    prepararFormulario(elegir("form", cuerpo), async () => {
        await solicitar("/movimientos/" + movimiento.id, { metodo: "DELETE" });
        if (cuerpo.isConnected) cerrarDialogo();
        avisar("Movimiento anulado.");
        await alCambiar?.();
    });
}

async function catalogosMovimiento() {
    return Promise.all([solicitar("/categorias"), solicitar("/medios-pago")]);
}

export async function abrirMovimiento(estado, { id, tipo = "INGRESO", alCambiar } = {}) {
    const cargador = dialogo(id ? "Editar movimiento" : "Nuevo movimiento", "");
    cargando(cargador);
    try {
        const [catalogos, movimiento] = await Promise.all([
            catalogosMovimiento(), id ? solicitar("/movimientos/" + id) : null
        ]);
        if (!cargador.isConnected || !elegir("#dialogo").open) return;
        if (movimiento?.anulado) {
            errorVista(cargador, new Error("El movimiento ya fue anulado."));
            return;
        }
        formularioMovimiento(estado, movimiento, tipo, catalogos, alCambiar);
    } catch (error) {
        if (cargador.isConnected) errorVista(cargador, error, () => abrirMovimiento(estado, { id, tipo, alCambiar }));
    }
}

function formularioMovimiento(estado, movimiento, tipo, catalogos, alCambiar) {
    const cuerpo = dialogo(movimiento ? "Editar movimiento" : "Nuevo movimiento", `
        <form class="formulario">
            ${mensajeFormulario}
            <div class="campos">
                <label class="ancho-completo">Tipo
                    <select name="tipo" required><option value="INGRESO">Ingreso</option><option value="EGRESO">Egreso</option></select>
                </label>
                <label>Importe (${texto(estado.negocio.moneda)})
                    <input name="importe" type="number" inputmode="decimal" min="0.01" max="999999999999.99" step="0.01"
                        placeholder="0,00" required>
                </label>
                <label>Fecha
                    <input name="fecha" type="date" min="0001-01-01" max="9999-12-31" required>
                </label>
                <label>Categoría<select name="categoriaId" required></select></label>
                <label>Medio de pago<select name="medioPagoId" required></select></label>
                <p class="mensaje ayuda ancho-completo" data-ayuda-catalogo hidden></p>
                <label class="ancho-completo">Descripción <span class="ayuda">(opcional)</span>
                    <textarea name="descripcion" rows="2" maxlength="300"></textarea>
                </label>
            </div>
            <div class="dialogo-acciones">
                <button type="button" class="boton secundario" data-cerrar>Cancelar</button>
                <button type="submit" class="boton primario">Guardar</button>
            </div>
        </form>`);
    const formulario = elegir("form", cuerpo);
    const campos = formulario.elements;
    campos.tipo.value = movimiento?.tipo ?? tipo;
    campos.fecha.value = movimiento?.fecha ?? fechaHoy();
    campos.importe.value = movimiento?.importe ?? "";
    campos.descripcion.value = movimiento?.descripcion ?? "";

    function actualizarOpciones(categoriaId, medioPagoId) {
        const [categorias, medios] = catalogos;
        const compatibles = categorias.filter(categoria => categoria.activa && categoria.tipo === campos.tipo.value);
        const activos = medios.filter(medio => medio.activo);
        campos.categoriaId.innerHTML = opciones(compatibles, "Selecciona una categoría");
        campos.medioPagoId.innerHTML = opciones(activos, "Selecciona un medio de pago");
        campos.categoriaId.value = String(categoriaId ?? "");
        campos.medioPagoId.value = String(medioPagoId ?? "");
        if (campos.categoriaId.selectedIndex === -1) campos.categoriaId.value = "";
        if (campos.medioPagoId.selectedIndex === -1) campos.medioPagoId.value = "";

        const ayuda = elegir("[data-ayuda-catalogo]", cuerpo);
        const instrucciones = [];
        if (!compatibles.length) instrucciones.push("Activa una categoría de este tipo en Categorías.");
        else if (categoriaId && !campos.categoriaId.value) instrucciones.push("Selecciona una categoría activa.");
        if (!activos.length) instrucciones.push("Activa un medio en Medios de pago.");
        else if (medioPagoId && !campos.medioPagoId.value) instrucciones.push("Selecciona un medio de pago activo.");
        ayuda.textContent = instrucciones.join(" ");
        ayuda.hidden = !instrucciones.length;
    }

    actualizarOpciones(movimiento?.categoriaId, movimiento?.medioPagoId);
    campos.tipo.addEventListener("change", () => actualizarOpciones(null, campos.medioPagoId.value));
    prepararFormulario(formulario, async datos => {
        const ruta = movimiento ? "/movimientos/" + movimiento.id : "/movimientos";
        datos.categoriaId = Number(datos.categoriaId);
        datos.medioPagoId = Number(datos.medioPagoId);
        try {
            await solicitar(ruta, { metodo: movimiento ? "PUT" : "POST", datos });
        } catch (error) {
            if (error.campos?.categoriaId || error.campos?.medioPagoId) {
                catalogos = await catalogosMovimiento().catch(() => catalogos);
                actualizarOpciones(datos.categoriaId, datos.medioPagoId);
            }
            throw error;
        }
        if (cuerpo.isConnected) cerrarDialogo();
        avisar(movimiento ? "Movimiento actualizado." : "Movimiento guardado.");
        await alCambiar?.();
    });
}

export function iniciarMovimientos(vista, estado) {
    vista.innerHTML = `
        <header class="cabecera-pagina">
            <h1 tabindex="-1">Movimientos</h1>
            <button class="boton primario" data-nuevo type="button">${icono("suma", 18)} Nuevo movimiento</button>
        </header>
        <section class="tarjeta filtros" aria-labelledby="titulo-filtros">
            <div class="subcabecera"><h2 id="titulo-filtros">Filtros</h2></div>
            <form class="formulario">
                ${mensajeFormulario}
                <div class="campos-filtros">
                    <label>Desde<input name="desde" type="date" min="0001-01-01" max="9999-12-31"></label>
                    <label>Hasta<input name="hasta" type="date" min="0001-01-01" max="9999-12-31"></label>
                    <label>Tipo<select name="tipo"><option value="">Todos</option><option value="INGRESO">Ingreso</option>
                        <option value="EGRESO">Egreso</option></select></label>
                    <label>Categoría<select name="categoriaId"><option value="">Todas</option></select></label>
                    <label>Medio de pago<select name="medioPagoId"><option value="">Todos</option></select></label>
                    <label>Buscar por descripción
                        <span class="entrada-icono">${icono("buscar", 16)}
                        <input name="descripcion" type="search" placeholder="Buscar movimiento" maxlength="300"></span>
                    </label>
                </div>
                <div class="filtro-acciones">
                    <button class="boton primario" type="submit">Aplicar filtros</button>
                    <button class="boton texto" type="reset">Limpiar</button>
                </div>
            </form>
        </section>
        <section class="tarjeta tarjeta-tabla" aria-labelledby="titulo-historial">
            <div class="subcabecera"><h2 id="titulo-historial">Historial</h2><span data-total class="ayuda" role="status"></span></div>
            <div data-lista></div>
        </section>`;

    const formulario = elegir("form", vista);
    const zona = elegir("[data-lista]", vista);
    const total = elegir("[data-total]", vista);
    let filtros = {};
    let pagina = 0;
    let solicitud = 0;

    async function cargar(nuevaPagina = pagina, mostrarCampo = false) {
        const numeroSolicitud = ++solicitud;
        cargando(zona);
        const consulta = new URLSearchParams({ ...filtros, pagina: nuevaPagina });
        try {
            const resultado = await solicitar("/movimientos?" + consulta);
            if (numeroSolicitud !== solicitud) return;
            if (nuevaPagina > 0 && nuevaPagina >= resultado.totalPaginas) {
                await cargar(Math.max(0, resultado.totalPaginas - 1));
                return;
            }
            pagina = resultado.pagina;
            total.textContent = resultado.totalMovimientos === 1 ? "1 movimiento" : `${resultado.totalMovimientos} movimientos`;
            if (!resultado.movimientos.length) {
                zona.innerHTML = vacio("No hay movimientos para mostrar", "Registra un movimiento o ajusta los filtros.");
                return;
            }
            zona.innerHTML = tablaMovimientos(resultado.movimientos, estado.negocio.moneda, true);
            activarTabla(zona, resultado.movimientos, estado, () => cargar(), true);
            if (resultado.totalPaginas > 1) agregarPaginacion(zona, resultado, cargar);
        } catch (error) {
            if (numeroSolicitud === solicitud) {
                errorVista(zona, error, () => cargar(nuevaPagina));
                if (mostrarCampo && error.campos && Object.keys(error.campos).length) throw error;
            }
        }
    }

    async function iniciar() {
        cargando(zona);
        try {
            const [categorias, medios] = await catalogosMovimiento();
            const campos = formulario.elements;
            function actualizarCategorias() {
                const tipo = campos.tipo.value;
                campos.categoriaId.innerHTML = opciones(categorias.filter(categoria => !tipo || categoria.tipo === tipo), "Todas");
            }
            actualizarCategorias();
            campos.medioPagoId.innerHTML = opciones(medios, "Todos");
            campos.tipo.addEventListener("change", actualizarCategorias);
            formulario.addEventListener("reset", () => queueMicrotask(() => {
                actualizarCategorias();
                elegir("[data-error]", formulario).hidden = true;
                todos("[aria-invalid]", formulario).forEach(campo => campo.removeAttribute("aria-invalid"));
                todos(".campo-error", formulario).forEach(campo => { campo.textContent = ""; });
                filtros = {};
                cargar(0);
            }));
            prepararFormulario(formulario, async datos => {
                filtros = Object.fromEntries(Object.entries(datos).filter(([, valor]) => valor.trim()));
                await cargar(0, true);
            });
            elegir("[data-nuevo]", vista).addEventListener("click", () =>
                abrirMovimiento(estado, { alCambiar: () => cargar() }));
            await cargar(0);
        } catch (error) {
            errorVista(zona, error, iniciar);
        }
    }

    iniciar();
}

function agregarPaginacion(zona, pagina, cargar) {
    zona.insertAdjacentHTML("beforeend", `<div class="paginacion">
        <span>Página ${pagina.pagina + 1} de ${pagina.totalPaginas}</span>
        <button class="boton secundario" type="button" aria-label="Página anterior" data-previo ${pagina.pagina === 0 ? "disabled" : ""}>
            ${icono("izquierda", 16)} <span>Anterior</span></button>
        <button class="boton secundario" type="button" aria-label="Página siguiente" data-siguiente
            ${pagina.pagina + 1 >= pagina.totalPaginas ? "disabled" : ""}><span>Siguiente</span> ${icono("derecha", 16)}</button>
    </div>`);
    elegir("[data-previo]", zona).addEventListener("click", () => cargar(pagina.pagina - 1));
    elegir("[data-siguiente]", zona).addEventListener("click", () => cargar(pagina.pagina + 1));
}
