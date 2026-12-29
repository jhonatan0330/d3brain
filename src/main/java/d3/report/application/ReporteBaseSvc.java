package d3.report.application;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import d3.authentication.application.UsuarioSesionSvc;
import d3.configuration.application.PropertyGetWithCacheService;
import d3.configuration.application.PropiedadSvc;
import d3.configuration.domain.PropiedadDTO;
import d3.configuration.domain.PropiedadValorDefinidoDTO;
import d3.document.application.PedidoVentaCaracteristicaSvc;
import d3.document.application.PedidoVentaSvc;
import d3.document.application.field.Propiedades;
import d3.document.domain.PedidoVentaCaracteristicaDTO;
import d3.document.domain.PedidoVentaDTO;
import d3.process.domain.DocumentoPlantillaCaracteristicaDTO;
import d3.report.domain.ReportDTO;
import d3.report.domain.ReporteBaseDTO;
import d3.report.domain.ReporteBaseFilterDTO;
import d3.report.domain.ReporteEjecucionDTO;
import d3.report.domain.ReporteEjecucionFilterDTO;
import d3.report.infrastructure.ReportConnectionResolver;
import d3.report.infrastructure.ReporteBaseMapper;
import d3.shared.application.BasicSvc;
import d3.shared.application.ProcessTemplate;
import d3.shared.application.SessionContext;
import d3.shared.domain.ServerException;
import d3.shared.domain.SharedConstants;
import d3.upload.application.UploadSvc;
import d3.users.application.UsuarioSvc;
import d3.users.domain.UsuarioDTO;
import d3.webservice.application.MailSendMessageToAdminService;
import jakarta.annotation.PostConstruct;

@DependsOnDatabaseInitialization
@Service("reporteBaseService")
public class ReporteBaseSvc extends BasicSvc<ReporteBaseDTO, ReporteBaseFilterDTO> {

	private final ReporteBaseMapper reporteBaseMapper;
	private final DataSource dataSource;
	private final PedidoVentaCaracteristicaSvc pedidoVentaCaracteristicaService;
	private final PedidoVentaSvc pedidoVentaService;
	private final PropiedadSvc propiedadService;
	private final PropertyGetWithCacheService cachePropertyService;
	private final UsuarioSesionSvc autenticacionService;
	private final UsuarioSvc usuarioService;
	private final ReporteEjecucionSvc ejecucionService;
	private final UploadSvc uploadService;
	private final MailSendMessageToAdminService mensajeToAdminService;
	private final JasperReportCache cacheService;
	private final ProcessTemplate processesTemplate;
	private final ReportConnectionResolver reportConnectionResolver;

	public ReporteBaseSvc(@Lazy ReporteBaseMapper reporteBaseMapper,
			@Lazy PedidoVentaCaracteristicaSvc pedidoVentaCaracteristicaService,
			@Lazy PedidoVentaSvc pedidoVentaService, @Lazy PropiedadSvc propiedadService,
			@Lazy PropertyGetWithCacheService cachePropertyService, @Lazy UsuarioSesionSvc autenticacionService,
			@Lazy UsuarioSvc usuarioService, @Lazy ReporteEjecucionSvc ejecucionService, @Lazy UploadSvc uploadService,
			@Lazy MailSendMessageToAdminService mensajeToAdminService, @Lazy JasperReportCache cacheService,
			@Lazy ProcessTemplate processesTemplate, @Lazy DataSource dataSource,
			@Lazy ReportConnectionResolver reportConnectionResolver) {
		this.reporteBaseMapper = reporteBaseMapper;
		this.pedidoVentaCaracteristicaService = pedidoVentaCaracteristicaService;
		this.pedidoVentaService = pedidoVentaService;
		this.propiedadService = propiedadService;
		this.cachePropertyService = cachePropertyService;
		this.autenticacionService = autenticacionService;
		this.usuarioService = usuarioService;
		this.ejecucionService = ejecucionService;
		this.uploadService = uploadService;
		this.mensajeToAdminService = mensajeToAdminService;
		this.cacheService = cacheService;
		this.processesTemplate = processesTemplate;
		this.dataSource = dataSource;
		this.reportConnectionResolver = reportConnectionResolver;
	}

	public static final String P_KEY = "P_KEY";

	@Override
	public ReporteBaseDTO consultaXId(String llave) throws ServerException {
		if (llave == null)
			throw new ServerException("La llave del DTO se encuentra vacia. ReporteBase");
		ReporteBaseFilterDTO dto = new ReporteBaseFilterDTO();
		dto.setLlaveTabla(llave);
		return reporteBaseMapper.consultar(dto);
	}

	@PostConstruct
	public void initIt() throws Exception {
		this.mapper = reporteBaseMapper;
	}

	@Override
	public ReporteBaseDTO activar(ReporteBaseDTO dto) throws ServerException {
		return super.activar(dto);
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public ReporteBaseDTO actualizar(ReporteBaseDTO dto) throws ServerException {
		validateUnique(dto);
		propiedadService.actualizarValorPropiedad(dto.getLlaveTabla(), dto.getNombre(), dto.getCodigo());
		return super.update(dto);
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public ReporteBaseDTO inactivar(ReporteBaseDTO dto) throws ServerException {
		return super.inactivar(dto);
	}

	@Override
	public ReporteBaseDTO consultaUnica(ReporteBaseFilterDTO dto) throws ServerException {
		return super.consultaUnica(dto);
	}

	@Override
	public int contarResultados(ReporteBaseFilterDTO dto) throws ServerException {
		return super.contarResultados(dto);
	}

	@Override
	public List<ReporteBaseDTO> listarConsulta(ReporteBaseFilterDTO dto) throws ServerException {
		return super.listarConsulta(dto);
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public ReporteBaseDTO guardar(ReporteBaseDTO dto) throws ServerException {
		validateUnique(dto);
		return super.save(dto);
	}

	private void validateUnique(ReporteBaseDTO dto) throws ServerException {
		ReporteBaseFilterDTO filter = new ReporteBaseFilterDTO();
		filter.setCodigo(dto.getCodigo());
		filter.setEstado(SharedConstants.STATE_ACTIVE);
		ReporteBaseDTO current = consultaUnica(filter);
		if (current != null && dto.getLlaveTabla() != null
				&& dto.getLlaveTabla().compareTo(current.getLlaveTabla()) != 0)
			throw new ServerException("Existe un reporte con el mismo codigo");
		filter.setCodigo(null);
		filter.setNombre(dto.getNombre());
		current = consultaUnica(filter);
		if (current != null && dto.getLlaveTabla() != null
				&& dto.getLlaveTabla().compareTo(current.getLlaveTabla()) != 0)
			throw new ServerException("Existe un reporte con el mismo nombre");
	}

	public List<ReporteBaseDTO> listarDisponiblesDocumento(String documento) throws ServerException {
		ReporteBaseFilterDTO filtro = new ReporteBaseFilterDTO();
		filtro.setEstado(SharedConstants.STATE_ACTIVE);
		filtro.setNodoSuperior(documento);
		List<ReporteBaseDTO> result = listarConsulta(filtro);
		for (ReporteBaseDTO reporteBaseDTO : result) {
			reporteBaseDTO.setPropiedades(cachePropertyService.obtenerPropiedades(PropiedadValorDefinidoDTO.REPORTE,
					reporteBaseDTO.getLlaveTabla(), null, null));
		}
		return result;
	}

	public List<ReporteBaseDTO> listarMenu() {
		return reporteBaseMapper.listarMenu();
	}

	public Map<String, Object> llenarParametros(String keyDocumento) {
		Map<String, Object> parametrosJasper = new HashMap<String, Object>();
		parametrosJasper.put(P_KEY, keyDocumento);
		List<PedidoVentaCaracteristicaDTO> caracteristicasActuales = pedidoVentaCaracteristicaService
				.listarParaReporte(keyDocumento);
		if (caracteristicasActuales != null && !caracteristicasActuales.isEmpty()) {
			for (PedidoVentaCaracteristicaDTO dato : caracteristicasActuales) {
				switch (dato.getEstado()) {
				case DocumentoPlantillaCaracteristicaDTO.PROCESO: {
					parametrosJasper.put("P_" + dato.getCampo(), dato.getValorOpcion());
					break;
				}
				case DocumentoPlantillaCaracteristicaDTO.TEXTO: {
					parametrosJasper.put("P_" + dato.getCampo(), dato.getValorText());
					break;
				}
				case DocumentoPlantillaCaracteristicaDTO.NUMERO: {
					parametrosJasper.put("P_" + dato.getCampo(), dato.getValorText());
					break;
				}
				case DocumentoPlantillaCaracteristicaDTO.BINARIO: {
					parametrosJasper.put("P_" + dato.getCampo(), dato.getValorText());
					break;
				}
				case DocumentoPlantillaCaracteristicaDTO.FECHA: {
					if (dato.getValorNumero() == null || dato.getValorNumero().compareTo(BigDecimal.ZERO) == 0) {
						parametrosJasper.put("P_" + dato.getCampo(), new Timestamp(dato.getValorFecha().getTime()));
					} else {
						parametrosJasper.put("P_" + dato.getCampo() + "_INICIO",
								new Timestamp(dato.getValorFecha().getTime()));
						parametrosJasper.put("P_" + dato.getCampo() + "_FIN",
								new Timestamp(dato.getValorFecha().getTime() + dato.getValorNumero().longValue()));
					}
					break;
				}
				case DocumentoPlantillaCaracteristicaDTO.CONFIGURACION: {
					parametrosJasper.put("P_" + dato.getCampo(), dato.getValorOpcion());
					break;
				}
				}
			}
		}
		return parametrosJasper;
	}

	public Map<String, Object> parametrosPropiedades(ReporteBaseDTO reporte, String usuario) throws ServerException {
		Map<String, Object> parametrosJasper = new HashMap<String, Object>();
		List<PropiedadDTO> propiedades = reporte.getPropiedades();
		if (propiedades != null && !propiedades.isEmpty()) {
			for (PropiedadDTO propiedadDTO : propiedades) {
				switch (propiedadDTO.getKey()) {
				case Propiedades.P_SUBREPORT_:
				case Propiedades.REPORTE_EXCEL:
				case Propiedades.REPORTE_ENCABEZADO:
				case Propiedades.REPORTE_PIE_PAGINA:
				case Propiedades.REPORTE_ENCABEZADO_EXCEL: {
					PropiedadDTO subreporteJRXML = cachePropertyService.obtenerPropiedad(
							PropiedadValorDefinidoDTO.REPORTE, propiedadDTO.getValor(), Propiedades.REPORTE_JRXML,
							usuario);// getUserFlex(token)
					if (subreporteJRXML == null)
						throw new ServerException(
								"El reporte " + reporte + "no encuentra el subreporte " + propiedadDTO.getValor());
					if (propiedadDTO.getKey().compareTo(Propiedades.P_SUBREPORT_) == 0) {// Esto es porque son multiples
																							// parametros
						ReporteBaseDTO subreporte = consultaXId(propiedadDTO.getValor());
						parametrosJasper.put(propiedadDTO.getKey() + subreporte.getCodigo(),
								subreporteJRXML.getValor());
					} else {
						parametrosJasper.put(propiedadDTO.getKey(), subreporteJRXML.getValor());
					}
					break;
				}
				case Propiedades.REPORTE_IMAGEN: {
					parametrosJasper.put(propiedadDTO.getTexto(),
							propiedadDTO.getValor().substring(propiedadDTO.getValor().indexOf(",") + 1));
					break;
				}
				case Propiedades.REPORT_VARIABLES: {
					String[] partes = propiedadDTO.getValor().split("=", 2);

				    if (partes.length == 2) {
				        parametrosJasper.put(partes[0].trim(), partes[1].trim());
				    }
					
					break;
				}
				default:
					parametrosJasper.put(propiedadDTO.getKey(), propiedadDTO.getValor());
				}
			}
		}
		return parametrosJasper;
	}

	public ReporteBaseDTO getByCode(String code, String template) throws ServerException {
		ReporteBaseFilterDTO filter = new ReporteBaseFilterDTO();
		filter.setCodigo(code);
		filter.setNodoSuperior(template);
		filter.setEstado(SharedConstants.STATE_ACTIVE);
		return consultaUnica(filter);
	}

	public ReporteBaseDTO validateReport(String reportId) throws ServerException {
		ReporteBaseDTO base = consultaXId(reportId);
		if (base == null) {
			base = getByCode(reportId, null);
			if (base == null)
				throw new ServerException("Reporte base no encontrado");
		}
		base.setPropiedades(cachePropertyService.obtenerPropiedades(PropiedadValorDefinidoDTO.REPORTE,
				base.getLlaveTabla(), null, SessionContext.getCurrentUserOrNull()));// getUserFlex(token)
		return base;
	}

	public ReportDTO generarReporte(ReporteBaseDTO reporte, String key, Map<String, Object> parametrosJasper)
			throws Exception {
		ReporteEjecucionDTO ejecucion = new ReporteEjecucionDTO();
		ejecucion.setFechaInicio(new Date());
		ejecucion.setReporte(reporte.getLlaveTabla());
		if (Propiedades.obtenerParametro(reporte, Propiedades.REP_PRINT_ONE) != null) {
			// Valido que solo tenga una ejecucion
			ReporteEjecucionFilterDTO uniqueFilter = new ReporteEjecucionFilterDTO();
			uniqueFilter.setDocumento(key);
			uniqueFilter.setReporte(reporte.getLlaveTabla());
			List<ReporteEjecucionDTO> ejecuciones = ejecucionService.listarConsulta(uniqueFilter);
			if (ejecuciones != null && ejecuciones.size() != 0) {
				UsuarioDTO usuarioImpresion = usuarioService.consultaXId(ejecuciones.get(0).getUsuario());
				throw new ServerException(
						"Este reportes esta configurado para ejecutarse una unica vez, fue impreso el "
								+ ejecuciones.get(0).getFechaInicio().toString() + "por el usuario "
								+ usuarioImpresion.getNombre());
			}
		}
		String usuario = SessionContext.getCurrentUserOrNull();
		ejecucion.setDocumento(key);
		PedidoVentaDTO document = null;
		if (key != null)
			document = pedidoVentaService.consultaXId(key);
		Integer historic = null;
		if (document != null)
			historic = document.getHistorico();
		ejecucion.setUsuario(usuario);
		ReportDTO finish = new ReportDTO();
		GeneradorReportes generadorReporte = null;
		try {
			if (usuario == null) {
				if (Propiedades.obtenerParametro(reporte, Propiedades.REPORT_PUBLIC)!=null) {
					usuario = autenticacionService.getUserSystemKey();
				} else {
					throw new ServerException("Este reporte no es publico y no puede generar el token con el usuario");
				}
			}
			propiedadService.validarFuncionConsultandoPropiedad(reporte, key, null);
			if (parametrosJasper == null)
				parametrosJasper = new HashMap<String, Object>();
			ejecucion.setUsuario(usuario);
			if (key != null)
				parametrosJasper.putAll(llenarParametros(key));
			parametrosJasper.putAll(parametrosPropiedades(reporte, usuario));
			String tipoReporte = (String) parametrosJasper.get("P_JASPERTIPO");
			Object propiedadExcel = null;
			// Seccion del reporte
			String connectionString = Propiedades.obtenerValor(reporte, Propiedades.CONNECTION_STRING_DB);
			if (connectionString != null && !connectionString.trim().isEmpty()) {
				DataSource dataSourceExterno = reportConnectionResolver.obtenerDataSource(connectionString);
				generadorReporte = new GeneradorReportes(dataSourceExterno, cacheService, reporte.getLlaveTabla(),
						processesTemplate);
			} else {
				generadorReporte = new GeneradorReportes(dataSource.getConnection(), cacheService,
						reporte.getLlaveTabla(), processesTemplate);
			}
			byte[] resultado = null;
			if (tipoReporte == null) {
				tipoReporte = Propiedades.obtenerValor(reporte, Propiedades.REP_TYPE_EXPORT);
				if (tipoReporte.isEmpty()) {
					if (Propiedades.obtenerParametro(reporte, Propiedades.REPORT_QUERY) == null) {
						tipoReporte = "pdf";
						parametrosJasper.put("P_JASPERTIPO", "PDF");
					} else {
						tipoReporte = "csv";
						parametrosJasper.put("P_JASPERTIPO", "CSV");
					}

				} else {
					parametrosJasper.put("P_JASPERTIPO", tipoReporte);
				}
			}
			switch (tipoReporte.toUpperCase()) {
			case "XLS": {
				propiedadExcel = parametrosJasper.get(Propiedades.REPORTE_EXCEL);
				if (propiedadExcel != null && !propiedadExcel.toString().isEmpty()) {
					resultado = generadorReporte.generarReporteExcel(propiedadExcel.toString(), parametrosJasper);
				} else {
					String jrxmlReporte = (String) parametrosJasper.get(Propiedades.REPORTE_JRXML);
					if (jrxmlReporte == null)
						throw new ServerException("No se a definido el cuerpo del reporte JRXML");
					resultado = generadorReporte.generarReporteExcel(jrxmlReporte, parametrosJasper);
				}
				break;
			}
			case "HTML": {
				String jrxmlReporte = (String) parametrosJasper.get(Propiedades.REPORTE_JRXML);
				if (jrxmlReporte == null)
					throw new ServerException("No se a definido el cuerpo del reporte JRXML");
				resultado = generadorReporte.generarReporteHTML(jrxmlReporte, parametrosJasper);
				break;
			}
			case "CSV": {
				try {
					resultado = ReportGenerateFromSql.call(Propiedades.obtenerValor(reporte, Propiedades.REPORT_QUERY),
							parametrosJasper, generadorReporte.getConexion());
				} finally {
					generadorReporte.closeConnection();
				}
				break;
			}
			case "FREEMARKER": {
				String templateFTL = Propiedades.obtenerValor(reporte, Propiedades.REPORTE_JRXML);
				if (templateFTL.isEmpty())
					throw new ServerException(
							"No se ha definido el template FreeMarker del reporte (propiedad REPORTE_FREEMARKER)");
				List<PropiedadDTO> query = Propiedades.obtenerVariosParametro(reporte, Propiedades.REPORT_QUERY);
				List<PropiedadDTO> queryEncabezado = Propiedades.obtenerVariosParametro(reporte, Propiedades.REPORT_QUERY_ENCABEZADO);
				if ((query==null || query.isEmpty()) && (queryEncabezado==null || queryEncabezado.isEmpty()))
					throw new ServerException(
							"No se ha definido ninguna consulta SQL del reporte (REPORT_QUERY o REPORT_QUERY_ENCABEZADO)");
				resultado = generadorReporte.generarReporteFreeMarker(templateFTL, query, queryEncabezado,
						parametrosJasper);
				tipoReporte = "html";
				parametrosJasper.put("P_JASPERTIPO", "HTML");
				break;
			}
			default: {
				String jrxmlReporte = (String) parametrosJasper.get(Propiedades.REPORTE_JRXML);
				if (jrxmlReporte == null)
					throw new ServerException("No se a definido el cuerpo del reporte JRXML");
				resultado = generadorReporte.generarReportePDF(jrxmlReporte, parametrosJasper);
			}
			}
			ejecucion.setFechaFin(new Date());
			try {
				if (Propiedades.obtenerParametro(reporte, Propiedades.REP_EXCLUDE_STORAGE_FILE) == null)
					ejecucion.setUrl(uploadService.uploadFile(resultado, reporte.getNombre() + "_("
							+ DateFormat.getInstance().format(new Date()) + ")." + tipoReporte.toLowerCase(), "reports",
							"private"));
			} catch (Exception e) {
			}
			ejecucion = ejecucionService.saveWithHistoric(ejecucion, historic);
			if (document != null)
				finish.setName(document.getNombre());
			finish.setData(ejecucion);
			finish.setContent(resultado);
			return finish;
		} catch (Exception e) {
			ejecucion.setError(e.getMessage());
			if (document != null)
				ejecucion.setError(ejecucion.getError() + " -- " + document.getLlaveTabla());
			ejecucion.setFechaFin(new Date());
			try {
				ejecucionService.saveWithHistoric(ejecucion, historic);
			} catch (Exception ex) {
			}
			try {
				if (e.getMessage() != null && e.getMessage().startsWith("OOM ERROR"))
					mensajeToAdminService.call("Error de memoria en reporte " + reporte.getNombre(),
							ejecucion.getError());
			} catch (Exception ex) {
			}
			throw new Exception(e.getMessage() != null ? e.getMessage() : "Error generando el reporte", e);
		} finally {
			if (generadorReporte != null)
				generadorReporte.closeConnection();
		}

	}

}