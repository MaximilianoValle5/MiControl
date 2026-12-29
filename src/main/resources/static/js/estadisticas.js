import { solicitar } from "./api.js";
import { graficoCategorias, graficoSerie, tarjetasPeriodo } from "./graficos.js";
import { atributosMes, cargando, elegir, errorVista, fechaHoy, inicioSerie, mensajeFormulario, prepararFormulario } from "./utilidades.js";

function enCentavos(importe) {
    const [entero, decimal = ""] = importe.split(".");
    return BigInt(entero) * 100n + BigInt(decimal.padEnd(2, "0"));
}

function enDecimal(centavos) {
    const positivo = centavos < 0 ? -centavos : centavos;
    return `${centavos < 0 ? "-" : ""}${positivo / 100n}.${String(positivo % 100n).padStart(2, "0")}`;
}

function totalesPeriodo(meses) {
    // Los totales del rango mantienen los centavos incluso con importes muy grandes.
    const ingresos = meses.reduce((total, mes) => total + enCentavos(mes.ingresos), 0n);
    const egresos = meses.reduce((total, mes) => total + enCentavos(mes.egresos), 0n);
    return { ingresos: enDecimal(ingresos), egresos: enDecimal(egresos), balancePeriodo: enDecimal(ingresos - egresos) };
}

export function iniciarEstadisticas(vista, estado) {
    const hoy = fechaHoy().slice(0, 7);
    const moneda = estado.negocio.moneda;
    vista.innerHTML = `
        <header class="cabecera-pagina"><h1 tabindex="-1">Estadísticas</h1></header>
        <section class="tarjeta filtros" aria-labelledby="titulo-periodo">
            <div class="subcabecera"><h2 id="titulo-periodo">Período mensual</h2></div>
            <form class="formulario" data-periodo>
                ${mensajeFormulario}
                <div class="controles-periodo">
                    <label>Desde<input name="desde" ${atributosMes} value="${inicioSerie(hoy)}"></label>
                    <label>Hasta<input name="hasta" ${atributosMes} value="${hoy}"></label>
                    <button class="boton primario" type="submit">Consultar</button>
                </div>
            </form>
        </section>
        <div data-indicadores></div>
        <section class="tarjeta grafico-tarjeta" aria-labelledby="titulo-serie">
            <div class="subcabecera"><h2 id="titulo-serie">Ingresos y egresos por mes</h2></div>
            <div data-serie></div>
        </section>
        <section class="tarjeta grafico-tarjeta" aria-labelledby="titulo-distribucion">
            <div class="subcabecera">
                <h2 id="titulo-distribucion">Egresos por categoría</h2>
                <label class="periodo-campo"><span class="sr">Mes de egresos</span>
                    <input name="mes" ${atributosMes} value="${hoy}">
                </label>
            </div>
            <div data-distribucion></div>
        </section>`;

    const formulario = elegir("[data-periodo]", vista);
    const indicadores = elegir("[data-indicadores]", vista);
    const grafico = elegir("[data-serie]", vista);
    const mes = elegir("[name=mes]", vista);
    const distribucion = elegir("[data-distribucion]", vista);
    let solicitudCategoria = 0;

    async function cargarSerie(desde, hasta, mostrarCampo = false) {
        cargando(grafico);
        indicadores.replaceChildren();
        const consulta = new URLSearchParams({ desde, hasta });
        try {
            const datos = await solicitar("/estadisticas/mensuales?" + consulta);
            indicadores.innerHTML = tarjetasPeriodo(totalesPeriodo(datos), moneda);
            grafico.innerHTML = graficoSerie(datos, moneda, true);
        } catch (error) {
            errorVista(grafico, error, () => cargarSerie(desde, hasta));
            if (mostrarCampo && error.campos && Object.keys(error.campos).length) throw error;
        }
    }

    async function cargarCategorias() {
        const numeroSolicitud = ++solicitudCategoria;
        cargando(distribucion);
        if (!mes.validity.valid) {
            errorVista(distribucion, new Error("Selecciona un mes válido para consultar los egresos."));
            return;
        }
        const periodo = encodeURIComponent(mes.value);
        try {
            const [categorias, comparativa] = await Promise.all([
                solicitar("/estadisticas/categorias?tipo=EGRESO&mes=" + periodo),
                solicitar("/estadisticas/comparativa?mes=" + periodo)
            ]);
            if (numeroSolicitud === solicitudCategoria) {
                distribucion.innerHTML = graficoCategorias(categorias, comparativa.actual.egresos, moneda);
            }
        } catch (error) {
            if (numeroSolicitud === solicitudCategoria) errorVista(distribucion, error, cargarCategorias);
        }
    }

    prepararFormulario(formulario, async datos => {
        await cargarSerie(datos.desde, datos.hasta, true);
        if (mes.value < datos.desde || mes.value > datos.hasta) {
            mes.value = datos.hasta;
            await cargarCategorias();
        }
    });
    mes.addEventListener("change", cargarCategorias);
    cargarSerie(formulario.elements.desde.value, hoy);
    cargarCategorias();
}
