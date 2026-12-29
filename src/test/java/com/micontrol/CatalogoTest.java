package com.micontrol;

import com.micontrol.dto.request.DatosCatalogo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpSession;

import static com.micontrol.enums.TipoMovimiento.EGRESO;
import static com.micontrol.enums.TipoMovimiento.INGRESO;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogoTest extends ApiPrueba {
    @ParameterizedTest
    @CsvSource({"/api/categorias, activa", "/api/medios-pago, activo"})
    void permiteCrearEditarYDesactivarElementos(String ruta, String campoEstado) throws Exception {
        MockHttpSession sesion = registrarEIniciar(CORREO, "0");
        boolean categoria = ruta.equals(CATEGORIAS);
        Object alta = categoria ? new DatosCatalogo.Categoria("Elemento", INGRESO)
                : new DatosCatalogo.MedioPago("Elemento");
        Object edicion = categoria ? new DatosCatalogo.Categoria("Elemento editado", INGRESO)
                : new DatosCatalogo.MedioPago("Elemento editado");
        long id = cuerpo(api.perform(conJson(post(ruta).session(sesion), alta))
                .andExpect(status().isCreated()).andReturn()).path("id").asLong();
        String recurso = ruta + "/" + id;

        api.perform(conJson(post(ruta).session(sesion), alta)).andExpect(status().isConflict());
        api.perform(conJson(put(recurso).session(sesion), edicion))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Elemento editado"));
        api.perform(conJson(patch(recurso + "/estado").session(sesion), new DatosCatalogo.Estado(false)))
                .andExpect(jsonPath("$." + campoEstado).value(false));
        api.perform(conJson(patch(recurso + "/estado").session(sesion), new DatosCatalogo.Estado(true)))
                .andExpect(jsonPath("$." + campoEstado).value(true));
    }

    @Test
    void losCatalogosInactivosConservanElHistorialPeroImpidenNuevosMovimientos() throws Exception {
        MockHttpSession sesion = registrarEIniciar(CORREO, "0");
        long ventas = idCatalogo(sesion, CATEGORIAS, "Ventas");
        long efectivo = idCatalogo(sesion, MEDIOS_PAGO, "Efectivo");
        var datos = movimiento(INGRESO, "100", "2026-04-15", ventas, efectivo, "Venta");
        long id = crearMovimiento(sesion, datos);

        api.perform(conJson(put(CATEGORIAS + "/" + ventas).session(sesion),
                new DatosCatalogo.Categoria("Ventas", EGRESO))).andExpect(status().isConflict());
        api.perform(conJson(patch(CATEGORIAS + "/" + ventas + "/estado").session(sesion),
                new DatosCatalogo.Estado(false))).andExpect(status().isOk());
        api.perform(conJson(post(MOVIMIENTOS).session(sesion), datos))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.categoriaId").exists());

        long otrosIngresos = idCatalogo(sesion, CATEGORIAS, "Otros ingresos");
        api.perform(conJson(patch(MEDIOS_PAGO + "/" + efectivo + "/estado").session(sesion),
                new DatosCatalogo.Estado(false))).andExpect(status().isOk());
        api.perform(conJson(post(MOVIMIENTOS).session(sesion),
                movimiento(INGRESO, "20", "2026-04-15", otrosIngresos, efectivo, "Otro ingreso")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.medioPagoId").exists());
        api.perform(get(MOVIMIENTOS + "/" + id).session(sesion))
                .andExpect(status().isOk()).andExpect(jsonPath("$.categoria").value("Ventas"));
    }
}
