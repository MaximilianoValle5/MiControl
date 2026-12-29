package com.micontrol;

import com.micontrol.dto.request.DatosCuenta;
import com.micontrol.dto.request.DatosNegocio;
import com.micontrol.repository.UsuarioRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CuentaTest extends ApiPrueba {
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder codificador;

    @Test
    void registroCreaNegocioYCatalogosYGuardaLaClaveConBCrypt() throws Exception {
        MockHttpSession sesion = registrarEIniciar(" Titular@Example.Test ", "500.00");
        String hash = usuarios.findByEmail(CORREO).orElseThrow().getPasswordHash();
        assertThat(hash).startsWith("$2").isNotEqualTo(CLAVE);
        assertThat(codificador.matches(CLAVE, hash)).isTrue();

        api.perform(get("/api/auth/yo").session(sesion))
                .andExpect(jsonPath("$.email").value(CORREO))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        api.perform(get("/api/negocio").session(sesion))
                .andExpect(jsonPath("$.moneda").value("ARS"))
                .andExpect(jsonPath("$.saldoInicial").value(500.0));
        api.perform(get(CATEGORIAS).session(sesion)).andExpect(jsonPath("$.length()").value(10));
        api.perform(get(MEDIOS_PAGO).session(sesion)).andExpect(jsonPath("$.length()").value(5));

        api.perform(conJson(post("/api/auth/registro"), datosRegistro(CORREO, "0")))
                .andExpect(status().isConflict());
    }

    @Test
    void requiereSesionYCsrfYCierraLaSesion() throws Exception {
        api.perform(get("/api/auth/yo").servletPath("/api/auth/yo"))
                .andExpect(status().isUnauthorized());
        api.perform(post("/api/auth/registro"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("CSRF_INVALIDO"));

        MockHttpSession sesion = registrarEIniciar(CORREO, "0");
        api.perform(conCsrf(post("/api/auth/logout").session(sesion)))
                .andExpect(status().isNoContent());
        assertThat(sesion.isInvalid()).isTrue();
    }

    @Test
    void permiteActualizarPerfilNegocioYContrasena() throws Exception {
        MockHttpSession sesion = registrarEIniciar(CORREO, "0");
        String correoNuevo = "nuevo@example.test";
        String claveNueva = "OtraClaveSoloParaPruebas";

        api.perform(conJson(put("/api/usuarios/perfil").session(sesion),
                new DatosCuenta.Perfil("Nuevo nombre", " Nuevo@Example.Test ")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(correoNuevo));
        api.perform(conJson(put("/api/negocio").session(sesion),
                new DatosNegocio("Nuevo negocio", "Descripcion", "USD", new BigDecimal("20.50"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.moneda").value("USD"));
        api.perform(conJson(put("/api/usuarios/contrasena").session(sesion),
                new DatosCuenta.Contrasena("Clave incorrecta", claveNueva)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.actual").exists());
        api.perform(conJson(put("/api/usuarios/contrasena").session(sesion),
                new DatosCuenta.Contrasena(CLAVE, claveNueva)))
                .andExpect(status().isNoContent());
        api.perform(solicitudLogin(correoNuevo, CLAVE)).andExpect(status().isUnauthorized());
        api.perform(solicitudLogin(correoNuevo, claveNueva)).andExpect(status().isNoContent());
    }
}
