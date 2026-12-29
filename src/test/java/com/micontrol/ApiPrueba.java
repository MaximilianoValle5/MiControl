package com.micontrol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.micontrol.dto.request.DatosCuenta;
import com.micontrol.dto.request.DatosMovimiento;
import com.micontrol.dto.request.DatosNegocio;
import com.micontrol.enums.TipoMovimiento;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ApiPrueba.BaseDePrueba.class)
@Transactional
abstract class ApiPrueba {
    static final String CORREO = "titular@example.test";
    static final String CLAVE = "ClaveSoloParaPruebas";
    static final String MOVIMIENTOS = "/api/movimientos";
    static final String CATEGORIAS = "/api/categorias";
    static final String MEDIOS_PAGO = "/api/medios-pago";

    @Autowired MockMvc api;
    @Autowired ObjectMapper json;

    DatosCuenta.Registro datosRegistro(String correo, String saldoInicial) {
        return new DatosCuenta.Registro(new DatosCuenta.Perfil("Cuenta de prueba", correo), CLAVE,
                new DatosNegocio("Negocio de prueba", null, "ARS", new BigDecimal(saldoInicial)));
    }

    MockHttpSession registrarEIniciar(String correo, String saldoInicial) throws Exception {
        api.perform(conJson(post("/api/auth/registro"), datosRegistro(correo, saldoInicial)))
                .andExpect(status().isCreated());
        return (MockHttpSession) api.perform(solicitudLogin(correo, CLAVE))
                .andExpect(status().isNoContent()).andReturn().getRequest().getSession(false);
    }

    MockHttpServletRequestBuilder solicitudLogin(String correo, String clave) throws Exception {
        return conCsrf(post("/api/auth/login")).contentType(APPLICATION_FORM_URLENCODED)
                .param("email", correo).param("contrasena", clave);
    }

    MockHttpServletRequestBuilder conJson(MockHttpServletRequestBuilder solicitud, Object datos) throws Exception {
        return conCsrf(solicitud).contentType(APPLICATION_JSON).content(json.writeValueAsBytes(datos));
    }

    MockHttpServletRequestBuilder conCsrf(MockHttpServletRequestBuilder solicitud) throws Exception {
        MvcResult respuesta = api.perform(get("/api/auth/csrf"))
                .andExpect(status().isNoContent()).andExpect(cookie().exists("XSRF-TOKEN")).andReturn();
        Cookie token = respuesta.getResponse().getCookie("XSRF-TOKEN");
        return solicitud.cookie(token).header("X-XSRF-TOKEN", token.getValue());
    }

    long idCatalogo(MockHttpSession sesion, String ruta, String nombre) throws Exception {
        JsonNode elementos = cuerpo(api.perform(get(ruta).session(sesion))
                .andExpect(status().isOk()).andReturn());
        for (JsonNode elemento : elementos) {
            if (nombre.equals(elemento.path("nombre").asText())) {
                return elemento.path("id").asLong();
            }
        }
        throw new AssertionError("No se encontró en el catálogo: " + nombre);
    }

    DatosMovimiento movimiento(TipoMovimiento tipo, String importe, String fecha, long categoria,
                               long medio, String descripcion) {
        return new DatosMovimiento(tipo, new BigDecimal(importe), LocalDate.parse(fecha), categoria, medio, descripcion);
    }

    long crearMovimiento(MockHttpSession sesion, DatosMovimiento datos) throws Exception {
        return cuerpo(api.perform(conJson(post(MOVIMIENTOS).session(sesion), datos))
                .andExpect(status().isCreated()).andReturn()).path("id").asLong();
    }

    JsonNode cuerpo(MvcResult respuesta) throws IOException {
        return json.readTree(respuesta.getResponse().getContentAsByteArray());
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class BaseDePrueba {
        // Spring usa el PostgreSQL temporal y cierra el proceso al cerrar el contexto.
        @Bean(destroyMethod = "close")
        EmbeddedPostgres postgresDePrueba() throws IOException {
            return EmbeddedPostgres.start();
        }

        @Bean
        DataSource baseDeDatosDePrueba(EmbeddedPostgres postgresDePrueba) {
            return postgresDePrueba.getPostgresDatabase();
        }
    }
}
