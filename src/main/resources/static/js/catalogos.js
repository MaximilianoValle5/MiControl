import { solicitar } from "./api.js";
import {
    avisar, cargando, cerrarDialogo, dialogo, elegir, errorVista, etiquetaTipo, icono,
    mensajeFormulario, prepararFormulario, texto, todos, vacio
} from "./utilidades.js";

export function iniciarCatalogo(vista, esCategoria) {
    const ruta = esCategoria ? "/categorias" : "/medios-pago";
    const titulo = esCategoria ? "Categorías" : "Medios de pago";
    const singular = esCategoria ? "categoría" : "medio de pago";
    const iconoCatalogo = esCategoria ? "categorias" : "pago";
    vista.innerHTML = `
        <header class="cabecera-pagina">
            <h1 tabindex="-1">${titulo}</h1>
            <button class="boton primario" data-nuevo type="button">${icono("suma", 18)}
                ${esCategoria ? "Nueva categoría" : "Nuevo medio de pago"}</button>
        </header>
        <section class="tarjeta tarjeta-tabla" aria-label="${titulo}">
            <div class="subcabecera"><h2>${esCategoria ? "Tus categorías" : "Tus medios de pago"}</h2></div>
            <div data-elementos></div>
        </section>`;
    const listado = elegir("[data-elementos]", vista);

    async function cargar() {
        cargando(listado);
        try {
            const elementos = await solicitar(ruta);
            if (!elementos.length) {
                listado.innerHTML = vacio(esCategoria ? "Sin categorías" : "Sin medios de pago",
                    "Agrega un elemento para usarlo en tus movimientos.", iconoCatalogo);
                return;
            }
            listado.innerHTML = tabla(elementos, esCategoria);
            for (const boton of todos("[data-editar]", listado)) {
                const elemento = elementos.find(fila => String(fila.id) === boton.dataset.editar);
                boton.addEventListener("click", () => editar(elemento));
            }
            for (const boton of todos("[data-estado]", listado)) {
                const elemento = elementos.find(fila => String(fila.id) === boton.dataset.estado);
                boton.addEventListener("click", () => cambiarEstado(elemento, boton));
            }
        } catch (error) {
            errorVista(listado, error, cargar);
        }
    }

    function editar(elemento) {
        const nombreDialogo = elemento ? "Editar " + singular
            : esCategoria ? "Nueva categoría" : "Nuevo medio de pago";
        const cuerpo = dialogo(nombreDialogo, `<form class="formulario">
            ${mensajeFormulario}
            <label>Nombre
                <input name="nombre" maxlength="${esCategoria ? 80 : 60}" value="${texto(elemento?.nombre)}" required>
            </label>
            ${esCategoria ? `<label>Tipo
                <select name="tipo" required><option value="INGRESO">Ingreso</option><option value="EGRESO">Egreso</option></select>
            </label>` : ""}
            <div class="dialogo-acciones">
                <button class="boton secundario" data-cerrar type="button">Cancelar</button>
                <button class="boton primario" type="submit">Guardar</button>
            </div>
        </form>`);
        const formulario = elegir("form", cuerpo);
        if (esCategoria) formulario.elements.tipo.value = elemento?.tipo ?? "EGRESO";
        prepararFormulario(formulario, async datos => {
            await solicitar(elemento ? ruta + "/" + elemento.id : ruta, { metodo: elemento ? "PUT" : "POST", datos });
            if (cuerpo.isConnected) cerrarDialogo();
            avisar(esCategoria ? "Categoría guardada." : "Medio de pago guardado.");
            await cargar();
        });
    }

    async function cambiarEstado(elemento, boton) {
        boton.disabled = true;
        const activo = !(esCategoria ? elemento.activa : elemento.activo);
        try {
            await solicitar(ruta + "/" + elemento.id + "/estado", { metodo: "PATCH", datos: { activo } });
            avisar(activo ? "El elemento está disponible para nuevos movimientos." : "Elemento desactivado.");
            await cargar();
        } catch (error) {
            avisar(error.message, true);
        } finally {
            boton.disabled = false;
        }
    }

    elegir("[data-nuevo]", vista).addEventListener("click", () => editar(null));
    cargar();
}

function tabla(elementos, esCategoria) {
    return `<div class="desplazamiento tabla-catalogo" tabindex="0" role="region" aria-label="Listado">
        <table class="tabla">
            <thead><tr><th scope="col">Nombre</th>${esCategoria ? '<th scope="col">Tipo</th>' : ""}
                <th scope="col">Estado</th><th scope="col"><span class="sr">Acciones</span></th></tr></thead>
            <tbody>${elementos.map(elemento => {
                const activo = esCategoria ? elemento.activa : elemento.activo;
                const estado = activo ? "Activo" : "Inactivo";
                const accion = activo ? "Desactivar" : "Activar";
                return `<tr>
                    <td><strong>${texto(elemento.nombre)}</strong></td>
                    ${esCategoria ? `<td>${etiquetaTipo(elemento.tipo)}</td>` : ""}
                    <td><span class="etiqueta ${activo ? "etiqueta-activa" : "etiqueta-neutra"}">${estado}</span></td>
                    <td><div class="acciones-tabla">
                        <button type="button" class="boton-icono" data-editar="${elemento.id}" title="Editar" aria-label="Editar ${texto(elemento.nombre)}">
                            ${icono("editar", 17)}</button>
                        <button type="button" class="boton texto boton-estado" data-estado="${elemento.id}" aria-label="${accion} ${texto(elemento.nombre)}">
                            ${accion}</button>
                    </div></td>
                </tr>`;
            }).join("")}</tbody>
        </table></div>`;
}
