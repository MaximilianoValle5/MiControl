package com.micontrol;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static com.micontrol.enums.TipoMovimiento.EGRESO;
import static com.micontrol.enums.TipoMovimiento.INGRESO;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EstadisticaTest extends ApiPrueba {
    @Test
    void calculaResumenSerieYCategoriasConLosMovimientosVigentes() throws Exception {
        MockHttpSession sesion = registrarEIniciar(CORREO, "500.00");
        long ventas = idCatalogo(sesion, CATEGORIAS, "Ventas");
        long alquiler = idCatalogo(sesion, CATEGORIAS, "Alquiler");
        long mercaderia = idCatalogo(sesion, CATEGORIAS, "Mercaderia");
        long efectivo = idCatalogo(sesion, MEDIOS_PAGO, "Efectivo");
        crearMovimiento(sesion, movimiento(INGRESO, "150", "2026-03-31", ventas, efectivo, "Marzo"));
        crearMovimiento(sesion, movimiento(INGRESO, "300", "2026-04-01", ventas, efectivo, "Abril"));
        crearMovimiento(sesion, movimiento(INGRESO, "100", "2026-04-30", ventas, efectivo, "Cierre abril"));
        crearMovimiento(sesion, movimiento(INGRESO, "70", "2026-05-01", ventas, efectivo, "Mayo"));
        crearMovimiento(sesion, movimiento(EGRESO, "80", "2026-04-03", alquiler, efectivo, "Alquiler"));
        crearMovimiento(sesion, movimiento(EGRESO, "20", "2026-04-10", mercaderia, efectivo, "Mercaderia"));
        long anulado = crearMovimiento(sesion, movimiento(EGRESO, "900", "2026-04-20", alquiler, efectivo, "Anulado"));
        api.perform(conCsrf(delete(MOVIMIENTOS + "/" + anulado).session(sesion))).andExpect(status().isNoContent());

        api.perform(get("/api/dashboard/resumen").session(sesion).param("mes", "2026-04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo.ingresos").value("400.00"))
                .andExpect(jsonPath("$.periodo.egresos").value("100.00"))
                .andExpect(jsonPath("$.periodo.balancePeriodo").value("300.00"))
                .andExpect(jsonPath("$.saldoAcumuladoEstimado").value("1020.00"))
                .andExpect(jsonPath("$.recientes.length()").value(5));
        api.perform(get("/api/estadisticas/mensuales").session(sesion)
                        .param("desde", "2026-02").param("hasta", "2026-04"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].ingresos").value("0"))
                .andExpect(jsonPath("$[1].ingresos").value("150.00"))
                .andExpect(jsonPath("$[2].egresos").value("100.00"));
        api.perform(get("/api/estadisticas/categorias").session(sesion).param("mes", "2026-04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Alquiler"))
                .andExpect(jsonPath("$[0].total").value("80.00"))
                .andExpect(jsonPath("$[0].porcentaje").value(80.0));
        api.perform(get("/api/estadisticas/comparativa").session(sesion).param("mes", "2026-04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variacionIngresos").value(166.67))
                .andExpect(jsonPath("$.variacionEgresos").value(nullValue()));
    }

    @Test
    void rechazaUnRangoMensualInvertido() throws Exception {
        MockHttpSession sesion = registrarEIniciar(CORREO, "0");
        api.perform(get("/api/estadisticas/mensuales").session(sesion)
                        .param("desde", "2026-05").param("hasta", "2026-04"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.hasta").exists());
    }
}
