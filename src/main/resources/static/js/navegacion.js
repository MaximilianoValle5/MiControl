import { solicitar } from "./api.js";
import { avisar, elegir, errorVista, icono, todos } from "./utilidades.js";
import { iniciarDashboard } from "./dashboard.js";
import { iniciarMovimientos } from "./movimientos.js";
import { iniciarCatalogo } from "./catalogos.js";
import { iniciarEstadisticas } from "./estadisticas.js";
import { iniciarConfiguracion } from "./configuracion.js";

const paginas = {
    inicio: { titulo: "Inicio", icono: "inicio", mostrar: iniciarDashboard },
    movimientos: { titulo: "Movimientos", icono: "movimientos", mostrar: iniciarMovimientos },
    estadisticas: { titulo: "Estadísticas", icono: "estadisticas", mostrar: iniciarEstadisticas },
    categorias: { titulo: "Categorías", icono: "categorias", mostrar: vista => iniciarCatalogo(vista, true) },
    "medios-pago": { titulo: "Medios de pago", icono: "pago", mostrar: vista => iniciarCatalogo(vista, false) },
    configuracion: { titulo: "Configuración", icono: "configuracion", mostrar: iniciarConfiguracion }
};
const paginasPrincipales = ["inicio", "movimientos", "estadisticas"];
const paginasGestion = ["categorias", "medios-pago", "configuracion"];
const contenido = elegir("#contenido");

const estado = { usuario: null, negocio: null, actualizarCabecera, salir };
let paginaActual;

function enlace(pagina) {
    const { titulo, icono: dibujo } = paginas[pagina];
    return `<a class="enlace-lateral" href="#${pagina}">${icono(dibujo)}<span>${titulo}</span></a>`;
}

function actualizarCabecera() {
    elegir("#nombre-negocio").textContent = estado.negocio.nombre;
    const moneda = elegir("#moneda-negocio");
    moneda.textContent = estado.negocio.moneda;
    moneda.hidden = false;
    elegir("#nombre-usuario").textContent = estado.usuario.nombre;
    elegir("#avatar-usuario").textContent = estado.usuario.nombre.split(/\s+/).slice(0, 2)
        .map(palabra => palabra[0]).join("").toLocaleUpperCase("es-AR");
}

function mostrarPagina() {
    const destino = location.hash.slice(1);
    const pagina = Object.hasOwn(paginas, destino) ? destino : "inicio";
    if (pagina === paginaActual) return;
    paginaActual = pagina;

    if (elegir("#dialogo").open) elegir("#dialogo").close();
    for (const link of todos("nav a")) {
        const hash = link.getAttribute("href");
        const movil = link.closest("#navegacion-movil");
        const activo = hash === "#" + pagina;
        const gestion = movil && hash === "#configuracion" && paginasGestion.includes(pagina);
        link.classList.toggle("seleccionado", activo || gestion);
        if (activo) link.setAttribute("aria-current", "page");
        else link.removeAttribute("aria-current");
    }

    document.title = paginas[pagina].titulo + " | MiControl";
    const vista = document.createElement("section");
    vista.className = "vista";
    contenido.replaceChildren(vista);
    paginas[pagina].mostrar(vista, estado);
    if (destino) elegir("h1", vista)?.focus({ preventScroll: true });
    window.scrollTo(0, 0);
}

async function salir(boton) {
    boton.disabled = true;
    try {
        await solicitar("/auth/logout", { metodo: "POST" });
        location.replace("/login.html");
    } catch (error) {
        avisar(error.message, true);
    } finally {
        boton.disabled = false;
    }
}

async function iniciar() {
    try {
        [estado.usuario, estado.negocio] = await Promise.all([solicitar("/auth/yo"), solicitar("/negocio")]);
        actualizarCabecera();
        mostrarPagina();
        window.addEventListener("hashchange", mostrarPagina);
    } catch (error) {
        errorVista(contenido, error, iniciar);
    }
}

elegir("#navegacion-lateral").innerHTML = `<div class="nav-grupo">${paginasPrincipales.map(enlace).join("")}</div>
    <div class="nav-grupo">${paginasGestion.map(enlace).join("")}</div>`;
elegir("#navegacion-movil").innerHTML = [...paginasPrincipales, "configuracion"].map(enlace).join("");
elegir("#icono-negocio").innerHTML = icono("negocio", 18);
const botonSalir = elegir("#salir");
botonSalir.innerHTML = `${icono("salir")}<span>Cerrar sesión</span>`;
botonSalir.addEventListener("click", () => salir(botonSalir));
elegir(".saltar").addEventListener("click", evento => {
    evento.preventDefault();
    contenido.focus();
});
iniciar();
