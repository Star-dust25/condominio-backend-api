package pe.edu.utp.condominio.api.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import pe.edu.utp.condominio.api.dominios.areascomunes.models.AreaComun;
import pe.edu.utp.condominio.api.dominios.areascomunes.repositories.AreaComunRepository;
import pe.edu.utp.condominio.api.dominios.comunicacion.enums.AlcanceComunicado;
import pe.edu.utp.condominio.api.dominios.comunicacion.enums.EstadoAsamblea;
import pe.edu.utp.condominio.api.dominios.comunicacion.models.Asamblea;
import pe.edu.utp.condominio.api.dominios.comunicacion.models.Comunicado;
import pe.edu.utp.condominio.api.dominios.comunicacion.models.OpcionVotacion;
import pe.edu.utp.condominio.api.dominios.comunicacion.repositories.AsambleaRepository;
import pe.edu.utp.condominio.api.dominios.comunicacion.repositories.ComunicadoRepository;
import pe.edu.utp.condominio.api.dominios.condominio.models.Condominio;
import pe.edu.utp.condominio.api.dominios.condominio.models.Conserje;
import pe.edu.utp.condominio.api.dominios.condominio.repositories.CondominioRepository;
import pe.edu.utp.condominio.api.dominios.condominio.repositories.ConserjeRepository;
import pe.edu.utp.condominio.api.dominios.finanzas.enums.EstadoPago;
import pe.edu.utp.condominio.api.dominios.finanzas.enums.MetodoDistribucion;
import pe.edu.utp.condominio.api.dominios.finanzas.enums.TipoGasto;
import pe.edu.utp.condominio.api.dominios.finanzas.models.DetalleGastoUnidad;
import pe.edu.utp.condominio.api.dominios.finanzas.models.EstadoCuenta;
import pe.edu.utp.condominio.api.dominios.finanzas.models.Gasto;
import pe.edu.utp.condominio.api.dominios.finanzas.models.Pago;
import pe.edu.utp.condominio.api.dominios.finanzas.repositories.DetalleGastoUnidadRepository;
import pe.edu.utp.condominio.api.dominios.finanzas.repositories.EstadoCuentaRepository;
import pe.edu.utp.condominio.api.dominios.finanzas.repositories.GastoRepository;
import pe.edu.utp.condominio.api.dominios.finanzas.repositories.PagoRepository;
import pe.edu.utp.condominio.api.dominios.incidencias.enums.CausaIncidencia;
import pe.edu.utp.condominio.api.dominios.incidencias.enums.EstadoIncidencia;
import pe.edu.utp.condominio.api.dominios.incidencias.enums.GravedadIncidencia;
import pe.edu.utp.condominio.api.dominios.incidencias.models.IncidenciaAreaComun;
import pe.edu.utp.condominio.api.dominios.incidencias.models.IncidenciaUnidad;
import pe.edu.utp.condominio.api.dominios.incidencias.repositories.IncidenciaRepository;
import pe.edu.utp.condominio.api.dominios.seguridad.enums.NombreRol;
import pe.edu.utp.condominio.api.dominios.seguridad.enums.TipoDocumento;
import pe.edu.utp.condominio.api.dominios.seguridad.models.Rol;
import pe.edu.utp.condominio.api.dominios.seguridad.models.Usuario;
import pe.edu.utp.condominio.api.dominios.seguridad.repositories.RolRepository;
import pe.edu.utp.condominio.api.dominios.seguridad.repositories.UsuarioRepository;
import pe.edu.utp.condominio.api.dominios.unidades.models.Propietario;
import pe.edu.utp.condominio.api.dominios.unidades.models.Residente;
import pe.edu.utp.condominio.api.dominios.unidades.models.Unidad;
import pe.edu.utp.condominio.api.dominios.unidades.repositories.UnidadRepository;

@Component
@ConditionalOnProperty(name = "app.seed.demo", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final TransactionTemplate transactionTemplate;
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final CondominioRepository condominioRepository;
    private final ConserjeRepository conserjeRepository;
    private final UnidadRepository unidadRepository;
    private final AreaComunRepository areaComunRepository;
    private final GastoRepository gastoRepository;
    private final DetalleGastoUnidadRepository detalleGastoUnidadRepository;
    private final EstadoCuentaRepository estadoCuentaRepository;
    private final PagoRepository pagoRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final ComunicadoRepository comunicadoRepository;
    private final AsambleaRepository asambleaRepository;

    public DemoDataSeeder(
            TransactionTemplate transactionTemplate,
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            CondominioRepository condominioRepository,
            ConserjeRepository conserjeRepository,
            UnidadRepository unidadRepository,
            AreaComunRepository areaComunRepository,
            GastoRepository gastoRepository,
            DetalleGastoUnidadRepository detalleGastoUnidadRepository,
            EstadoCuentaRepository estadoCuentaRepository,
            PagoRepository pagoRepository,
            IncidenciaRepository incidenciaRepository,
            ComunicadoRepository comunicadoRepository,
            AsambleaRepository asambleaRepository) {
        this.transactionTemplate = transactionTemplate;
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.condominioRepository = condominioRepository;
        this.conserjeRepository = conserjeRepository;
        this.unidadRepository = unidadRepository;
        this.areaComunRepository = areaComunRepository;
        this.gastoRepository = gastoRepository;
        this.detalleGastoUnidadRepository = detalleGastoUnidadRepository;
        this.estadoCuentaRepository = estadoCuentaRepository;
        this.pagoRepository = pagoRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.comunicadoRepository = comunicadoRepository;
        this.asambleaRepository = asambleaRepository;
    }

    @Override
    public void run(String... args) {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                if (usuarioRepository.count() > 0 || condominioRepository.count() > 0) {
                    log.info("DemoDataSeeder omitido: la base de datos ya contiene registros.");
                    return;
                }
                sembrarDatosDemo();
                log.info("DemoDataSeeder ejecutado correctamente.");
            });
        } catch (Exception ex) {
            log.error("Error durante la siembra inicial DemoDataSeeder; el arranque continuará.", ex);
        }
    }

    private void sembrarDatosDemo() {
        // 1. Roles base
        Rol rolAdmin = obtenerOCrearRol(NombreRol.ADMINISTRADOR);
        obtenerOCrearRol(NombreRol.PROPIETARIO);
        Rol rolResidente = obtenerOCrearRol(NombreRol.RESIDENTE);
        Rol rolConserjeria = obtenerOCrearRol(NombreRol.CONSERJERIA);

        // 2. Condominio (2 torres, 5 pisos por torre)
        Condominio condominio = new Condominio();
        condominio.setNombre("Residencial Aypate");
        condominio.setTorres(2);
        condominio.setPisosPorTorre(5);
        condominio = condominioRepository.save(condominio);

        // 3. 4 Unidades con propietarios y residentes (DNI 40000002 coincide con residente@aypatecond.demo)
        Unidad u1 = crearUnidadConOcupantes(
                condominio, "101", "Torre A", 1, 85.0,
                "María López", "40000002", "residente@aypatecond.demo", "999000002",
                "María López", "40000002", "residente@aypatecond.demo", "Titular");

        Unidad u2 = crearUnidadConOcupantes(
                condominio, "201", "Torre A", 2, 92.5,
                "Carlos Paredes", "40000010", "carlos.paredes@aypatecond.demo", "999000010",
                "Carlos Paredes", "40000010", "carlos.paredes@aypatecond.demo", "Titular");

        Unidad u3 = crearUnidadConOcupantes(
                condominio, "102", "Torre B", 1, 78.0,
                "Lucía Fernández", "40000011", "lucia.fernandez@aypatecond.demo", "999000011",
                "Lucía Fernández", "40000011", "lucia.fernandez@aypatecond.demo", "Titular");

        Unidad u4 = crearUnidadConOcupantes(
                condominio, "302", "Torre B", 3, 105.0,
                "Jorge Quispe", "40000012", "jorge.quispe@aypatecond.demo", "999000012",
                "Jorge Quispe", "40000012", "jorge.quispe@aypatecond.demo", "Titular");

        List<Unidad> unidades = List.of(u1, u2, u3, u4);

        // 4. Conserje vinculado al condominio (DNI 40000003 coincide con conserje@aypatecond.demo)
        Conserje conserje = new Conserje();
        conserje.setCondominio(condominio);
        conserje.setNombre("Pedro Castillo");
        conserje.setDni("40000003");
        conserje.setActivo(true);
        conserjeRepository.save(conserje);

        // 5. 3 Cuentas demo
        crearUsuario("Ana", "Mendoza", "40000001", "999000001", "admin@aypatecond.demo", "Admin123!", rolAdmin);
        crearUsuario("María", "López", "40000002", "999000002", "residente@aypatecond.demo", "Residente123!", rolResidente);
        crearUsuario("Pedro", "Castillo", "40000003", "999000003", "conserje@aypatecond.demo", "Conserje123!", rolConserjeria);

        // 6. Áreas comunes (3)
        AreaComun salon = crearAreaComun(condominio, "Salón de Usos Múltiples", 40,
                LocalTime.of(9, 0), LocalTime.of(22, 0),
                "Reserva previa obligatoria. Mantener el orden y entregar limpio al finalizar.");
        crearAreaComun(condominio, "Zona de Parrillas", 20,
                LocalTime.of(10, 0), LocalTime.of(21, 0),
                "Uso exclusivo para residentes con cuotas al día. Apagar brasas al terminar.");
        AreaComun gimnasio = crearAreaComun(condominio, "Gimnasio", 15,
                LocalTime.of(6, 0), LocalTime.of(22, 0),
                "Uso obligatorio de toalla personal y calzado deportivo limpio.");

        // 7. Finanzas: 3 gastos distribuidos + estados de cuenta + pagos
        LocalDate periodoActual = YearMonth.now().atDay(1);
        LocalDate fechaLimiteMes = periodoActual.plusDays(14);

        crearGastoDistribuido(condominio, unidades,
                "Mantenimiento general y limpieza mensual",
                TipoGasto.FIJO, MetodoDistribucion.PARTES_IGUALES, 1200.00, fechaLimiteMes);
        crearGastoDistribuido(condominio, unidades,
                "Energía eléctrica de áreas comunes",
                TipoGasto.FIJO, MetodoDistribucion.PARTES_IGUALES, 400.00, fechaLimiteMes);
        crearGastoDistribuido(condominio, unidades,
                "Reparación de bomba de agua principal",
                TipoGasto.EXTRAORDINARIO, MetodoDistribucion.PARTES_IGUALES, 600.00, fechaLimiteMes);

        // U1 (residente demo): pagado al día
        EstadoCuenta ec1 = crearEstadoCuenta(u1, periodoActual, 400.00, 150.00, 550.00, 0.00, fechaLimiteMes);
        crearPago(u1, ec1, 550.00, EstadoPago.APROBADO, "Transferencia BCP - Cuota mensual completa");

        // U2: pagado al día
        EstadoCuenta ec2 = crearEstadoCuenta(u2, periodoActual, 400.00, 150.00, 550.00, 0.00, fechaLimiteMes);
        crearPago(u2, ec2, 550.00, EstadoPago.APROBADO, "Pago vía Yape - Aprobado por administración");

        // U3: pago parcial pendiente + saldo vencido
        LocalDate fechaVencida = LocalDate.now().minusDays(5);
        EstadoCuenta ec3 = crearEstadoCuenta(u3, periodoActual, 400.00, 150.00, 200.00, 350.00, fechaVencida);
        crearPago(u3, ec3, 200.00, EstadoPago.PENDIENTE, "Abono parcial en revisión");

        // U4: pendiente / moroso
        crearEstadoCuenta(u4, periodoActual, 400.00, 150.00, 0.00, 550.00, fechaVencida);

        // 8. 2 Incidencias (1 en área común + 1 en unidad)
        IncidenciaAreaComun incArea = new IncidenciaAreaComun();
        incArea.setAreaComun(gimnasio);
        incArea.setDescripcion("Fuga menor en el dispensador de agua del gimnasio.");
        incArea.setGravedad(GravedadIncidencia.MODERADO);
        incArea.setCausa(CausaIncidencia.DESGASTE);
        incArea.setEstado(EstadoIncidencia.EN_ATENCION);
        incArea.setResponsableAtencion("Equipo de Mantenimiento");
        incArea.setReportadoPorUnidadId(u1.getId());
        incidenciaRepository.save(incArea);

        IncidenciaUnidad incUnidad = new IncidenciaUnidad();
        incUnidad.setUnidad(u3);
        incUnidad.setDescripcion("Filtración de humedad detectada en el techo del baño principal.");
        incUnidad.setGravedad(GravedadIncidencia.GRAVE);
        incUnidad.setCausa(CausaIncidencia.CLIMA);
        incUnidad.setEstado(EstadoIncidencia.REGISTRADO);
        incUnidad.setResponsableAtencion("Administración");
        incUnidad.setReportadoPorUnidadId(u3.getId());
        incidenciaRepository.save(incUnidad);

        // 9. 1 Comunicado global
        Comunicado comunicado = new Comunicado();
        comunicado.setAlcance(AlcanceComunicado.GLOBAL);
        comunicado.setCondominiosDestino(List.of(condominio));
        comunicado.setTitulo("Mantenimiento preventivo de cisternas y áreas comunes");
        comunicado.setContenido(
                "Estimados propietarios y residentes de Residencial Aypate: este sábado entre las 09:00 y 12:00 horas se realizará la limpieza y desinfección preventiva de cisternas, además de una revisión general en el "
                        + salon.getNombre()
                        + ". Agradecemos tomar las previsiones del caso.");
        comunicadoRepository.save(comunicado);

        // 10. 1 Asamblea activa con opciones de votación para probar WebSockets en vivo
        Asamblea asamblea = new Asamblea();
        asamblea.setAlcance(AlcanceComunicado.GLOBAL);
        asamblea.setCondominiosDestino(List.of(condominio));
        asamblea.setTitulo("Renovación de iluminación LED en pasadizos y áreas comunes");
        asamblea.setDescripcion(
                "Votación en vivo para aprobar el plan de renovación de luminarias LED en Torre A, Torre B y áreas comunes de Residencial Aypate.");
        LocalDateTime ahora = LocalDateTime.now();
        asamblea.setFechaInicio(ahora.minusHours(2));
        asamblea.setFechaFin(ahora.plusDays(7));
        asamblea.setEstado(EstadoAsamblea.ABIERTA);

        asamblea.setOpciones(List.of(
                crearOpcion(asamblea, "Aprobar renovación LED completa en ambas torres"),
                crearOpcion(asamblea, "Ejecutar por etapas iniciando en Torre A"),
                crearOpcion(asamblea, "Postergar la inversión para el próximo trimestre")));
        asambleaRepository.save(asamblea);
    }

    private Rol obtenerOCrearRol(NombreRol nombreRol) {
        return rolRepository.findByNombre(nombreRol)
                .orElseGet(() -> rolRepository.save(new Rol(nombreRol)));
    }

    private Unidad crearUnidadConOcupantes(
            Condominio condominio,
            String numeroUnidad,
            String torre,
            int piso,
            double area,
            String nombrePropietario,
            String dniPropietario,
            String emailPropietario,
            String telefonoPropietario,
            String nombreResidente,
            String dniResidente,
            String emailResidente,
            String parentesco) {
        Unidad unidad = new Unidad();
        unidad.setCondominio(condominio);
        unidad.setNumeroUnidad(numeroUnidad);
        unidad.setTorre(torre);
        unidad.setPiso(piso);
        unidad.setArea(area);

        Propietario propietario = new Propietario();
        propietario.setUnidad(unidad);
        propietario.setNombre(nombrePropietario);
        propietario.setDni(dniPropietario);
        propietario.setEmail(emailPropietario);
        propietario.setTelefono(telefonoPropietario);
        unidad.setPropietario(propietario);

        Residente residente = new Residente();
        residente.setUnidad(unidad);
        residente.setNombre(nombreResidente);
        residente.setDni(dniResidente);
        residente.setEmail(emailResidente);
        residente.setParentesco(parentesco);
        residente.setActivo(true);
        unidad.setResidente(residente);

        return unidadRepository.save(unidad);
    }

    private Usuario crearUsuario(
            String nombres,
            String apellidos,
            String dni,
            String telefono,
            String correo,
            String contrasenaPlana,
            Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setTipoDocumento(TipoDocumento.DNI);
        usuario.setNumeroDocumento(dni);
        usuario.setTelefono(telefono);
        usuario.setCorreo(correo);
        usuario.setContrasenaHash(passwordEncoder.encode(contrasenaPlana));
        usuario.setRoles(Collections.singleton(rol));
        return usuarioRepository.save(usuario);
    }

    private AreaComun crearAreaComun(
            Condominio condominio,
            String nombre,
            int capacidad,
            LocalTime horaInicio,
            LocalTime horaFin,
            String normasUso) {
        AreaComun area = new AreaComun();
        area.setCondominio(condominio);
        area.setNombre(nombre);
        area.setCapacidad(capacidad);
        area.setHoraInicio(horaInicio);
        area.setHoraFin(horaFin);
        area.setNormasUso(normasUso);
        return areaComunRepository.save(area);
    }

    private void crearGastoDistribuido(
            Condominio condominio,
            List<Unidad> unidades,
            String descripcion,
            TipoGasto tipoGasto,
            MetodoDistribucion metodo,
            double montoTotal,
            LocalDate fechaLimite) {
        Gasto gasto = new Gasto();
        gasto.setCondominio(condominio);
        gasto.setDescripcion(descripcion);
        gasto.setTipoGasto(tipoGasto);
        gasto.setMetodoDistribucion(metodo);
        gasto.setMontoTotal(montoTotal);
        gasto.setFechaLimite(fechaLimite);
        gasto = gastoRepository.save(gasto);

        double montoPorUnidad = montoTotal / unidades.size();
        for (Unidad unidad : unidades) {
            DetalleGastoUnidad detalle = new DetalleGastoUnidad();
            detalle.setGasto(gasto);
            detalle.setUnidad(unidad);
            detalle.setMontoAsignado(montoPorUnidad);
            detalleGastoUnidadRepository.save(detalle);
        }
    }

    private EstadoCuenta crearEstadoCuenta(
            Unidad unidad,
            LocalDate periodo,
            double totalCuotas,
            double totalExtraordinarios,
            double totalPagado,
            double saldo,
            LocalDate fechaVencimiento) {
        EstadoCuenta ec = new EstadoCuenta();
        ec.setUnidad(unidad);
        ec.setPeriodo(periodo);
        ec.setTotalCuotas(totalCuotas);
        ec.setTotalExtraordinarios(totalExtraordinarios);
        ec.setTotalPagado(totalPagado);
        ec.setSaldo(saldo);
        ec.setFechaVencimiento(fechaVencimiento);
        return estadoCuentaRepository.save(ec);
    }

    private void crearPago(
            Unidad unidad,
            EstadoCuenta estadoCuenta,
            double monto,
            EstadoPago estado,
            String observacion) {
        Pago pago = new Pago();
        pago.setUnidad(unidad);
        pago.setEstadoCuenta(estadoCuenta);
        pago.setMonto(monto);
        pago.setEstado(estado);
        pago.setObservacion(observacion);
        pagoRepository.save(pago);
    }

    private OpcionVotacion crearOpcion(Asamblea asamblea, String texto) {
        OpcionVotacion opcion = new OpcionVotacion();
        opcion.setAsamblea(asamblea);
        opcion.setTexto(texto);
        return opcion;
    }
}
