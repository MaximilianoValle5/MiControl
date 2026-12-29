import { solicitar } from "./api.js";
import { avisar, elegir, icono, mensajeFormulario, opcionesMoneda, prepararFormulario, texto } from "./utilidades.js";

export function iniciarConfiguracion(vista, estado) {
    vista.innerHTML = `
        <header class="cabecera-pagina"><h1 tabindex="-1">Configuración</h1></header>
        <div class="rejilla-configuracion">
            <section class="tarjeta configuracion-tarjeta" aria-labelledby="titulo-negocio">
                <div class="subcabecera"><h2 id="titulo-negocio">Datos del negocio</h2></div>
                <form class="formulario" data-negocio>
                    ${mensajeFormulario}
                    <div class="campos">
                        <label class="ancho-completo">Nombre del negocio
                            <input name="nombre" value="${texto(estado.negocio.nombre)}" maxlength="120" required>
                        </label>
                        <label>Moneda
                            <input name="moneda" list="monedas" value="${texto(estado.negocio.moneda)}"
                                maxlength="3" pattern="[A-Za-z]{3}" required>
                            ${opcionesMoneda()}
                        </label>
                        <label>Saldo inicial <span class="ayuda">(opcional)</span>
                            <input name="saldoInicial" value="${estado.negocio.saldoInicial}" type="number"
                                inputmode="decimal" min="0" max="999999999999.99" step="0.01">
                        </label>
                        <p class="ayuda ancho-completo">Al cambiar la moneda se mantiene el valor numérico de los importes guardados.</p>
                        <label class="ancho-completo">Descripción <span class="ayuda">(opcional)</span>
                            <textarea name="descripcion" rows="3" maxlength="250">${texto(estado.negocio.descripcion)}</textarea>
                        </label>
                    </div>
                    <button class="boton primario" type="submit">Guardar negocio</button>
                </form>
            </section>
            <section class="tarjeta configuracion-tarjeta" aria-labelledby="titulo-perfil">
                <div class="subcabecera"><h2 id="titulo-perfil">Mi perfil</h2></div>
                <form class="formulario" data-perfil>
                    ${mensajeFormulario}
                    <label>Nombre
                        <input name="nombre" autocomplete="name" value="${texto(estado.usuario.nombre)}" maxlength="100" required>
                    </label>
                    <label>Correo electrónico
                        <input name="email" type="email" autocomplete="email" value="${texto(estado.usuario.email)}" maxlength="150" required>
                    </label>
                    <button class="boton primario" type="submit">Guardar perfil</button>
                </form>
            </section>
            <section class="tarjeta configuracion-tarjeta" aria-labelledby="titulo-contrasena">
                <div class="subcabecera"><h2 id="titulo-contrasena">Cambiar contraseña</h2></div>
                <form class="formulario" data-contrasena>
                    ${mensajeFormulario}
                    <label>Contraseña actual
                        <input type="password" name="actual" autocomplete="current-password" maxlength="72" required>
                    </label>
                    <label>Nueva contraseña
                        <input type="password" name="nueva" autocomplete="new-password" minlength="8" maxlength="72" required>
                    </label>
                    <button class="boton primario" type="submit">Cambiar contraseña</button>
                </form>
            </section>
            <section class="tarjeta configuracion-tarjeta" aria-labelledby="titulo-gestion">
                <div class="subcabecera"><h2 id="titulo-gestion">Gestión del negocio</h2></div>
                <div class="enlaces-configuracion">
                    <a href="#categorias">${icono("categorias")}<span>Categorías</span>${icono("derecha", 17)}</a>
                    <a href="#medios-pago">${icono("pago")}<span>Medios de pago</span>${icono("derecha", 17)}</a>
                </div>
                <button type="button" class="boton secundario" data-cerrar-sesion>${icono("salir", 18)} Cerrar sesión</button>
            </section>
        </div>`;

    const negocio = elegir("[data-negocio]", vista);
    prepararFormulario(negocio, async datos => {
        datos.saldoInicial = datos.saldoInicial || null;
        estado.negocio = await solicitar("/negocio", { metodo: "PUT", datos });
        negocio.elements.nombre.value = estado.negocio.nombre;
        negocio.elements.moneda.value = estado.negocio.moneda;
        negocio.elements.saldoInicial.value = estado.negocio.saldoInicial;
        negocio.elements.descripcion.value = estado.negocio.descripcion ?? "";
        estado.actualizarCabecera();
        avisar("Datos del negocio actualizados.");
    });

    const perfil = elegir("[data-perfil]", vista);
    prepararFormulario(perfil, async datos => {
        estado.usuario = await solicitar("/usuarios/perfil", { metodo: "PUT", datos });
        estado.actualizarCabecera();
        perfil.elements.nombre.value = estado.usuario.nombre;
        perfil.elements.email.value = estado.usuario.email;
        avisar("Perfil actualizado.");
    });

    const contrasena = elegir("[data-contrasena]", vista);
    prepararFormulario(contrasena, async datos => {
        await solicitar("/usuarios/contrasena", { metodo: "PUT", datos });
        contrasena.reset();
        avisar("Contraseña actualizada.");
    });

    const salir = elegir("[data-cerrar-sesion]", vista);
    salir.addEventListener("click", () => estado.salir(salir));
}
