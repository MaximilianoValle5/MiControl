import { solicitar } from "./api.js";
import { graficoCategorias, graficoSerie, tarjetasPeriodo } from "./graficos.js";
import { abrirMovimiento, activarTabla, tablaMovimientos } from "./movimientos.js";
import { atributosMes, cargando, dinero, elegir, errorVista, fechaHoy, icono, mesVisible, texto, vacio } from "./utilidades.js";

export function iniciarDashboard(vista, estado) {
    vista.innerHTML = `
        <header class="cabecera-pagina">
            <div class="saludo-inicio">
                <h1 tabindex="-1">¡Hola, ${texto(estado.usuario.nombre)}!</h1>
                <p class="texto-secundario">Te damos la bienvenida a MiControl.</p>
            </div>
            <div class="acciones-cabecera">
                <label class="periodo-campo"><span class="sr">Mes del resumen</span>
                    <input name="mes" ${atributosMes} value="${fechaHoy().slice(0, 7)}">
                </label>
                <button class="boton secundario" type="button" data-egreso>${icono("menos", 17)} Nuevo egreso</button>
                <button class="boton primario" type="button" data-ingreso>${icono("suma", 18)} Nuevo ingreso</button>
            </div>
        </header>
        <div class="panel-dashboard" data-resumen></div>`;
    const mes = elegir("input", vista);
    const resumen = elegir("[data-resumen]", vista);
    let numeroSolicitud = 0;

    async function cargar() {
        const consulta = ++numeroSolicitud;
        cargando(resumen);
        if (!mes.validity.valid) {
            errorVista(resumen, new Error("Selecciona un mes válido para consultar el resumen."));
            return;
        }
        const periodo = encodeURIComponent(mes.value);
        try {
            const [datos, meses, categorias] = await Promise.all([
                solicitar("/dashboard/resumen?mes=" + periodo),
                solicitar("/estadisticas/mensuales?hasta=" + periodo),
                solicitar("/estadisticas/categorias?tipo=EGRESO&mes=" + periodo)
            ]);
            if (consulta !== numeroSolicitud) return;
            resumen.innerHTML = `
                ${tarjetasPeriodo(datos.periodo, datos.moneda, datos.comparativa)}
                <article class="tarjeta saldo">
                    <span class="saldo-icono">${icono("saldo", 20)}</span>
                    <div><h2>Saldo acumulado estimado</h2>
                        <p>Saldo inicial mas ingresos menos egresos registrados.</p></div>
                    <strong>${dinero(datos.saldoAcumuladoEstimado, datos.moneda)}</strong>
                </article>
                <div class="rejilla-graficos">
                    <section class="tarjeta grafico-tarjeta" aria-labelledby="evolucion-titulo">
                        <div class="subcabecera"><h2 id="evolucion-titulo">Evolución mensual</h2>
                            <span class="ayuda">Últimos ${meses.length} meses</span></div>
                        ${graficoSerie(meses, datos.moneda)}
                    </section>
                    <section class="tarjeta grafico-tarjeta" aria-labelledby="egresos-titulo">
                        <div class="subcabecera"><h2 id="egresos-titulo">Egresos por categoría</h2>
                            <span class="ayuda">${mesVisible(datos.periodo.mes)}</span></div>
                        ${graficoCategorias(categorias, datos.periodo.egresos, datos.moneda)}
                    </section>
                </div>
                <section class="tarjeta tarjeta-tabla" aria-labelledby="recientes-titulo">
                    <div class="subcabecera"><h2 id="recientes-titulo">Últimos movimientos</h2>
                        <a class="enlace-flecha" href="#movimientos">Ver historial ${icono("flecha", 17)}</a></div>
                    ${datos.recientes.length ? tablaMovimientos(datos.recientes, datos.moneda)
                        : vacio("Todavía no hay movimientos", "Registra un ingreso o egreso para empezar.")}
                </section>`;
            activarTabla(resumen, datos.recientes, estado, cargar);
        } catch (error) {
            if (consulta === numeroSolicitud) errorVista(resumen, error, cargar);
        }
    }

    mes.addEventListener("change", cargar);
    elegir("[data-ingreso]", vista).addEventListener("click", () => abrirMovimiento(estado, { tipo: "INGRESO", alCambiar: cargar }));
    elegir("[data-egreso]", vista).addEventListener("click", () => abrirMovimiento(estado, { tipo: "EGRESO", alCambiar: cargar }));
    cargar();
}
