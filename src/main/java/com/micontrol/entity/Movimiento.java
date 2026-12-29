package com.micontrol.entity;

import com.micontrol.enums.TipoMovimiento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "movimientos")
public class Movimiento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "negocio_id", nullable = false, updatable = false)
    private Negocio negocio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medio_pago_id", nullable = false)
    private MedioPago medioPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal importe;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = 300)
    private String descripcion;

    @Column(nullable = false)
    private boolean anulado;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaActualizacion;

    protected Movimiento() {}

    public Movimiento(Negocio negocio, TipoMovimiento tipo, BigDecimal importe, LocalDate fecha,
                      Categoria categoria, MedioPago medioPago, String descripcion) {
        this.negocio = negocio;
        asignarDatos(tipo, importe, fecha, categoria, medioPago, descripcion);
    }

    public void actualizar(TipoMovimiento tipo, BigDecimal importe, LocalDate fecha,
                           Categoria categoria, MedioPago medioPago, String descripcion) {
        asignarDatos(tipo, importe, fecha, categoria, medioPago, descripcion);
        this.fechaActualizacion = LocalDateTime.now();
    }

    private void asignarDatos(TipoMovimiento tipo, BigDecimal importe, LocalDate fecha,
                              Categoria categoria, MedioPago medioPago, String descripcion) {
        this.tipo = tipo;
        this.importe = importe;
        this.fecha = fecha;
        this.categoria = categoria;
        this.medioPago = medioPago;
        this.descripcion = descripcion;
    }

    public void anular() {
        anulado = true;
        fechaActualizacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public MedioPago getMedioPago() { return medioPago; }
    public TipoMovimiento getTipo() { return tipo; }
    public BigDecimal getImporte() { return importe; }
    public LocalDate getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public boolean isAnulado() { return anulado; }
}
