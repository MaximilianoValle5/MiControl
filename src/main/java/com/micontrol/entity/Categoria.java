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

@Entity
@Table(name = "categorias")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "negocio_id", nullable = false, updatable = false)
    private Negocio negocio;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo;

    @Column(nullable = false, updatable = false)
    private boolean predeterminada;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    protected Categoria() {}

    public Categoria(Negocio negocio, String nombre, TipoMovimiento tipo, boolean predeterminada) {
        this.negocio = negocio;
        this.nombre = nombre;
        this.tipo = tipo;
        this.predeterminada = predeterminada;
    }

    public void actualizar(String nombre, TipoMovimiento tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public void cambiarEstado(boolean activa) { this.activa = activa; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public TipoMovimiento getTipo() { return tipo; }
    public boolean isPredeterminada() { return predeterminada; }
    public boolean isActiva() { return activa; }
}
