package com.micontrol.service;

import com.micontrol.dto.request.DatosNegocio;
import com.micontrol.dto.response.NegocioRespuesta;
import com.micontrol.entity.Negocio;
import com.micontrol.exception.ExcepcionNegocio;
import com.micontrol.repository.NegocioRepository;
import java.util.Currency;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NegocioService {
    private final NegocioRepository negocios;

    public NegocioService(NegocioRepository negocios) {
        this.negocios = negocios;
    }

    @Transactional(readOnly = true)
    public NegocioRespuesta consultar(Long usuarioId) {
        return NegocioRespuesta.desde(propio(usuarioId));
    }

    @Transactional
    public NegocioRespuesta actualizar(Long usuarioId, DatosNegocio datos) {
        validarMoneda(datos.moneda(), "moneda");
        Negocio negocio = propioParaActualizar(usuarioId);
        negocio.actualizar(datos.nombre().strip(), datos.descripcion(), datos.moneda(), datos.saldoInicial());
        return NegocioRespuesta.desde(negocio);
    }

    Negocio propio(Long usuarioId) {
        return negocios.findByUsuarioIdAndUsuarioActivoTrue(usuarioId).orElseThrow(this::noEncontrado);
    }

    // Serializa los cambios del negocio y evita guardar con un catalogo recien desactivado.
    Negocio propioParaActualizar(Long usuarioId) {
        return negocios.buscarParaActualizar(usuarioId).orElseThrow(this::noEncontrado);
    }

    void validarMoneda(String moneda, String campo) {
        try {
            if (Currency.getInstance(moneda).getDefaultFractionDigits() >= 0) {
                return;
            }
        } catch (IllegalArgumentException error) {
            throw ExcepcionNegocio.invalido(campo, "Ingresa una moneda válida, como ARS, USD o EUR");
        }
        throw ExcepcionNegocio.invalido(campo, "Ingresa una moneda válida, como ARS, USD o EUR");
    }

    private ExcepcionNegocio noEncontrado() {
        return ExcepcionNegocio.noEncontrado("No se encontró tu negocio");
    }
}
