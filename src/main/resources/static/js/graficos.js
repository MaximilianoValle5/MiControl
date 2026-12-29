import { dinero, icono, mesVisible, numero, texto, vacio } from "./utilidades.js";

const COLORES_CATEGORIA = ["#2563EB", "#E97D27", "#0F9275", "#8354C6", "#D84C75", "#2A8BBA",
    "#727D26", "#5947A3", "#C26E50", "#4173A7"];

function leyendaSerie() {
    return `<div class="leyenda-serie">
        <span><i class="muestra ingreso-grafico"></i> Ingresos</span>
        <span><i class="muestra egreso-grafico"></i> Egresos</span>
    </div>`;
}

function escalaSuperior(importe) {
    const unidad = 10 ** Math.floor(Math.log10(importe));
    const unidades = importe / unidad;
    const marca = [1, 2, 2.5, 5, 10].find(valor => valor >= unidades) ?? 10;
    return marca * unidad;
}

function crearSerie(meses, moneda, barras) {
    const ancho = Math.max(620, barras ? meses.length * 74 + 86 : 620);
    const alto = 225;
    const izquierda = 61;
    const derecha = ancho - 18;
    const suelo = 178;
    const techo = 17;
    const maximo = escalaSuperior(Math.max(...meses.flatMap(mes => [Number(mes.ingresos), Number(mes.egresos)])));
    const paso = (derecha - izquierda) / meses.length;
    const posicionX = indice => izquierda + paso * (indice + 0.5);
    const posicionY = importe => suelo - (Number(importe) / maximo) * (suelo - techo);
    const formatoCompacto = new Intl.NumberFormat("es-AR", { notation: "compact", maximumFractionDigits: 2 });
    let elementos = "";
    for (let indice = 0; indice <= 4; indice++) {
        const importe = maximo * indice / 4;
        const y = posicionY(importe);
        elementos += `<line x1="${izquierda}" x2="${derecha}" y1="${y}" y2="${y}" class="guia"/>
            <text x="${izquierda - 10}" y="${y + 4}" text-anchor="end">${formatoCompacto.format(importe)}</text>`;
    }
    elementos += meses.map((mes, indice) => `<text x="${posicionX(indice)}" y="${suelo + 25}" text-anchor="middle">
        ${texto(mesVisible(mes.mes, true))}</text>`).join("");

    if (barras) {
        const anchoBarra = Math.min(paso / 4, 24);
        for (const [indice, datos] of meses.entries()) {
            const x = posicionX(indice);
            const valores = [[datos.ingresos, x - anchoBarra - 3, "ingreso-grafico", "Ingresos"],
                [datos.egresos, x + 3, "egreso-grafico", "Egresos"]];
            for (const [importe, centro, clase, nombre] of valores) {
                const y = posicionY(importe);
                elementos += `<rect x="${centro}" y="${y}" width="${anchoBarra}" height="${suelo - y}" rx="3" class="${clase}">
                    <title>${mesVisible(datos.mes)} - ${nombre} ${dinero(importe, moneda)}</title></rect>`;
            }
        }
    } else {
        for (const [campo, clase, nombre] of [["ingresos", "ingreso-grafico", "Ingresos"], ["egresos", "egreso-grafico", "Egresos"]]) {
            const puntos = meses.map((mes, indice) => `${posicionX(indice)},${posicionY(mes[campo])}`).join(" ");
            elementos += `<polyline points="${puntos}" class="linea-serie ${clase}"/>`;
            elementos += meses.map((mes, indice) => `<circle cx="${posicionX(indice)}" cy="${posicionY(mes[campo])}" r="4.5" class="${clase}">
                <title>${mesVisible(mes.mes)} - ${nombre} ${dinero(mes[campo], moneda)}</title></circle>`).join("");
        }
    }

    const clase = ancho > 620 ? "envoltura-grafico grafico-ancho" : "envoltura-grafico";
    return `<div class="${clase}" tabindex="0" role="region" aria-label="Gráfico mensual">
        <svg class="grafico-serie" width="${ancho}" height="${alto}" viewBox="0 0 ${ancho} ${alto}"
             role="img" aria-label="${barras ? "Barras comparativas" : "Evolución"} de ingresos y egresos por mes">
             ${elementos}</svg>
        </div>`;
}

function tablaSerie(meses, moneda) {
    return `<div class="desplazamiento" tabindex="0" role="region" aria-label="Importes por mes">
        <table class="tabla valores-serie">
            <thead><tr><th scope="col">Mes</th><th scope="col" class="numerico">Ingresos</th>
                <th scope="col" class="numerico">Egresos</th><th scope="col" class="numerico">Balance</th></tr></thead>
            <tbody>${meses.map(mes => `<tr><th scope="row">${texto(mesVisible(mes.mes))}</th>
                <td class="numerico">${dinero(mes.ingresos, moneda)}</td><td class="numerico">${dinero(mes.egresos, moneda)}</td>
                <td class="numerico">${dinero(mes.balancePeriodo, moneda)}</td></tr>`).join("")}</tbody>
        </table></div>`;
}

export function graficoSerie(meses, moneda, barras = false) {
    if (!meses.some(mes => Number(mes.ingresos) || Number(mes.egresos))) {
        return leyendaSerie() + vacio("Sin movimientos en el período", "La evolución aparecerá al registrar movimientos.", "estadisticas");
    }
    return `${leyendaSerie()}${crearSerie(meses, moneda, barras)}
        <details class="detalle-grafico"><summary>Ver valores por mes</summary>${tablaSerie(meses, moneda)}</details>`;
}

export function graficoCategorias(categorias, total, moneda) {
    if (!categorias.length) {
        return vacio("Sin egresos en el mes", "Los importes se agruparán por categoría.", "categorias");
    }
    let acumulado = 0;
    const segmentos = [];
    const filas = [];
    for (const [indice, categoria] of categorias.entries()) {
        const proporcion = Number(categoria.total) * 100 / Number(total);
        const color = COLORES_CATEGORIA[indice % COLORES_CATEGORIA.length];
        segmentos.push(`<circle cx="72" cy="72" r="57" pathLength="100" stroke="${color}" stroke-width="17" fill="none"
            stroke-dasharray="${proporcion} ${100 - proporcion}" stroke-dashoffset="${-acumulado}" transform="rotate(-90 72 72)"/>`);
        acumulado += proporcion;
        filas.push(`<li><span class="categoria-leyenda">
            <svg width="10" height="10" viewBox="0 0 10 10" aria-hidden="true"><circle cx="5" cy="5" r="5" fill="${color}"/></svg>
            <span>${texto(categoria.nombre)}</span></span>
            <strong>${dinero(categoria.total, moneda)}</strong><span class="porcentaje">${numero(categoria.porcentaje)}%</span></li>`);
    }
    return `<div class="distribucion">
        <div class="anillo">
            <svg viewBox="0 0 144 144" width="144" height="144" role="img" aria-label="Distribución de egresos por categoría">
                ${segmentos.join("")}
            </svg>
            <div class="anillo-centro"><span>Total</span><strong>${dinero(total, moneda)}</strong></div>
        </div>
        <ul class="leyenda-categorias">${filas.join("")}</ul>
    </div>`;
}

function variacion(valor) {
    if (valor == null) return "Sin comparación";
    const clase = valor > 0 ? "positiva" : valor < 0 ? "negativa" : "";
    return `<span class="variacion ${clase}">${valor > 0 ? "+" : ""}${numero(valor)}%</span> vs. mes anterior`;
}

export function tarjetasPeriodo(periodo, moneda, comparativa) {
    const tarjetas = [
        ["ingreso", "Ingresos", periodo.ingresos, comparativa ? variacion(comparativa.variacionIngresos) : ""],
        ["egreso", "Egresos", periodo.egresos, comparativa ? variacion(comparativa.variacionEgresos) : ""],
        ["balance", "Balance de movimientos", periodo.balancePeriodo, comparativa ? "Ingresos menos egresos" : ""]
    ];
    return `<div class="indicadores">${tarjetas.map(([tipo, nombre, total, detalle]) => `
        <article class="tarjeta indicador indicador-${tipo}">
            <span class="indicador-icono">${icono(tipo, 22)}</span>
            <div class="indicador-datos">
                <h2>${nombre}</h2>
                <strong>${dinero(total, moneda)}</strong>
                ${detalle ? `<p>${detalle}</p>` : ""}
            </div>
        </article>`).join("")}</div>`;
}
