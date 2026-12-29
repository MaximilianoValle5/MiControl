const BASE_API = "/api";
const METODOS_SIN_CSRF = ["GET", "HEAD", "OPTIONS"];

function leerCsrf() {
    const cookie = document.cookie.split("; ").find(valor => valor.startsWith("XSRF-TOKEN="));
    return cookie ? decodeURIComponent(cookie.slice("XSRF-TOKEN=".length)) : null;
}

async function solicitarCsrf() {
    const respuesta = await fetch(BASE_API + "/auth/csrf", { cache: "no-store" });
    if (!respuesta.ok) {
        throw new Error("No se pudo preparar la solicitud. Intenta nuevamente.");
    }
}

export async function solicitar(ruta, { metodo = "GET", datos, redirigir = true } = {}) {
    const cabeceras = { Accept: "application/json" };
    let cuerpo;
    if (datos instanceof URLSearchParams) {
        cuerpo = datos;
    } else if (datos !== undefined) {
        cabeceras["Content-Type"] = "application/json";
        cuerpo = JSON.stringify(datos);
    }

    let respuesta;
    let error;
    try {
        const necesitaCsrf = !METODOS_SIN_CSRF.includes(metodo);
        if (necesitaCsrf) {
            if (!leerCsrf()) await solicitarCsrf();
            cabeceras["X-XSRF-TOKEN"] = leerCsrf() ?? "";
        }
        const enviar = () => fetch(BASE_API + ruta, {
            method: metodo, headers: cabeceras, body: cuerpo, cache: "no-store"
        });
        respuesta = await enviar();
        if (necesitaCsrf && respuesta.status === 403) {
            error = await respuesta.json().catch(() => ({}));
            if (error.codigo === "CSRF_INVALIDO") {
                // Es seguro reintentar porque Spring rechazo la primera solicitud antes de procesarla.
                await solicitarCsrf();
                cabeceras["X-XSRF-TOKEN"] = leerCsrf() ?? "";
                respuesta = await enviar();
                error = null;
            }
        }
    } catch (causa) {
        if (causa instanceof TypeError) {
            throw new Error("No se pudo conectar con MiControl. Revisa la conexión e intenta nuevamente.");
        }
        throw causa;
    }

    if (respuesta.status === 204) return null;
    const datosRespuesta = error ?? await respuesta.json().catch(() => ({}));
    if (respuesta.ok) return datosRespuesta;

    if (respuesta.status === 401 && redirigir && datosRespuesta.codigo === "SIN_SESION") {
        window.location.replace("/login.html?sesion=vencida");
    }
    throw Object.assign(new Error(datosRespuesta.mensaje || "No se pudo completar la solicitud."), {
        estado: respuesta.status,
        campos: datosRespuesta.campos ?? {}
    });
}
