package com.micontrol.service;

import com.micontrol.dto.request.DatosCuenta;
import com.micontrol.dto.request.DatosNegocio;
import com.micontrol.dto.response.UsuarioRespuesta;
import com.micontrol.entity.Categoria;
import com.micontrol.entity.MedioPago;
import com.micontrol.entity.Negocio;
import com.micontrol.entity.Usuario;
import com.micontrol.enums.TipoMovimiento;
import com.micontrol.exception.ExcepcionNegocio;
import com.micontrol.repository.CategoriaRepository;
import com.micontrol.repository.MedioPagoRepository;
import com.micontrol.repository.NegocioRepository;
import com.micontrol.repository.UsuarioRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {
    private final UsuarioRepository usuarios;
    private final NegocioRepository negocios;
    private final CategoriaRepository categorias;
    private final MedioPagoRepository mediosPago;
    private final UsuarioService usuarioService;
    private final NegocioService negocioService;

    public RegistroService(UsuarioRepository usuarios, NegocioRepository negocios, CategoriaRepository categorias,
                           MedioPagoRepository mediosPago, UsuarioService usuarioService, NegocioService negocioService) {
        this.usuarios = usuarios;
        this.negocios = negocios;
        this.categorias = categorias;
        this.mediosPago = mediosPago;
        this.usuarioService = usuarioService;
        this.negocioService = negocioService;
    }

    @Transactional
    public UsuarioRespuesta registrar(DatosCuenta.Registro datos) {
        DatosNegocio datosNegocio = datos.negocio();
        negocioService.validarMoneda(datosNegocio.moneda(), "negocio.moneda");
        usuarioService.validarCorreoDisponible(datos.perfil().email(), "perfil.email");
        String hash = usuarioService.codificarContrasena(datos.contrasena(), "contrasena");
        Usuario usuario = new Usuario(datos.perfil().nombre().strip(), datos.perfil().email(), hash);
        try {
            usuarios.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException error) {
            throw ExcepcionNegocio.conflicto("perfil.email", "Ese correo ya está registrado");
        }
        Negocio negocio = negocios.save(new Negocio(usuario, datosNegocio.nombre().strip(),
                datosNegocio.descripcion(), datosNegocio.moneda(), datosNegocio.saldoInicial()));
        crearPredeterminados(negocio);
        return UsuarioRespuesta.desde(usuario);
    }

    private void crearPredeterminados(Negocio negocio) {
        List.of("Ventas", "Servicios", "Otros ingresos").forEach(nombre ->
                categorias.save(new Categoria(negocio, nombre, TipoMovimiento.INGRESO, true)));
        List.of("Mercaderia", "Alquiler", "Servicios", "Transporte", "Impuestos", "Sueldos", "Otros gastos")
                .forEach(nombre -> categorias.save(new Categoria(negocio, nombre, TipoMovimiento.EGRESO, true)));
        List.of("Efectivo", "Transferencia", "Tarjeta de debito", "Tarjeta de credito", "Billetera virtual")
                .forEach(nombre -> mediosPago.save(new MedioPago(negocio, nombre, true)));
    }
}
