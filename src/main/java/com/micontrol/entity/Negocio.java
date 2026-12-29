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
import jakarta.persistence.OneToOne;
import java.math.BigDecimal;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "negocios")
public class Negocio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true, updatable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 250)
    private String descripcion;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 3)
    private String moneda;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoInicial;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaActualizacion;

    protected Negocio() {}

    public Negocio(Usuario usuario, String nombre, String descripcion, String moneda, BigDecimal saldoInicial) {
        this.usuario = usuario;
        asignarDatos(nombre, descripcion, moneda, saldoInicial);
    }

    public void actualizar(String nombre, String descripcion, String moneda, BigDecimal saldoInicial) {
        asignarDatos(nombre, descripcion, moneda, saldoInicial);
        this.fechaActualizacion = LocalDateTime.now();
    }

    private void asignarDatos(String nombre, String descripcion, String moneda, BigDecimal saldoInicial) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.moneda = moneda;
        this.saldoInicial = saldoInicial;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getMoneda() { return moneda; }
    public BigDecimal getSaldoInicial() { return saldoInicial; }
}
