package com.micontrol.service;

import com.micontrol.dto.request.DatosMovimiento;
import com.micontrol.dto.request.FiltrosMovimiento;
import com.micontrol.dto.response.MovimientoRespuesta;
import com.micontrol.entity.Categoria;
import com.micontrol.entity.MedioPago;
import com.micontrol.entity.Movimiento;
import com.micontrol.entity.Negocio;
import com.micontrol.exception.ExcepcionNegocio;
import com.micontrol.repository.MovimientoRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimientoService {
    private final MovimientoRepository movimientos;
    private final NegocioService negocios;
    private final CatalogoService catalogos;

    public MovimientoService(MovimientoRepository movimientos, NegocioService negocios, CatalogoService catalogos) {
        this.movimientos = movimientos;
        this.negocios = negocios;
        this.catalogos = catalogos;
    }

    @Transactional(readOnly = true)
    public MovimientoRespuesta.Pagina listar(Long usuarioId, FiltrosMovimiento filtros) {
        validarFecha(filtros.desde(), "desde");
        validarFecha(filtros.hasta(), "hasta");
        if (filtros.desde() != null && filtros.hasta() != null && filtros.desde().isAfter(filtros.hasta())) {
            throw ExcepcionNegocio.invalido("hasta", "La fecha hasta debe ser igual o posterior a la fecha desde");
        }
        Long negocioId = negocios.propio(usuarioId).getId();
        PageRequest paginacion = PageRequest.of(filtros.pagina(), filtros.tamanio(),
                Sort.by(Sort.Direction.DESC, "fecha", "id"));
        Page<MovimientoRespuesta> pagina = movimientos.findAll(filtrar(negocioId, filtros), paginacion)
                .map(MovimientoRespuesta::desde);
        return new MovimientoRespuesta.Pagina(pagina.getContent(), pagina.getNumber(), pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages());
    }

    @Transactional(readOnly = true)
    public MovimientoRespuesta consultar(Long usuarioId, Long id) {
        return MovimientoRespuesta.desde(buscar(negocios.propio(usuarioId).getId(), id));
    }

    @Transactional
    public MovimientoRespuesta crear(Long usuarioId, DatosMovimiento datos) {
        validarFecha(datos.fecha(), "fecha");
        Negocio negocio = negocios.propioParaActualizar(usuarioId);
        Categoria categoria = categoriaValida(negocio.getId(), datos);
        MedioPago medio = medioValido(negocio.getId(), datos);
        Movimiento movimiento = new Movimiento(negocio, datos.tipo(), datos.importe(), datos.fecha(),
                categoria, medio, datos.descripcion());
        return MovimientoRespuesta.desde(movimientos.save(movimiento));
    }

    @Transactional
    public MovimientoRespuesta editar(Long usuarioId, Long id, DatosMovimiento datos) {
        validarFecha(datos.fecha(), "fecha");
        Long negocioId = negocios.propioParaActualizar(usuarioId).getId();
        Movimiento movimiento = buscar(negocioId, id);
        if (movimiento.isAnulado()) {
            throw ExcepcionNegocio.conflicto(null, "El movimiento ya fue anulado");
        }
        Categoria categoria = categoriaValida(negocioId, datos);
        MedioPago medio = medioValido(negocioId, datos);
        movimiento.actualizar(datos.tipo(), datos.importe(), datos.fecha(), categoria, medio, datos.descripcion());
        return MovimientoRespuesta.desde(movimiento);
    }

    @Transactional
    public void anular(Long usuarioId, Long id) {
        Long negocioId = negocios.propioParaActualizar(usuarioId).getId();
        Movimiento movimiento = buscar(negocioId, id);
        if (!movimiento.isAnulado()) {
            movimiento.anular();
        }
    }

    private Movimiento buscar(Long negocioId, Long id) {
        return movimientos.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> ExcepcionNegocio.noEncontrado("No se encontró el movimiento"));
    }

    private Categoria categoriaValida(Long negocioId, DatosMovimiento datos) {
        Categoria categoria = catalogos.buscarCategoria(negocioId, datos.categoriaId());
        if (!categoria.isActiva()) {
            throw ExcepcionNegocio.invalido("categoriaId", "La categoría está inactiva. Selecciona otra");
        }
        if (categoria.getTipo() != datos.tipo()) {
            throw ExcepcionNegocio.invalido("categoriaId", "La categoría debe coincidir con el tipo de movimiento");
        }
        return categoria;
    }

    private MedioPago medioValido(Long negocioId, DatosMovimiento datos) {
        MedioPago medio = catalogos.buscarMedio(negocioId, datos.medioPagoId());
        if (!medio.isActivo()) {
            throw ExcepcionNegocio.invalido("medioPagoId", "El medio de pago está inactivo. Selecciona otro");
        }
        return medio;
    }

    private void validarFecha(LocalDate fecha, String campo) {
        if (fecha != null && (fecha.getYear() < 1 || fecha.getYear() > 9999)) {
            throw ExcepcionNegocio.invalido(campo, "Ingresa una fecha válida entre los años 1 y 9999");
        }
    }

    private Specification<Movimiento> filtrar(Long negocioId, FiltrosMovimiento filtros) {
        return (raiz, consulta, criterios) -> {
            List<Predicate> condiciones = new ArrayList<>();
            condiciones.add(criterios.equal(raiz.get("negocio").get("id"), negocioId));
            condiciones.add(criterios.isFalse(raiz.get("anulado")));
            if (filtros.desde() != null) {
                condiciones.add(criterios.greaterThanOrEqualTo(raiz.get("fecha"), filtros.desde()));
            }
            if (filtros.hasta() != null) {
                condiciones.add(criterios.lessThanOrEqualTo(raiz.get("fecha"), filtros.hasta()));
            }
            if (filtros.tipo() != null) {
                condiciones.add(criterios.equal(raiz.get("tipo"), filtros.tipo()));
            }
            if (filtros.categoriaId() != null) {
                condiciones.add(criterios.equal(raiz.get("categoria").get("id"), filtros.categoriaId()));
            }
            if (filtros.medioPagoId() != null) {
                condiciones.add(criterios.equal(raiz.get("medioPago").get("id"), filtros.medioPagoId()));
            }
            if (filtros.descripcion() != null) {
                String texto = filtros.descripcion().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                condiciones.add(criterios.like(criterios.lower(raiz.get("descripcion")), "%" + texto + "%", '\\'));
            }
            return criterios.and(condiciones.toArray(Predicate[]::new));
        };
    }
}
