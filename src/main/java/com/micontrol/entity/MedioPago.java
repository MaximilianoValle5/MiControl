package com.micontrol.entity;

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

@Entity
@Table(name = "medios_pago")
public class MedioPago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "negocio_id", nullable = false, updatable = false)
    private Negocio negocio;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, updatable = false)
    private boolean predeterminado;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    protected MedioPago() {}

    public MedioPago(Negocio negocio, String nombre, boolean predeterminado) {
        this.negocio = negocio;
        this.nombre = nombre;
        this.predeterminado = predeterminado;
    }

    public void actualizar(String nombre) { this.nombre = nombre; }

    public void cambiarEstado(boolean activo) { this.activo = activo; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public boolean isPredeterminado() { return predeterminado; }
    public boolean isActivo() { return activo; }
}
