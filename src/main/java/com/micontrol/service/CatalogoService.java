package com.micontrol.service;

import com.micontrol.dto.request.DatosCatalogo;
import com.micontrol.dto.response.CatalogoRespuesta;
import com.micontrol.entity.Categoria;
import com.micontrol.entity.MedioPago;
import com.micontrol.entity.Negocio;
import com.micontrol.enums.TipoMovimiento;
import com.micontrol.exception.ExcepcionNegocio;
import com.micontrol.repository.CategoriaRepository;
import com.micontrol.repository.MedioPagoRepository;
import com.micontrol.repository.MovimientoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogoService {
    private final NegocioService negocios;
    private final CategoriaRepository categorias;
    private final MedioPagoRepository mediosPago;
    private final MovimientoRepository movimientos;

    public CatalogoService(NegocioService negocios, CategoriaRepository categorias,
                           MedioPagoRepository mediosPago, MovimientoRepository movimientos) {
        this.negocios = negocios;
        this.categorias = categorias;
        this.mediosPago = mediosPago;
        this.movimientos = movimientos;
    }

    @Transactional(readOnly = true)
    public List<CatalogoRespuesta.Categoria> listarCategorias(Long usuarioId) {
        Long negocioId = negocios.propio(usuarioId).getId();
        return categorias.findByNegocioIdOrderByTipoAscNombreAsc(negocioId).stream()
                .map(CatalogoRespuesta.Categoria::desde).toList();
    }

    @Transactional
    public CatalogoRespuesta.Categoria crearCategoria(Long usuarioId, DatosCatalogo.Categoria datos) {
        Negocio negocio = negocios.propioParaActualizar(usuarioId);
        String nombre = datos.nombre().strip();
        validarNombreCategoria(negocio.getId(), null, nombre, datos.tipo());
        return CatalogoRespuesta.Categoria.desde(categorias.save(new Categoria(negocio, nombre, datos.tipo(), false)));
    }

    @Transactional
    public CatalogoRespuesta.Categoria editarCategoria(Long usuarioId, Long id, DatosCatalogo.Categoria datos) {
        Long negocioId = negocios.propioParaActualizar(usuarioId).getId();
        Categoria categoria = buscarCategoria(negocioId, id);
        String nombre = datos.nombre().strip();
        validarNombreCategoria(negocioId, id, nombre, datos.tipo());
        if (categoria.getTipo() != datos.tipo() && movimientos.existsByNegocioIdAndCategoriaId(negocioId, id)) {
            throw ExcepcionNegocio.conflicto("tipo", "Una categoría con movimientos conserva su tipo original");
        }
        categoria.actualizar(nombre, datos.tipo());
        return CatalogoRespuesta.Categoria.desde(categoria);
    }

    @Transactional
    public CatalogoRespuesta.Categoria estadoCategoria(Long usuarioId, Long id, boolean activa) {
        Long negocioId = negocios.propioParaActualizar(usuarioId).getId();
        Categoria categoria = buscarCategoria(negocioId, id);
        categoria.cambiarEstado(activa);
        return CatalogoRespuesta.Categoria.desde(categoria);
    }

    @Transactional(readOnly = true)
    public List<CatalogoRespuesta.MedioPago> listarMedios(Long usuarioId) {
        Long negocioId = negocios.propio(usuarioId).getId();
        return mediosPago.findByNegocioIdOrderByNombreAsc(negocioId).stream()
                .map(CatalogoRespuesta.MedioPago::desde).toList();
    }

    @Transactional
    public CatalogoRespuesta.MedioPago crearMedio(Long usuarioId, DatosCatalogo.MedioPago datos) {
        Negocio negocio = negocios.propioParaActualizar(usuarioId);
        String nombre = datos.nombre().strip();
        validarNombreMedio(negocio.getId(), null, nombre);
        return CatalogoRespuesta.MedioPago.desde(mediosPago.save(new MedioPago(negocio, nombre, false)));
    }

    @Transactional
    public CatalogoRespuesta.MedioPago editarMedio(Long usuarioId, Long id, DatosCatalogo.MedioPago datos) {
        Long negocioId = negocios.propioParaActualizar(usuarioId).getId();
        MedioPago medio = buscarMedio(negocioId, id);
        String nombre = datos.nombre().strip();
        validarNombreMedio(negocioId, id, nombre);
        medio.actualizar(nombre);
        return CatalogoRespuesta.MedioPago.desde(medio);
    }

    @Transactional
    public CatalogoRespuesta.MedioPago estadoMedio(Long usuarioId, Long id, boolean activo) {
        Long negocioId = negocios.propioParaActualizar(usuarioId).getId();
        MedioPago medio = buscarMedio(negocioId, id);
        medio.cambiarEstado(activo);
        return CatalogoRespuesta.MedioPago.desde(medio);
    }

    Categoria buscarCategoria(Long negocioId, Long id) {
        return categorias.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> ExcepcionNegocio.noEncontrado("No se encontró la categoría"));
    }

    MedioPago buscarMedio(Long negocioId, Long id) {
        return mediosPago.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> ExcepcionNegocio.noEncontrado("No se encontró el medio de pago"));
    }

    private void validarNombreCategoria(Long negocioId, Long id, String nombre, TipoMovimiento tipo) {
        boolean existe = categorias.findByNegocioIdAndNombreIgnoreCaseAndTipo(negocioId, nombre, tipo)
                .filter(categoria -> !categoria.getId().equals(id)).isPresent();
        if (existe) {
            throw ExcepcionNegocio.conflicto("nombre", "Ya hay una categoría con ese nombre y tipo");
        }
    }

    private void validarNombreMedio(Long negocioId, Long id, String nombre) {
        boolean existe = mediosPago.findByNegocioIdAndNombreIgnoreCase(negocioId, nombre)
                .filter(medio -> !medio.getId().equals(id)).isPresent();
        if (existe) {
            throw ExcepcionNegocio.conflicto("nombre", "Ya hay un medio de pago con ese nombre");
        }
    }
}
