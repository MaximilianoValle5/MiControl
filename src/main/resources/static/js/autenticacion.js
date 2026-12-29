import { solicitar } from "./api.js";
import { elegir, prepararFormulario } from "./utilidades.js";

const login = elegir("#login");
const registro = elegir("#registro");
const parametros = new URLSearchParams(location.search);

if (login) {
    const aviso = elegir("#aviso-registro");
    if (parametros.has("registro")) aviso.hidden = false;
    if (parametros.get("sesion") === "vencida") {
        aviso.hidden = false;
        aviso.classList.remove("mensaje-exito");
        aviso.textContent = "Tu sesión terminó. Vuelve a iniciar sesión para continuar.";
    }

    prepararFormulario(login, async datos => {
        const credenciales = new URLSearchParams({ ...datos, email: datos.email.trim() });
        await solicitar("/auth/login", { metodo: "POST", datos: credenciales, redirigir: false });
        location.replace("/");
    });
}

if (registro) {
    prepararFormulario(registro, async datos => {
        const respuesta = {
            perfil: { nombre: datos["perfil.nombre"], email: datos["perfil.email"] },
            contrasena: datos.contrasena,
            negocio: {
                nombre: datos["negocio.nombre"],
                moneda: datos["negocio.moneda"],
                saldoInicial: datos["negocio.saldoInicial"] || null,
                descripcion: datos["negocio.descripcion"]
            }
        };
        await solicitar("/auth/registro", { metodo: "POST", datos: respuesta, redirigir: false });
        location.replace("/login.html?registro=ok");
    });
}
