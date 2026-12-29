package com.micontrol;

import com.micontrol.dto.request.DatosMovimiento;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static com.micontrol.enums.TipoMovimiento.EGRESO;
import static com.micontrol.enums.TipoMovimiento.INGRESO;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MovimientoTest extends ApiPrueba {
    @Test
    void registraEditaFiltraYAnulaMovimientos() throws Exception {
        MockHttpSession sesion = registrarEIniciar(CORREO, "0");
        long ventas = idCatalogo(sesion, CATEGORIAS, "Ventas");
        long alquiler = idCatalogo(sesion, CATEGORIAS, "Alquiler");
        long efectivo = idCatalogo(sesion, MEDIOS_PAGO, "Efectivo");
        long id = crearMovimiento(sesion, movimiento(INGRESO, "100", "2026-04-15", ventas, efectivo, "Venta"));
        crearMovimiento(sesion, movimiento(EGRESO, "15.25", "2026-04-30", alquiler, efectivo, "Alquiler"));
        String detalle = MOVIMIENTOS + "/" + id;
        DatosMovimiento editado = movimiento(INGRESO, "125.50", "2026-04-16", ventas, efectivo, "Venta mostrador");

        api.perform(conJson(put(detalle).session(sesion), editado)).andExpect(status().isOk());
        api.perform(get(detalle).session(sesion)).andExpect(jsonPath("$.importe").value(125.50));
        api.perform(get(MOVIMIENTOS).session(sesion).param("tamanio", "1"))
                .andExpect(jsonPath("$.totalPaginas").value(2))
                .andExpect(jsonPath("$.movimientos[0].tipo").value("EGRESO"));
        api.perform(get(MOVIMIENTOS).session(sesion)
                        .param("desde", "2026-04-16").param("hasta", "2026-04-30").param("tipo", "INGRESO")
                        .param("categoriaId", String.valueOf(ventas)).param("medioPagoId", String.valueOf(efectivo))
                        .param("descripcion", "MOSTRADOR"))
                .andExpect(jsonPath("$.totalMovimientos").value(1))
                .andExpect(jsonPath("$.movimientos[0].descripcion").value("Venta mostrador"));

        api.perform(conCsrf(delete(detalle).session(sesion))).andExpect(status().isNoContent());
        api.perform(get(detalle).session(sesion)).andExpect(jsonPath("$.anulado").value(true));
        api.perform(get(MOVIMIENTOS).session(sesion)).andExpect(jsonPath("$.totalMovimientos").value(1));
        api.perform(conJson(put(detalle).session(sesion), editado)).andExpect(status().isConflict());
    }

    @Test
    void protegeLosMovimientosYCatalogosDeOtrosNegocios() throws Exception {
        MockHttpSession titular = registrarEIniciar(CORREO, "0");
        MockHttpSession tercero = registrarEIniciar("tercero@example.test", "0");
        long ventas = idCatalogo(titular, CATEGORIAS, "Ventas");
        long efectivo = idCatalogo(titular, MEDIOS_PAGO, "Efectivo");
        long ventasTercero = idCatalogo(tercero, CATEGORIAS, "Ventas");
        long efectivoTercero = idCatalogo(tercero, MEDIOS_PAGO, "Efectivo");
        DatosMovimiento original = movimiento(INGRESO, "100", "2026-04-15", ventas, efectivo, "Venta");
        String detalle = MOVIMIENTOS + "/" + crearMovimiento(titular, original);

        api.perform(get(MOVIMIENTOS).session(tercero)).andExpect(jsonPath("$.totalMovimientos").value(0));
        api.perform(get(detalle).session(tercero)).andExpect(status().isNotFound());
        api.perform(conJson(put(detalle).session(tercero), original)).andExpect(status().isNotFound());
        api.perform(conCsrf(delete(detalle).session(tercero))).andExpect(status().isNotFound());
        api.perform(conJson(post(MOVIMIENTOS).session(tercero),
                movimiento(INGRESO, "100", "2026-04-15", ventas, efectivoTercero, "Categoria ajena")))
                .andExpect(status().isNotFound());
        api.perform(conJson(post(MOVIMIENTOS).session(tercero),
                movimiento(INGRESO, "100", "2026-04-15", ventasTercero, efectivo, "Medio ajeno")))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaImportesInvalidosYCategoriasDeOtroTipo() throws Exception {
        MockHttpSession sesion = registrarEIniciar(CORREO, "0");
        long ventas = idCatalogo(sesion, CATEGORIAS, "Ventas");
        long efectivo = idCatalogo(sesion, MEDIOS_PAGO, "Efectivo");

        for (String importe : new String[]{"0", "-10", "1.125"}) {
            api.perform(conJson(post(MOVIMIENTOS).session(sesion),
                    movimiento(INGRESO, importe, "2026-04-15", ventas, efectivo, "Venta")))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.importe").exists());
        }
        api.perform(conJson(post(MOVIMIENTOS).session(sesion),
                movimiento(EGRESO, "20", "2026-04-15", ventas, efectivo, "Categoria incompatible")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.categoriaId").exists());
    }
}
