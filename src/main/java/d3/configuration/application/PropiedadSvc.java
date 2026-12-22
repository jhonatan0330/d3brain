package d3.configuration.application;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.binding.BindingException;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import d3.accounting.application.base.CatalogService;
import d3.accounting.domain.CatalogDTO;
import d3.accounting.domain.CatalogFilterDTO;
import d3.configuration.application.homologate.HomologateAdapterService;
import d3.configuration.domain.PropiedadDTO;
import d3.configuration.domain.PropiedadFilterDTO;
import d3.configuration.domain.PropiedadValorDefinidoDTO;
import d3.configuration.domain.PropiedadValorDefinidoFilterDTO;
import d3.configuration.domain.RelacionInternaDTO;
import d3.configuration.domain.TipoValidacionPropiedad;
import d3.configuration.infrastructure.PropiedadMapper;
import d3.document.application.field.Propiedades;
import d3.document.domain.PedidoVentaCaracteristicaDTO;
import d3.inventory.application.ProductoSvc;
import d3.inventory.domain.ProductoDTO;
import d3.process.application.DocumentoPlantillaCaracteristicaSvc;
import d3.process.application.DocumentoPlantillaSvc;
import d3.process.application.ProcesoEstadoSvc;
import d3.process.application.ProcesoSvc;
import d3.process.application.ProcesoTransicionAutomaticaSvc;
import d3.process.application.ProcesoTransicionSvc;
import d3.process.domain.DocumentoPlantillaCaracteristicaDTO;
import d3.process.domain.DocumentoPlantillaCaracteristicaFilterDTO;
import d3.process.domain.DocumentoPlantillaDTO;
import d3.process.domain.DocumentoPlantillaFilterDTO;
import d3.process.domain.ProcesoDTO;
import d3.process.domain.ProcesoEstadoDTO;
import d3.process.domain.ProcesoEstadoFilterDTO;
import d3.process.domain.ProcesoTransicionDTO;
import d3.report.application.JasperReportCache;
import d3.report.application.ReporteBaseSvc;
import d3.report.domain.ReporteBaseDTO;
import d3.report.domain.ReporteBaseFilterDTO;
import d3.shared.application.BasicSvc;
import d3.shared.application.D3Utils;
import d3.shared.application.ProcessTemplate;
import d3.shared.application.SessionContext;
import d3.shared.domain.BasicParamDTO;
import d3.shared.domain.ServerException;
import d3.shared.domain.SharedConstants;
import d3.tariff.application.base.TarifarioService;
import d3.tariff.domain.TarifarioDTO;
import d3.tariff.domain.TarifarioFilterDTO;
import d3.users.application.UsuarioSvc;
import d3.users.domain.UsuarioDTO;
import d3.users.domain.UsuarioFilterDTO;
import d3.webservice.application.WebServiceSvc;
import d3.webservice.domain.WebServiceDTO;
import d3.webservice.domain.WebServiceFilterDTO;
import jakarta.annotation.PostConstruct;

@Service("propiedadService")
public class PropiedadSvc extends BasicSvc<PropiedadDTO, PropiedadFilterDTO> {

	public PropiedadSvc(@Lazy CatalogService catalogService, @Lazy DocumentoPlantillaCaracteristicaSvc campoService,
			@Lazy DocumentoPlantillaSvc plantillaService, @Lazy ProcesoSvc procesoService,
			@Lazy ProcesoEstadoSvc estadoService, @Lazy ProcesoTransicionSvc transicionService,
			@Lazy ProcesoTransicionAutomaticaSvc automatizadorService, @Lazy ProductoSvc productoService,
			@Lazy PropiedadValorDefinidoSvc valorDefinidoService, @Lazy TarifarioService tarifarioService,
			@Lazy ReporteBaseSvc reporteService, @Lazy RelacionInternaSvc relacionService,
			@Lazy UsuarioSvc usuarioService, @Lazy WebServiceSvc apiService,
			@Lazy HomologateAdapterService homologateService, @Lazy JasperReportCache reportCacheService,
			@Lazy ProcessTemplate templatesService, @Lazy PropertyGetWithCacheService cacheService,
			@Lazy PropiedadMapper propiedadMapper) {
		this.catalogService = catalogService;
		this.campoService = campoService;
		this.plantillaService = plantillaService;

		this.procesoService = procesoService;
		this.estadoService = estadoService;
		this.transicionService = transicionService;
		this.automatizadorService = automatizadorService;
		this.productoService = productoService;
		this.valorDefinidoService = valorDefinidoService;
		this.tarifarioService = tarifarioService;
		this.reporteService = reporteService;
		this.relacionService = relacionService;
		this.usuarioService = usuarioService;
		this.apiService = apiService;
		this.homologateService = homologateService;
		this.reportCacheService = reportCacheService;
		this.templatesService = templatesService;
		this.cacheService = cacheService;
		this.propiedadMapper = propiedadMapper;
	}

	private final PropiedadMapper propiedadMapper;

	private final CatalogService catalogService;
	private final DocumentoPlantillaCaracteristicaSvc campoService;
	private final DocumentoPlantillaSvc plantillaService;
	private final ProcesoSvc procesoService;
	private final ProcesoEstadoSvc estadoService;
	private final ProcesoTransicionSvc transicionService;
	private final ProcesoTransicionAutomaticaSvc automatizadorService;
	private final ProductoSvc productoService;
	private final PropiedadValorDefinidoSvc valorDefinidoService;
	private final TarifarioService tarifarioService;
	private final ReporteBaseSvc reporteService;
	private final RelacionInternaSvc relacionService;
	private final UsuarioSvc usuarioService;
	private final WebServiceSvc apiService;

	private final HomologateAdapterService homologateService;

	private final JasperReportCache reportCacheService;
	private final ProcessTemplate templatesService;

	private final PropertyGetWithCacheService cacheService;

	@Override
	public PropiedadDTO consultaXId(String llave) throws ServerException {
		if (llave == null)
			throw new ServerException("La llave del DTO se encuentra vacia. Propiedad");
		PropiedadFilterDTO dto = new PropiedadFilterDTO();
		dto.setLlaveTabla(llave);
		return propiedadMapper.consultar(dto);
	}

	@PostConstruct
	public void initIt() throws Exception {
		this.mapper = propiedadMapper;
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public PropiedadDTO actualizar(PropiedadDTO dto) throws ServerException {
		String llaveTabla = dto.getLlaveTabla();
		dto = guardar(dto);
		relacionService.copyFromProperty(llaveTabla, dto.getLlaveTabla(), dto.getUsuarioCreacion(), true);
		PropiedadDTO inactivo = new PropiedadDTO();
		inactivo.setLlaveTabla(llaveTabla);
		inactivar(inactivo);
		// cacheService.clearProperties(); ya lo trae el guardar
		return dto;
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public PropiedadDTO inactivar(PropiedadDTO dto) throws ServerException {
		if (!usuarioPermisosCompletos())
			throw new ServerException("Solo los usuarios ADMIN pueden modificar las propiedades");
		PropiedadDTO bd = consultaXId(dto.getLlaveTabla());
		bd.setUsuarioEliminacion(SessionContext.getCurrentUser());
		bd.setFechaEliminacion(new Date());
		if (bd.getKey() == null) {
			PropiedadValorDefinidoDTO valorDefinido = valorDefinidoService.consultaXId(bd.getPropiedadValor());
			bd.setTipo(valorDefinido.getOrigen());
			bd.setKey(valorDefinido.getCodigo());
		}
		bd.setEstado(SharedConstants.STATE_INACTIVE);
		bd = super.update(bd);
		volverTipoPrincipalPlantilla(bd);
		if (bd.getKey().contains("SQL")) {
			bd.setLlaveTabla(D3Utils.formatFunction(bd.getLlaveTabla()));
			switch (bd.getKey()) {
			case Propiedades.TABLERO_CONTROL_SQL:
			case Propiedades.VINCULO_FIELD_SQL:
			case Propiedades.VINCULO_GET_PREVIOUS_SQL:
			case Propiedades.PROCESO_FUNCION_SQL:
				propiedadMapper.eliminarFuncionFiltros(bd);
				break;
			case Propiedades.PRODUCTOS_FUNCION_SQL:
				propiedadMapper.eliminarFuncionProductos(dto);
				break;
			case Propiedades.ITERACION_SQL:
			case Propiedades.API_SQL:
			case Propiedades.DECISION_SQL:
				propiedadMapper.eliminarFuncionDecision(dto);
				break;
			case Propiedades.DETALLE_TARIFARIO_SQL:
				propiedadMapper.eliminarFuncionTarifas(dto);
				break;
			case Propiedades.DISPONIBILIDAD_FUNCION_SQL:
			case Propiedades.FECHA_FUNCION_SQL:
			case Propiedades.SECCION_FUNCION_SQL:
			case Propiedades.NUMERO_FUNCION_SQL:
				if (Propiedades.isFunctionNotFreeMarker(dto.getValor())) {
					propiedadMapper.eliminarFuncionNumerica(dto);
				}
				break;
			case Propiedades.GENERA_DOCUMENTO_FUNCION_SQL:
				propiedadMapper.eliminarFuncionCampoGenerar(dto);
				break;
			case Propiedades.PLANTILLA_RENDER_ESPECIAL_SQL:
				propiedadMapper.eliminarFuncionCamposEspecialesPlantilla(dto);
				break;
			case Propiedades.FUNCION_SQL_PREVALIDATE_API:
			case Propiedades.FUNCION_SQL_VALIDAR_ANTES:
			case Propiedades.TEMPLATE_MESSAGE_SQL:
			case Propiedades.VINCULO_VALIDATE_PREVIOUS_SQL:
			case Propiedades.FUNCION_SQL_NEW_ANTES:
				if (Propiedades.isFunctionNotFreeMarker(dto.getValor())) {
					propiedadMapper.eliminarFuncionPrevalidacion(dto);
				}
				break;
			default:
				propiedadMapper.eliminarFuncion(bd);
				break;
			}
		}
		if (bd.getKey().compareTo(Propiedades.FILTRO) == 0)
			campoService.actualizarFiltros(dto.getCampo());
		if (bd.getKey().compareTo(Propiedades.DESCRIPCION) == 0)
			campoService.actualizarDescripcion(dto.getCampo(), null);
		if (bd.getKey().compareTo(Propiedades.TEMPORIZADOR) == 0) {
			automatizadorService.inactivarPropiedad(bd.getLlaveTabla());
			propiedadMapper.eliminarFuncionFiltros(bd);
		}
		List<RelacionInternaDTO> relaciones = relacionService.relacionesPropiedad(bd.getLlaveTabla());
		if (relaciones != null && !relaciones.isEmpty()) {
			for (RelacionInternaDTO relacionInternaDTO : relaciones) {
				relacionService.inactivar(relacionInternaDTO);
			}
		}
		cacheService.clearProperties();
		return bd;
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public PropiedadDTO activar(PropiedadDTO dto) throws ServerException {
		if (!usuarioPermisosCompletos())
			throw new ServerException("Solo los usuarios ADMIN pueden modificar las propiedades");
		if (dto == null || dto.getLlaveTabla() == null)
			throw new ServerException("La llave del DTO se encuentra vacia. Propiedad");
		PropiedadDTO bd = consultaXId(dto.getLlaveTabla());
		if (bd == null)
			throw new ServerException("No se identifica la propiedad a activar");
		if (bd.getEstado() != null && bd.getEstado().compareTo(SharedConstants.STATE_ACTIVE) == 0)
			throw new ServerException("Esta propiedad ya se encuentra activa");
		bd.setEstado(SharedConstants.STATE_ACTIVE);
		bd.setFechaEliminacion(null);
		bd.setUsuarioEliminacion(null);
		bd = super.update(bd);
		restaurarTipoPlantilla(bd);
		aplicarEfectosPosteriores(new PropiedadDTO(bd));
		relacionService.reactivarRelacionesDePropiedad(bd.getLlaveTabla());
		cacheService.clearProperties();
		return bd;
	}

	private void restaurarTipoPlantilla(PropiedadDTO bd) throws ServerException {
		if (bd.getKey() == null)
			return;
		if (bd.getKey().compareTo(Propiedades.PLANTILLA_ANULAR) == 0)
			plantillaService.actualizarTipoPadre(bd.getValor(), DocumentoPlantillaDTO.ANULACION, bd.getCampo());
		if (bd.getKey().compareTo(Propiedades.PLANTILLA_ACTIVAR) == 0)
			plantillaService.actualizarTipoPadre(bd.getValor(), DocumentoPlantillaDTO.ACTIVACION, bd.getCampo());
		if (bd.getKey().compareTo(Propiedades.PLANTILLA_DIFERENCIAS) == 0)
			plantillaService.actualizarTipoPadre(bd.getValor(), DocumentoPlantillaDTO.MODIFICACION, bd.getCampo());
	}

	private String getLocationError(String type, String fieldId) throws ServerException {
		switch (type) {
		case PropiedadValorDefinidoDTO.PLANTILLA: {
			return " en la plantilla " + plantillaService.consultaXId(fieldId).getNombre();
		}
		case PropiedadValorDefinidoDTO.CAMPO: {
			DocumentoPlantillaCaracteristicaDTO campo = campoService.consultaXId(fieldId);
			return " en el campo " + campo.getNombre() + " la plantilla " + campo.getNodoSuperiorNombre();
		}
		case PropiedadValorDefinidoDTO.REPORTE: {
			ReporteBaseDTO campo = reporteService.consultaXId(fieldId);
			return " en el reporte " + campo.getNombre() + " de la plantilla " + campo.getNodoSuperiorNombre();
		}
		default:
			return "(" + fieldId + ")";
		}
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public PropiedadDTO guardar(PropiedadDTO dto) throws ServerException {
		if (dto.getUsuarioExcluyente() != null && (dto.getUsuario() != null || dto.getRol() != null))
			throw new ServerException("Cuando colocas USUARIO Excluyente no puedes colocar usuario o rol");
		if (dto.getRolExcluyente() != null && (dto.getUsuario() != null || dto.getRol() != null))
			throw new ServerException("Cuando colocas ROL Excluyente no puedes colocar usuario o rol");
		if (dto.getPropiedadValor() == null)
			dto.setPropiedadValor(consultarValorDefinido(dto.getTipo(), dto.getKey()).getLlaveTabla());
		PropiedadValorDefinidoDTO valorDefinido = valorDefinidoService.consultaXId(dto.getPropiedadValor());
		if (valorDefinido == null)
			throw new ServerException("No se encuentra la propiedad con Id " + dto.getPropiedadValor());
		dto.setTipo(valorDefinido.getOrigen());
		dto.setKey(valorDefinido.getCodigo());
		validarValoresPermitidos(valorDefinido, dto);

		if (valorDefinido.getPropiedadBoolean()) {
			dto.setValor(SharedConstants.PUNTO);
		} else {
			if (dto.getValor() != null)
				dto.setValor(D3Utils.cleanStartEndSpaces(dto.getValor()));
		}
		if (!usuarioPermisosCompletos())
			throw new ServerException("Solo los usuarios ADMIN pueden modificar las propiedades");
		if (dto.getMotivo() != null && dto.getMotivo().isEmpty())
			dto.setMotivo(null);
		if (valorDefinido.getMultiple()) {
			PropiedadFilterDTO existeFilter = new PropiedadFilterDTO();
			existeFilter.setCampo(dto.getCampo());
			existeFilter.setPropiedadValor(dto.getPropiedadValor());
			existeFilter.setEstado(SharedConstants.STATE_ACTIVE);
			existeFilter.setRol(dto.getRol());
			existeFilter.setValor(dto.getValor());
			existeFilter.setRolExcluyente(dto.getRolExcluyente());
			existeFilter.setUsuario(dto.getUsuario());
			existeFilter.setUsuarioExcluyente(dto.getUsuarioExcluyente());
			existeFilter.setMotivo(dto.getMotivo());
			List<PropiedadDTO> existe = listarConsulta(existeFilter);
			if (existe != null && existe.size() > 1)
				throw new ServerException(
						"Cuando se repiten propiedades multiples se necesita tener un motivo que la describa "
								+ existe.get(0).getNombre()
								+ getLocationError(existe.get(0).getTipo(), existe.get(0).getCampo()));
		}
		if (valorDefinido.getUsoMotivo() != null && dto.getMotivo() == null)
			throw new ServerException("La propiedad necesita tener motivo. \n" + valorDefinido.getNombre()
					+ getLocationError(dto.getTipo(), dto.getCampo()));
		if (!valorDefinido.getMultiple() && dto.getLlaveTabla() == null) {// Por el momento solo valida las nuevas
			PropiedadFilterDTO existeFilter = new PropiedadFilterDTO();
			existeFilter.setCampo(dto.getCampo());
			existeFilter.setPropiedadValor(dto.getPropiedadValor());
			existeFilter.setEstado(SharedConstants.STATE_ACTIVE);
			existeFilter.setRol(dto.getRol());
			existeFilter.setRolExcluyente(dto.getRolExcluyente());
			existeFilter.setUsuario(dto.getUsuario());
			existeFilter.setUsuarioExcluyente(dto.getUsuarioExcluyente());
			List<PropiedadDTO> existe = listarConsulta(existeFilter);
			if (existe != null && !existe.isEmpty())
				throw new ServerException("Esta propiedad ya fue definida " + existe.get(0).getNombre()
						+ getLocationError(existe.get(0).getTipo(), existe.get(0).getCampo()));

		} else {
			dto.setLlaveTabla(null);
			// Falta validar que venga el mismo tipo para que no nos hagan gol
		}
		if (validar(dto))
			return null;
		// Esto tuve que hacerlo para evitar un ciclo infinito al sincronizar los datos
		// actuales y crear los documentos nuevos que se homologan
		if (dto.getKey().contains("PLANTILLA_TIPO")) {
			homologateService.call(dto);
		}
		dto.setFechaDefinicion(new Date());
		dto.setUsuarioCreacion(SessionContext.getCurrentUser());
		dto = super.guardar(dto);
		aplicarEfectosPosteriores(dto);
		return dto;
	}

	private void validarValoresPermitidos(PropiedadValorDefinidoDTO valorDefinido, PropiedadDTO dto)
			throws ServerException {
		if (valorDefinido.getPropiedadBoolean())
			return;
		TipoValidacionPropiedad tipo = ValoresPermitidosUtil.clasificar(valorDefinido.getValoresPermitidos());
		if (tipo == TipoValidacionPropiedad.LIBRE || tipo.esInterna())
			return;
		String valor = D3Utils.cleanStartEndSpaces(dto.getValor());
		if (valor == null || valor.isEmpty())
			return;
		if (tipo == TipoValidacionPropiedad.VALORES_PERMITIDOS) {
			Map<String, String> opciones = ValoresPermitidosUtil.parsear(valorDefinido.getValoresPermitidos());
			if (!opciones.containsKey(valor))
				throw new ServerException("Los valores permitidos no son correctos. Opciones permitidas: "
						+ ValoresPermitidosUtil.describir(opciones));
		} else if (!ValoresPermitidosUtil.compilarRegex(valorDefinido.getValoresPermitidos()).matcher(valor).matches()) {
			throw new ServerException("Los valores permitidos no son correctos. Formato requerido: "
					+ ValoresPermitidosUtil.obtenerRegex(valorDefinido.getValoresPermitidos()));
		}
	}

	private void aplicarEfectosPosteriores(PropiedadDTO dto) throws ServerException {
		if (dto == null || dto.getKey() == null)
			return;
		if (dto.getKey().compareTo(Propiedades.PLANTILLA_TIPO_REPORTE) == 0) {
			DocumentoPlantillaDTO plantilla = plantillaService.consultaXId(dto.getCampo());
			if (plantilla != null)
				plantillaService.actualizarTipoPadre(dto.getCampo(), DocumentoPlantillaDTO.REPORTE,
						plantilla.getProceso());
		}
		if (dto.getKey().compareTo(Propiedades.PLANTILLA_TIPO_ROL) == 0) {
			DocumentoPlantillaDTO plantilla = plantillaService.consultaXId(dto.getCampo());
			if (plantilla != null)
				plantillaService.actualizarTipoPadre(dto.getCampo(), DocumentoPlantillaDTO.ROL, plantilla.getProceso());
		}
		try {
			if (dto.getKey().contains("SQL")) {
				dto.setLlaveTabla(D3Utils.formatFunction(dto.getLlaveTabla()));
				switch (dto.getKey()) {
				case Propiedades.TABLERO_CONTROL_SQL:
				case Propiedades.VINCULO_FIELD_SQL:
				case Propiedades.VINCULO_GET_PREVIOUS_SQL:
				case Propiedades.PROCESO_FUNCION_SQL:
					propiedadMapper.crearFuncionFiltros(dto);
					break;
				case Propiedades.MENSAJE_DESTINATARIOS_SQL:
					propiedadMapper.crearFuncionMail(dto);
					break;
				case Propiedades.PRODUCTOS_FUNCION_SQL:
					propiedadMapper.crearFuncionProductos(dto);
					break;
				case Propiedades.DECISION_SQL:
				case Propiedades.API_SQL:
					propiedadMapper.crearFuncionDecision(dto);
					break;
				case Propiedades.ITERACION_SQL:
					propiedadMapper.crearFuncionIteracion(dto);
					break;
				case Propiedades.DETALLE_TARIFARIO_SQL:
					propiedadMapper.crearFuncionTarifas(dto);
					break;
				case Propiedades.SECCION_FUNCION_SQL:
				case Propiedades.NUMERO_FUNCION_SQL:
					if (Propiedades.isFunctionNotFreeMarker(dto.getValor())) {
						propiedadMapper.crearFuncionNumerica(dto);
					}
					break;
				case Propiedades.FECHA_FUNCION_SQL:
					propiedadMapper.crearFuncionFecha(dto);
					break;
				case Propiedades.GENERA_DOCUMENTO_FUNCION_SQL:
					propiedadMapper.crearFuncionCampoGenerar(dto);
					break;
				case Propiedades.PLANTILLA_RENDER_ESPECIAL_SQL:
					propiedadMapper.crearFuncionCamposEspecialesPlantilla(dto);
					break;
				case Propiedades.DISPONIBILIDAD_FUNCION_SQL:
					propiedadMapper.crearFuncionParametros(dto);
					break;
				case Propiedades.FUNCION_SQL_VALIDAR_ANTES:
					propiedadMapper.crearFuncionPrevalidacion(dto);
					break;
				case Propiedades.TEMPLATE_MESSAGE_SQL:
				case Propiedades.HTML_DOCUMENT_SQL:
				case Propiedades.VINCULO_VALIDATE_PREVIOUS_SQL:
				case Propiedades.FUNCION_SQL_NEW_ANTES:
					if (Propiedades.isFunctionNotFreeMarker(dto.getValor())) {
						propiedadMapper.crearFuncionPrevalidacionReturnString(dto);
					}
					break;
				case Propiedades.FUNCION_SQL_PREVALIDATE_API:
					if (Propiedades.isFunctionNotFreeMarker(dto.getValor())) {
						propiedadMapper.crearFuncionPrevalidateAPI(dto);
					}
					break;
				default:
					propiedadMapper.crearFuncion(dto);
					break;
				}
			}
			if (dto.getKey().compareTo(Propiedades.TEMPORIZADOR) == 0)
				propiedadMapper.crearFuncionFiltros(dto);
			// if (dto.getKey().compareTo(Propiedades.PLANTILLA_MONITOR) == 0)
			// createAccountService.call(dto.getValor(), dto.getCampo(), null);
		} catch (Exception e) {
			throw new ServerException(e.getMessage(), "Funcion de SQL : " + dto.getMotivo());
		}
		if (dto.getKey().compareTo(Propiedades.FILTRO) == 0)
			campoService.actualizarFiltros(dto.getCampo());
		if (dto.getKey().compareTo(Propiedades.DESCRIPCION) == 0)
			campoService.actualizarDescripcion(dto.getCampo(), dto.getValor());
		cacheService.clearProperties();
	}

	public PropiedadValorDefinidoDTO consultarValorDefinido(String tipo, String key) throws ServerException {
		PropiedadValorDefinidoFilterDTO valorDefinidoFilter = new PropiedadValorDefinidoFilterDTO();
		valorDefinidoFilter.setCodigo(key);
		valorDefinidoFilter.setOrigen(tipo);
		valorDefinidoFilter.setEstado(SharedConstants.STATE_ACTIVE);
		PropiedadValorDefinidoDTO valorDefinido = valorDefinidoService.consultaUnica(valorDefinidoFilter);
		if (valorDefinido == null)
			throw new ServerException("No se encontro la propiedad " + key + " del tipo " + tipo);
		return valorDefinido;
	}

	/*
	 * private void identificadorRol(PropiedadDTO dto) throws ServerException {
	 * RolAccesoDTO rol = rolService.consultaXId(dto.getValor()); if (rol == null) {
	 * identificadorPlantilla(dto); RolAccesoFilterDTO rolFilter = new
	 * RolAccesoFilterDTO(); rolFilter.setPlantilla(dto.getValor());
	 * rolFilter.setEstado(SharedConstants.STATE_ACTIVE); rol =
	 * rolService.consultaUnica(rolFilter); if (rol == null) throw new
	 * ServerException("No se encontro rol con Id, nombre o Codigo que concuerde con el Rol"
	 * ); } dto.setValor(rol.getLlaveTabla()); dto.setTexto(rol.getNombre()); }
	 */

	private void identificadorPlantilla(PropiedadDTO dto) throws ServerException {
		boolean createDocument = false;// Es una ayudita porque se creaban 2 veces los campos diferencias
		if (dto.getValor().compareTo("*") == 0) {
			if (dto.getKey().compareTo(Propiedades.PLANTILLA_ANULAR) == 0) {
				DocumentoPlantillaDTO plantilla = plantillaService.createDeleteTemplate(dto.getCampo(), "DELETE");
				dto.setValor(plantilla.getLlaveTabla());
			}
			if (dto.getKey().compareTo(Propiedades.PLANTILLA_ACTIVAR) == 0) {
				DocumentoPlantillaDTO plantilla = plantillaService.createDeleteTemplate(dto.getCampo(), "ACTIVATE");
				dto.setValor(plantilla.getLlaveTabla());
			}
			if (dto.getKey().compareTo(Propiedades.REPORT_MODULE_REFERENCE) == 0) {
				DocumentoPlantillaDTO plantilla = plantillaService.createReportTemplate(dto.getCampo());
				dto.setValor(plantilla.getLlaveTabla());
			}
			if (dto.getKey().compareTo(Propiedades.PLANTILLA_DIFERENCIAS) == 0) {
				DocumentoPlantillaDTO plantilla = plantillaService.createUpdateTemplate(dto.getCampo());
				dto.setValor(plantilla.getLlaveTabla());
				createDocument = true;
			}
		}

		DocumentoPlantillaDTO plantilla = buscarPlantilla(dto.getValor());
		if (plantilla == null)
			throw new ServerException(
					"No se encontro plantilla con Id, nombre o Codigo que concuerde." + dto.getValor());
		dto.setValor(plantilla.getLlaveTabla());
		dto.setTexto(plantilla.getNombre());
		dto.setCodigo(plantilla.getCodigo());

		if (!createDocument && dto.getKey().compareTo(Propiedades.PLANTILLA_DIFERENCIAS) == 0) {
			if (dto.getCampo().compareTo(plantilla.getLlaveTabla()) == 0) {
				throw new ServerException("No se puede crear la plantilla de diferencias para la misma plantilla");
			}
			List<DocumentoPlantillaCaracteristicaDTO> fields = campoService
					.listarCamposPlantillaConComplementos(dto.getCampo(), false);
			for (DocumentoPlantillaCaracteristicaDTO iCampo : fields) {
				if (Propiedades.obtenerParametro(iCampo, Propiedades.CAMPO_DIFERENCIAS) == null)
					campoService.createFieldDifference(iCampo, plantilla.getLlaveTabla());
			}
		}

		// ACtualizar el tipo padre
		if (dto.getKey().compareTo(Propiedades.PLANTILLA_ANULAR) == 0) {
			plantillaService.actualizarTipoPadre(plantilla.getLlaveTabla(), DocumentoPlantillaDTO.ANULACION,
					dto.getCampo());
		}
		if (dto.getKey().compareTo(Propiedades.PLANTILLA_ACTIVAR) == 0) {
			plantillaService.actualizarTipoPadre(plantilla.getLlaveTabla(), DocumentoPlantillaDTO.ACTIVACION,
					dto.getCampo());
		}
		if (dto.getKey().compareTo(Propiedades.PLANTILLA_DIFERENCIAS) == 0) {
			plantillaService.actualizarTipoPadre(plantilla.getLlaveTabla(), DocumentoPlantillaDTO.MODIFICACION,
					dto.getCampo());
		}

	}

	private DocumentoPlantillaDTO buscarPlantilla(String valor) throws ServerException {
		DocumentoPlantillaDTO plantilla = plantillaService.consultaXId(valor);
		if (plantilla == null) {// Consulto por nombre
			DocumentoPlantillaFilterDTO plantillaFilter = new DocumentoPlantillaFilterDTO();
			plantillaFilter.setCodigo(valor.toUpperCase());
			plantillaFilter.setEstado(SharedConstants.STATE_ACTIVE);
			plantilla = plantillaService.consultaUnica(plantillaFilter);
			if (plantilla == null) {// Consulto por codigo
				plantillaFilter = new DocumentoPlantillaFilterDTO();
				plantillaFilter.setEstado(SharedConstants.STATE_ACTIVE);
				plantillaFilter.setNombre(valor.toUpperCase());
				try {
					plantilla = plantillaService.consultaUnica(plantillaFilter);
				} catch (Exception e) {
					throw new ServerException(
							"Existen varias plantillas con el nombre " + valor.toUpperCase() + ". " + e.getMessage());
				}
			}
		}
		return plantilla;
	}

	private void volverTipoPrincipalPlantilla(PropiedadDTO bd) throws ServerException {
		String templateId = plantillaClasificada(bd);
		if (templateId == null)
			return;
		if (existeOtraPropiedadClasificacionActiva(bd.getKey(), bd.getPropiedadValor(), templateId))
			return;
		DocumentoPlantillaDTO plantilla = plantillaService.consultaXId(templateId);
		if (plantilla != null) {
			plantillaService.actualizarTipoPadre(plantilla.getLlaveTabla(), DocumentoPlantillaDTO.PRINCIPAL,
					plantilla.getProceso());
		}
	}

	private String plantillaClasificada(PropiedadDTO bd) {
		if (bd.getKey() == null)
			return null;
		if (bd.getKey().compareTo(Propiedades.PLANTILLA_TIPO_REPORTE) == 0
				|| bd.getKey().compareTo(Propiedades.PLANTILLA_TIPO_ROL) == 0)
			return bd.getCampo();
		if (bd.getKey().compareTo(Propiedades.PLANTILLA_ANULAR) == 0
				|| bd.getKey().compareTo(Propiedades.PLANTILLA_ACTIVAR) == 0
				|| bd.getKey().compareTo(Propiedades.PLANTILLA_DIFERENCIAS) == 0)
			return bd.getValor();
		return null;
	}

	private boolean existeOtraPropiedadClasificacionActiva(String key, String propiedadValor, String templateId)
			throws ServerException {
		PropiedadFilterDTO filtro = new PropiedadFilterDTO();
		filtro.setTipo(PropiedadValorDefinidoDTO.PLANTILLA);
		filtro.setEstado(SharedConstants.STATE_ACTIVE);
		filtro.setPropiedadValor(propiedadValor);
		if (key.compareTo(Propiedades.PLANTILLA_TIPO_REPORTE) == 0
				|| key.compareTo(Propiedades.PLANTILLA_TIPO_ROL) == 0) {
			filtro.setCampo(templateId);
		} else {
			filtro.setValor(templateId);
		}
		List<PropiedadDTO> propiedades = listarConsulta(filtro);
		return propiedades != null && !propiedades.isEmpty();
	}

	public List<PropiedadDTO> obtenerPropiedadesRelacionadasPlantilla(String plantilla) throws ServerException {
		if (plantilla == null)
			return new ArrayList<PropiedadDTO>();
		PropiedadFilterDTO filtro = new PropiedadFilterDTO();
		filtro.setEstado(SharedConstants.STATE_ACTIVE);
		filtro.setValor(plantilla);
		filtro.setPaginacionRegistroFinal(5000);
		List<PropiedadDTO> propiedades = listarConsulta(filtro);
		return (propiedades == null) ? new ArrayList<PropiedadDTO>() : propiedades;
	}

	public String describirPropiedadRelacionada(PropiedadDTO propiedad) throws ServerException {
		if (propiedad == null)
			return "";
		String descripcion = "Propiedad: " + propiedad.getNombre();
		if (propiedad.getKey() != null)
			descripcion = descripcion + " (" + propiedad.getKey() + ")";
		if (propiedad.getTipo() == null || propiedad.getCampo() == null)
			return descripcion;
		if (propiedad.getTipo().compareTo(PropiedadValorDefinidoDTO.PLANTILLA) == 0
				|| propiedad.getTipo().compareTo(PropiedadValorDefinidoDTO.CAMPO) == 0
				|| propiedad.getTipo().compareTo(PropiedadValorDefinidoDTO.REPORTE) == 0)
			return descripcion + getLocationError(propiedad.getTipo(), propiedad.getCampo());
		return descripcion + " " + ubicarPropiedad(propiedad);
	}

	private boolean identificadorCampo(PropiedadDTO dto) throws ServerException {
		DocumentoPlantillaCaracteristicaDTO campo = null;
		if (dto.getValor().compareTo("*") == 0) {// Si viene en cero se crea el campo
			switch (dto.getKey()) {
			case Propiedades.DESCRIPCION: {
				dto.setValor(campoService.crearCampoNombre(dto.getCampo()));
				break;
			}
			case Propiedades.TOTAL: {
				dto.setValor(campoService.crearCampoValor(dto.getCampo()));
				break;
			}
			case Propiedades.CONSECUTIVO: {
				dto.setValor(campoService.crearCampoIdentificacion(dto.getCampo()));
				break;
			}
			case Propiedades.CORREO_ROL: {
				dto.setValor(campoService.crearCampoCorreo(dto.getCampo()));
				break;
			}
			case Propiedades.CELULAR_ROL: {
				dto.setValor(campoService.crearCampoTelefono(dto.getCampo()));
				break;
			}
			case Propiedades.FECHA: {
				dto.setValor(campoService.crearCampoTiempoReporte(dto.getCampo(), false));
				break;
			}
			default: {
				throw new ServerException("Este campo no tiene opcion de crear el campo");
			}
			}
		}
		if (campo == null)
			campo = campoService.consultaXId(dto.getValor());
		// Si es actualizar valido por el id
		if (campo == null) {
			String plantillaId = null;
			if (dto.getTipo().compareTo(PropiedadValorDefinidoDTO.CAMPO) == 0) {
				if (dto.getKey().compareTo(Propiedades.DEPENDE) == 0
						|| dto.getKey().compareTo(Propiedades.MODIFICAR_CAMPO) == 0
						|| dto.getKey().compareTo(Propiedades.INFORMATIVE_DATA) == 0
						|| dto.getKey().compareTo(Propiedades.PRODUCTOS_FUNCION_CAMPO) == 0
						|| dto.getKey().compareTo(Propiedades.RELACIONAR_DOCUMENTOS) == 0
						|| dto.getKey().compareTo(Propiedades.DISPONIBILIDAD_CROQUIS) == 0
						|| dto.getKey().compareTo(Propiedades.UPDATE_INFORMATIVE_FIELD) == 0
						|| dto.getKey().compareTo(Propiedades.FECHA_MAXIMA_CAMPO) == 0
						|| dto.getKey().compareTo(Propiedades.FECHA_MINIMA_CAMPO) == 0
						|| dto.getKey().compareTo(Propiedades.RETIRAR_DOCUMENTOS) == 0
						|| dto.getKey().compareTo(Propiedades.PRODUCTOS_TERCERO) == 0) {
					DocumentoPlantillaCaracteristicaDTO filtro = campoService.consultaXId(dto.getCampo());
					if (filtro == null) {
						throw new ServerException("Este campo no tiene configurada la plantilla");
					}

					plantillaId = filtro.getNodoSuperior();

				} else {

					switch (dto.getKey()) {
					case Propiedades.CAMPO_DIFERENCIAS: {
						// Obtengo la plantilla para que la busqueda sea correcta
						PropiedadDTO filtroPlantilla = getPropertyDifferenceTemplate(
								campoService.consultaXId(dto.getCampo()).getNodoSuperior());
						if (filtroPlantilla == null)
							throw new ServerException(
									"Este campo no tiene una plantilla de diferencias y validar el campo.\nValor : "
											+ dto.getValor());
						plantillaId = filtroPlantilla.getValor();
						break;
					}
					default: {
						// Obtengo la plantilla para que la busqueda sea correcta
						PropiedadFilterDTO filtro = new PropiedadFilterDTO();
						filtro.setTipo(PropiedadValorDefinidoDTO.CAMPO);
						filtro.setCampo(dto.getCampo());
						filtro.setPropiedadValor("PROP_19");
						filtro.setEstado(SharedConstants.STATE_ACTIVE);
						PropiedadDTO filtroPlantilla = consultaUnica(filtro);
						if (filtroPlantilla == null)
							throw new ServerException(
									"Este campo no tiene una fuente de datos para obtener la plantilla y validar el campo.\nValor : "
											+ dto.getValor() + "\nMotivo: " + dto.getMotivo());
						plantillaId = filtroPlantilla.getValor();
					}
					}
				}

			}
			if (dto.getTipo().compareTo(PropiedadValorDefinidoDTO.PLANTILLA) == 0) {
				switch (dto.getKey()) {
				case Propiedades.PRODUCTO_CAMPO_VALOR_MINIMO:
				case Propiedades.PRODUCTO_CAMPO_VALOR_UNITARIO:
				case Propiedades.PRODUCTO_CAMPO_CANTIDAD:
				case Propiedades.PRODUCTO_CAMPO_TOTAL: {
					// Obtengo la plantilla para que la busqueda sea correcta
					PropiedadDTO filtroPlantilla = getProductTemplate(dto.getCampo());
					if (filtroPlantilla == null)
						throw new ServerException(
								"Este campo no tiene una plantilla de TIPO PRODCTO FORMULARIO DETALLADO.\nValor : "
										+ dto.getValor() + "\nMotivo: " + dto.getMotivo());
					plantillaId = filtroPlantilla.getValor();
					break;
				}
				default: {
					plantillaId = dto.getCampo();
					break;
				}
				}
			}

			if (dto.getTipo().compareTo(PropiedadValorDefinidoDTO.TRANSICION) == 0)
				plantillaId = transicionService.consultaXId(dto.getCampo()).getPlantilla();
			if (plantillaId == null)
				throw new ServerException("Se va validar un campo pero no se identifica el id de la plantilla");
			DocumentoPlantillaDTO plantilla = plantillaService.consultaXId(plantillaId);
			if (plantilla == null) {
				ProductoDTO producto = productoService.consultaXId(plantillaId);
				if (producto == null) {
					throw new ServerException("ID de la plantilla configurado en el campo no es valido");
				}

				throw new ServerException("El campo " + dto.getTexto() + " no fue reconocido en el producto "
						+ producto.getNombre() + "\nKey : " + dto.getKey() + "\nValue Code : " + dto.getValor());

			}
			// VAlido por el nombre
			DocumentoPlantillaCaracteristicaFilterDTO campoFilter = new DocumentoPlantillaCaracteristicaFilterDTO();
			campoFilter.setNombre(dto.getValor().toUpperCase());
			campoFilter.setNodoSuperior(plantilla.getLlaveTabla());
			campoFilter.setEstado(SharedConstants.STATE_ACTIVE);
			campo = campoService.consultaUnica(campoFilter);
			if (campo == null) {
				campoFilter = new DocumentoPlantillaCaracteristicaFilterDTO();
				campoFilter.setCodigo(dto.getValor().toUpperCase());
				campoFilter.setNodoSuperior(plantilla.getLlaveTabla());
				campoFilter.setEstado(SharedConstants.STATE_ACTIVE);
				campo = campoService.consultaUnica(campoFilter);
				if (campo == null)
					throw new ServerException("El campo " + dto.getTexto() + " no fue reconocido en la plantilla "
							+ plantilla.getNombre() + "\nKey : " + dto.getKey() + "\nValue : " + dto.getValor());
			}
		}
		dto.setValor(campo.getLlaveTabla());
		dto.setTexto(campo.getNombre());
		dto.setCodigo(campo.getCodigo());
		return false;
	}

	public PropiedadDTO getPropertyDifferenceTemplate(String templateId) throws ServerException {
		PropiedadFilterDTO filtro = new PropiedadFilterDTO();
		filtro.setTipo(PropiedadValorDefinidoDTO.PLANTILLA);
		filtro.setCampo(templateId);
		filtro.setPropiedadValor("PROP_242");
		filtro.setEstado(SharedConstants.STATE_ACTIVE);
		return consultaUnica(filtro);
	}

	public PropiedadDTO getProductTemplate(String templateId) throws ServerException {
		PropiedadFilterDTO filtro = new PropiedadFilterDTO();
		filtro.setTipo(PropiedadValorDefinidoDTO.PLANTILLA);
		filtro.setCampo(templateId);
		filtro.setPropiedadValor("PROP_266");
		filtro.setEstado(SharedConstants.STATE_ACTIVE);
		return consultaUnica(filtro);
	}

	public PropiedadDTO getPropertyDifferenceField(String field) throws ServerException {
		PropiedadFilterDTO filtro = new PropiedadFilterDTO();
		filtro.setTipo(PropiedadValorDefinidoDTO.CAMPO);
		filtro.setCampo(field);
		filtro.setPropiedadValor("PROP_243");
		filtro.setEstado(SharedConstants.STATE_ACTIVE);
		PropiedadDTO filtroPlantilla = consultaUnica(filtro);
		return filtroPlantilla;
	}

	private void identificadorProducto(PropiedadDTO dto) throws ServerException {
		ProductoDTO producto = productoService.consultaXId(dto.getValor());
		if (producto == null) {
			producto = productoService.filtrarPorCodigo(dto.getValor());
			if (producto == null)
				throw new ServerException("No se encontro un producto con nombre o Codigo que concuerde");
		}
		dto.setValor(producto.getLlaveTabla());
		dto.setTexto(producto.getNombre());
		dto.setCodigo(producto.getCodigo());
	}

	private void identificadorCatalogo(PropiedadDTO dto) throws ServerException {
		CatalogDTO catalog = catalogService.getById(dto.getValor());
		if (catalog == null) {
			CatalogFilterDTO filter = new CatalogFilterDTO();
			filter.setCode(dto.getValor().toUpperCase());
			catalog = catalogService.getOne(filter);
			if (catalog == null)
				throw new ServerException("No se encontro un catalogo con nombre o Codigo que concuerde");
		}
		if (catalog.getState().compareTo(SharedConstants.STATE_ACTIVE) != 0)
			throw new ServerException("El catalogo no se encuentra ACTIVO");
		dto.setValor(catalog.getKey());
		dto.setTexto(catalog.getName());
		dto.setCodigo(catalog.getCode());
	}

	private void identificadorUsuario(PropiedadDTO dto) throws ServerException {
		if (dto.getValor().compareTo("*") == 0)
			return;
		UsuarioDTO usuario = usuarioService.consultaXId(dto.getValor());
		if (usuario == null) {
			UsuarioFilterDTO usuarioFilter = new UsuarioFilterDTO();
			usuarioFilter.setIdentificacion(dto.getValor());
			usuarioFilter.setEstado(SharedConstants.STATE_ACTIVE);
			usuario = usuarioService.consultaUnica(usuarioFilter);
			if (usuario == null) {// Consulto por codigo
				usuarioFilter = new UsuarioFilterDTO();
				usuarioFilter.setNombre(dto.getValor().toUpperCase());
				usuarioFilter.setEstado(SharedConstants.STATE_ACTIVE);
				usuario = usuarioService.consultaUnica(usuarioFilter);
				if (usuario == null)
					throw new ServerException("No se encontro usuario con Id, nombre o Codigo que concuerde");
			}
		}
		dto.setValor(usuario.getLlaveTabla());
		dto.setTexto(usuario.getNombre());
		dto.setCodigo(usuario.getIdentificacion());
	}

	private void identificadorTarifario(PropiedadDTO dto) throws ServerException {
		TarifarioDTO tarifario = tarifarioService.getById(dto.getValor());
		if (tarifario == null) {
			TarifarioFilterDTO tarifarioFilter = new TarifarioFilterDTO();
			tarifarioFilter.setNombre(dto.getValor().toUpperCase());
			tarifarioFilter.setState(SharedConstants.STATE_ACTIVE);
			tarifario = tarifarioService.getOne(tarifarioFilter);
			if (tarifario == null)
				throw new ServerException(
						"No se encontro catalogo con Id, nombre o Codigo que concuerde cone el tarifario");
		}
		dto.setValor(tarifario.getKey());
		dto.setTexto(tarifario.getNombre());

	}

	private void identificadorReporte(PropiedadDTO dto) throws ServerException {
		ReporteBaseDTO reporte = reporteService.consultaXId(dto.getValor());
		if (reporte == null) {
			ReporteBaseFilterDTO reporteFilter = new ReporteBaseFilterDTO();
			reporteFilter.setCodigo(dto.getValor().toUpperCase());
			// Busco los activos porque los que son subreportes no se muestran
			reporteFilter.setEstado(SharedConstants.STATE_ACTIVE);
			reporte = reporteService.consultaUnica(reporteFilter);

			if (reporte == null) {// Consulto por codigo
				reporteFilter = new ReporteBaseFilterDTO();
				reporteFilter.setNombre(dto.getValor().toUpperCase());
				reporteFilter.setEstado(SharedConstants.STATE_ACTIVE);
				try {
					reporte = reporteService.consultaUnica(reporteFilter);
				} catch (Exception e) {
					throw new ServerException("Existen varios reportes con nombre " + dto.getValor().toUpperCase()
							+ ". " + e.getMessage());
				}
				if (reporte == null)
					throw new ServerException("No se encontro reporte con Id, nombre o Codigo que concuerde "
							+ dto.getValor().toUpperCase());
			}
		}
		dto.setValor(reporte.getLlaveTabla());
		dto.setTexto(reporte.getNombre());
		dto.setCodigo(reporte.getCodigo());
	}

	private void identificadorEstadoReporte(PropiedadDTO dto) throws ServerException {
		ProcesoEstadoDTO estado = estadoService.consultaXId(dto.getValor());
		if (estado == null) {
			ReporteBaseDTO reporte = reporteService.consultaXId(dto.getCampo());
			if (reporte == null)
				throw new ServerException("Revisa porque esta propiedad no pertenece a un reporte");
			DocumentoPlantillaDTO plantilla = plantillaService.consultaXId(reporte.getNodoSuperior());
			if (plantilla == null)
				throw new ServerException(
						"Revisa porque el reporte " + reporte.getNombre() + " no esta asociado a una plantilla");
			ProcesoEstadoFilterDTO estadoFiltro = new ProcesoEstadoFilterDTO();
			estadoFiltro.setNodoSuperior(plantilla.getProceso());
			estadoFiltro.setNombre(dto.getValor().toUpperCase());
			estadoFiltro.setEstado(SharedConstants.STATE_ACTIVE);
			estado = estadoService.consultaUnica(estadoFiltro);
			if (estado == null) {
				ProcesoDTO proceso = procesoService.consultaXId(plantilla.getProceso());
				if (proceso == null) {
					throw new ServerException("Comienza revisando el proceso de la plantilla del reporte");
				}

				throw new ServerException("No se encontro estado con el nombre " + dto.getValor() + " en el proceso "
						+ proceso.getNombre());

			}
		}
		dto.setValor(estado.getLlaveTabla());
		dto.setTexto(estado.getNombre());
		dto.setCodigo(estado.getCodigo());
	}

	private boolean identificadorPlantillasGestion(PropiedadDTO dto) throws ServerException {
		if (dto.getValor().compareTo("TODOS") == 0)
			dto.setValor("*");// Esto es para evitar error al copiar
		if (dto.getValor().compareTo("PUENTE") == 0)
			dto.setValor("+");// Esto es para evitar error al copiar
		if (dto.getValor().compareTo("*") == 0) {
			dto.setTexto("TODOS");
		} else {
			if (dto.getValor().compareTo("+") == 0) {
				dto.setTexto("PUENTE");
			} else {
				dto.setTexto(null);
				String[] plantillas = dto.getValor().split(";");
				String valorFinal = null;
				for (String iPlantilla : plantillas) {
					DocumentoPlantillaDTO filtro = buscarPlantilla(iPlantilla);
					if (filtro == null)
						throw new ServerException(
								"Codigo de la plantilla configurado en el campo no es valido.\nNombre : " + iPlantilla
										+ "\nPropiedad : " + dto.getKey());
					if (dto.getTexto() == null) {
						dto.setTexto(filtro.getNombre());
						valorFinal = filtro.getCodigo();
					} else {
						dto.setTexto(dto.getTexto() + ";" + filtro.getNombre());
						valorFinal = valorFinal + ";" + filtro.getCodigo();
					}
				}
				dto.setValor(valorFinal);
			}
		}
		return false;
	}

	private void identificarColor(PropiedadDTO dto) throws ServerException {
		if (dto.getValor().length() != 7)
			throw new ServerException("El color debe tener 7 caracteres y el primero es #");
		if (!dto.getValor().startsWith("#"))
			throw new ServerException("El color debe tener 7 caracteres y el primero es #");
	}

	private boolean validar(PropiedadDTO dto) throws ServerException {
		if(dto.getValor()==null)throw new ServerException("Debes registrar un valor");
		switch (dto.getKey()) {
		case Propiedades.PROCESO_ACCIONES:
		case Propiedades.PLANTILLA_AUXILIAR:
		case Propiedades.API_NEW_DOCUMENT:
		case Propiedades.API_SECONDARY_DOCUMENT:
		case Propiedades.PLANTILLA_DIFERENCIAS:
		case Propiedades.REPORT_MODULE_REFERENCE:
		case Propiedades.COVERAGE_TEMPLATE:
		case Propiedades.TIPO_PRODUCTO_FORMULARIO_DETALLADO:
		case Propiedades.PLANTILLA_NUEVO_USUARIO:
		case Propiedades.PLANTILLA_ACTIVAR:
		case Propiedades.VINCULO_DATA:
		case Propiedades.VINCULO_DELETE:
		case Propiedades.TEMPLATE_VOUCHER:
		case Propiedades.PLANTILLA_ANULAR:
		case Propiedades.INDICADOR_TEMPLATE_ACTION:
		case Propiedades.DETALLE_CATEGORIA: {
			identificadorPlantilla(dto);
			break;
		}
		case Propiedades.PROCESO_GESTIONAR_ESTADOS: {
			identificadorPlantillasGestion(dto);
			break;
		}
		case Propiedades.UPDATE_INFORMATIVE_FIELD:
		case Propiedades.CAMPO_DIFERENCIAS:
		case Propiedades.DISPONIBILIDAD_CROQUIS:
		case Propiedades.MODIFICAR_CAMPO:
		case Propiedades.DEPENDE:
		case Propiedades.FECHA_MAXIMA_CAMPO:
		case Propiedades.FECHA_MINIMA_CAMPO:
		case Propiedades.GENERA_DOCUMENTO_CAMPO:
		case Propiedades.GENERA_DOCUMENTO_CAMPO_FROM_EXPEDIENTE:
		case Propiedades.GENERA_DOCUMENTO_DEL_RESULTADO_ITERACION:
		case Propiedades.GENERA_DOCUMENTO_CAMPO_FROM_GENERADOR:
		case Propiedades.RELACIONAR_DOCUMENTOS:
		case Propiedades.RETIRAR_DOCUMENTOS:
		case Propiedades.PLANTILLA_CARGA_MASIVA_MULTIPLE:
		case Propiedades.TERCERO:
		case Propiedades.PERMISO_PLANTILLA_INICIO_RAPIDO:
		case Propiedades.DESCRIPCION:
		case Propiedades.CAMPO_EVIDENCIA:
		case Propiedades.TOTAL:
		case Propiedades.CONSECUTIVO:
		case Propiedades.FECHA:
		case Propiedades.PLANTILLA_FECHA_FINAL:
		case Propiedades.PLANTILLA_FECHA_INICIO:
		case Propiedades.PLANTILLA_IMAGEN:
		case Propiedades.RESPONSABLE:
		case Propiedades.INFORMATIVE_DATA:
		case Propiedades.CUENTA_SOBREGIRO:
		case Propiedades.PRODUCTOS_FUNCION_CAMPO:
		case Propiedades.PRODUCTOS_TERCERO:
		case Propiedades.PRODUCTO_CAMPO_VALOR_MINIMO:
		case Propiedades.PRODUCTO_CAMPO_VALOR_UNITARIO:
		case Propiedades.PRODUCTO_CAMPO_CANTIDAD:
		case Propiedades.PRODUCTO_CAMPO_TOTAL:
		case Propiedades.PERMISO_PLANTILLA_CAMPO_FILTRO:
		case Propiedades.CELULAR_ROL:
		case Propiedades.CORREO_ROL: {
			return identificadorCampo(dto);
		}
		case Propiedades.PROCESO_VALOR: {
			identificadorValorProceso(dto);
			break;
		}
		case Propiedades.PRODUCTO_PUESTO: {
			identificadorProducto(dto);
			break;
		}
		case Propiedades.REPORTE_ENCABEZADO:
		case Propiedades.REPORTE_PIE_PAGINA:
		case Propiedades.REPORTE_EXCEL:
		case Propiedades.P_SUBREPORT_:
		case Propiedades.MENSAJE_REPORTE:
		case Propiedades.REPORTE_ENCABEZADO_EXCEL: {
			identificadorReporte(dto);
			break;
		}
		case Propiedades.REP_VISIBLE_STATE: {
			identificadorEstadoReporte(dto);
			break;
		}
		case Propiedades.REPORTE_JRXML: {
			identificadorJRXML(dto);
			break;
		}
		case Propiedades.REPORTE_IMAGEN: {
			vaildarBase64(dto);
			break;
		}
		case Propiedades.MENSAJE:
		case Propiedades.API_AUTHENTICATION:
		case Propiedades.API_BASE:
		case Propiedades.API_TRANSACCION:
		case Propiedades.API: {
			identificadorApi(dto);
			break;
		}
		case Propiedades.MENSAJE_DESTINATARIO:
		case Propiedades.PUBLIC_USER:
		case Propiedades.ESTADO_ASIGNAR: {
			identificadorUsuario(dto);
			break;
		}
		case Propiedades.COLOR: {
			identificarColor(dto);
			break;
		}

		case Propiedades.DETALLE_TARIFARIO: {
			identificadorTarifario(dto);
			break;
		}
		case Propiedades.PERMISO_PLANTILLA_MODIFICAR: {
			validateTemplateDifference(dto);
			break;
		}
		case Propiedades.PERIODO_LIMPIEZA_HISTORICO:
		case Propiedades.TEMPORIZADOR: {
			validarTemporizador(dto);
			break;
		}
		case Propiedades.API_ACCOUNT_CATALOG: {
			identificadorCatalogo(dto);
			break;
		}
		}
		return false;
	}

	private void validateTemplateDifference(PropiedadDTO dto) throws ServerException {
		if (getPropertyDifferenceTemplate(dto.getCampo()) == null)
			guardar(Propiedades.crearParametro(PropiedadValorDefinidoDTO.PLANTILLA, dto.getCampo(),
					Propiedades.PLANTILLA_DIFERENCIAS, "*"));
		try {
			List<PropiedadDTO> pendientes = propiedadMapper.getTemplateWithoutUpdate();
			if (pendientes == null || pendientes.isEmpty())
				return;
			for (PropiedadDTO propiedadDTO : pendientes) {
				guardar(Propiedades.crearParametro(PropiedadValorDefinidoDTO.PLANTILLA, propiedadDTO.getCampo(),
						Propiedades.PLANTILLA_DIFERENCIAS, "*"));
			}
		} catch (BindingException ex) {
			throw new ServerException(ex.getMessage());
		} catch (Exception e) {
			throw new ServerException(e.getCause().getMessage());
		}
	}

	private void validarTemporizador(PropiedadDTO dto) throws ServerException {
		if (dto.getFechaInicial() == null)
			dto.setFechaInicial(new Date());
		if (dto.getTexto() == null)
			throw new ServerException(
					"Cuando registras una propiedad de temporizador debes colocar en el texto la clave de tiempo de repeticion. Observa la ayuda");
	}

	private void identificadorApi(PropiedadDTO dto) throws ServerException {

		WebServiceDTO bd = apiService.consultaXId(dto.getValor());
		// Si es actualizar valido por el id
		if (bd == null) {
			WebServiceFilterDTO bdFilter = new WebServiceFilterDTO();
			bdFilter.setFiltroParametro(dto.getValor().toUpperCase());
			bdFilter.setEstado(SharedConstants.STATE_ACTIVE);
			bd = apiService.consultaUnica(bdFilter);
			if (bd == null) {
				throw new ServerException("El api " + dto.getValor().toUpperCase()
						+ " no fue reconocido para la propiedad " + dto.getKey());
			}
		}
		dto.setValor(bd.getLlaveTabla());
		dto.setTexto(bd.getNombre());
		dto.setCodigo(bd.getCodigo());
	}

	public void validarFuncionConsultandoPropiedad(BasicParamDTO dto, String documento, String modificador)
			throws ServerException {
		List<PropiedadDTO> validaciones = Propiedades.obtenerVariosParametro(dto, Propiedades.FUNCION_SQL_VALIDAR);
		if (validaciones == null || validaciones.isEmpty())
			return;
		for (PropiedadDTO pPropiedad : validaciones) {
			validarFuncion(pPropiedad, documento, modificador);
		}
	}

	public String templateNotifications(String pPropertyId, List<PedidoVentaCaracteristicaDTO> campos, String documento)
			throws ServerException {
		String _result = null;
		try {
			_result = propiedadMapper.funcionPrevalidacionPlantillaReturnString(D3Utils.formatFunction(pPropertyId),
					documento, SessionContext.getCurrentToken(), campos);
		} catch (Exception e) {
			throw new ServerException(e.getMessage());
		}
		if (_result.compareTo("OK") == 0)
			_result = null;
		return _result;
	}

	public void prevalidate(BasicParamDTO dto, List<PedidoVentaCaracteristicaDTO> campos, String documento)
			throws ServerException {
		List<PropiedadDTO> validaciones = Propiedades.obtenerVariosParametro(dto,
				Propiedades.FUNCION_SQL_VALIDAR_ANTES);
		if (validaciones == null || validaciones.isEmpty())
			return;
		for (PropiedadDTO pPropiedad : validaciones) {
			try {
				propiedadMapper.funcionPrevalidacionPlantilla(D3Utils.formatFunction(pPropiedad.getLlaveTabla()),
						documento, SessionContext.getCurrentToken(), campos);
			} catch (Exception e) {
				throw new ServerException(e.getMessage());
			}
		}
	}

	// Esto es importante para que cuando falle la transaccion no se bloquee
	// https://medium.com/geekculture/spring-transactional-rollback-handling-741fcad043c6
	@Transactional(value = "transactionManager", propagation = Propagation.REQUIRES_NEW)
	public String prevalidateAPI(BasicParamDTO dto, String document, String editor, String extractions) {
		List<PropiedadDTO> validaciones = Propiedades.obtenerVariosParametro(dto,
				Propiedades.FUNCION_SQL_PREVALIDATE_API);
		if (validaciones == null || validaciones.isEmpty())
			return null;
		for (PropiedadDTO pPropiedad : validaciones) {
			try {
				String extractionsWithEnd = extractions;
				if (extractionsWithEnd != null)
					extractionsWithEnd = extractionsWithEnd + ";;";
				if (Propiedades.isFunctionNotFreeMarker(pPropiedad.getValor())) {
					propiedadMapper.funcionPrevalidateAPI(D3Utils.formatFunction(pPropiedad.getLlaveTabla()), document,
							editor, extractionsWithEnd);
				} else {
					String parameters = extractionsWithEnd;
					String _result = templatesService.generateOutputFile(pPropiedad.getValor(), parameters);
					if (_result != null && _result.isEmpty())
						return null;
					return _result;
				}
			} catch (Exception se) {
				if (se.getCause() != null) {
					return se.getCause().getMessage();
				}
				return se.getMessage();

			}
		}
		return null;
	}

	public void validarFuncion(PropiedadDTO dto, String documento, String modificador) throws ServerException {
		String respuestaValidacion = null;
		try {
			respuestaValidacion = propiedadMapper.funcionAsignacion(D3Utils.formatFunction(dto.getLlaveTabla()),
					documento, modificador, SessionContext.getCurrentToken());
		} catch (Exception e) {
			throw new ServerException(e.getMessage(), " Propiedad : " + dto.getNombre());
		}
		if (respuestaValidacion == null)
			throw new ServerException("El resultado ha sido nulo de la validacion");
		if (respuestaValidacion.compareTo("S") != 0)
			throw new ServerException(respuestaValidacion);
	}

	public String validarFuncionSQL2(PropiedadDTO dto, String template, String token) throws ServerException {
		String respuestaValidacion = null;
		try {
			respuestaValidacion = propiedadMapper.funcionPrevalidacionPlantillaReturnString(
					D3Utils.formatFunction(dto.getLlaveTabla()), template, token, null);
		} catch (UncategorizedSQLException e) {
			throw new ServerException(e.getLocalizedMessage());
		} catch (Exception e) {
			throw new ServerException(e.getMessage());
		}
		return respuestaValidacion;

	}

	public boolean canCreateFielVinculo(PropiedadDTO pProperty, List<PedidoVentaCaracteristicaDTO> campos,
			String documento) throws ServerException {
		String _result = null;
		try {
			if (Propiedades.isFunctionNotFreeMarker(pProperty.getValor())) {
				_result = propiedadMapper.funcionPrevalidacionPlantillaReturnString(
						D3Utils.formatFunction(pProperty.getLlaveTabla()), documento, SessionContext.getCurrentToken(),
						campos);
			} else {
				String parameters = "";
				if (campos != null) {
					for (PedidoVentaCaracteristicaDTO iPedidoVentaCaracteristicaDTO : campos) {
						if (iPedidoVentaCaracteristicaDTO.getCampoDTO() != null
								&& iPedidoVentaCaracteristicaDTO.getCampoDTO().getCodigo() != null
								&& iPedidoVentaCaracteristicaDTO.getValorText() != null)
							parameters = parameters + SharedConstants.PUNTO_COMA_DOBLE + "R_"
									+ iPedidoVentaCaracteristicaDTO.getCampoDTO().getCodigo() + SharedConstants.IGUAL
									+ iPedidoVentaCaracteristicaDTO.getValorText();
					}
				}
				_result = templatesService.generateOutputFile(pProperty.getValor(), parameters);
			}

		} catch (Exception e) {
			return false;
		}
		if (_result == null)
			throw new ServerException("En la validacion del campo vinculo para generarse obtienen un valor nulo");
		if (_result.compareToIgnoreCase(SharedConstants.OK) == 0)
			return true;
		if (_result.compareToIgnoreCase(SharedConstants.NO_STRING) == 0)
			return false;
		throw new ServerException(
				"En la validacion del campo vinculo para generarse obtienen un valor diferente a OK o a NO, el valor es :\n"
						+ _result);
	}

	public List<PropiedadDTO> copiarPropiedades(List<PropiedadDTO> propiedadedBase, String entidad)
			throws ServerException {
		List<PropiedadDTO> result = new ArrayList<PropiedadDTO>();// Existe otroparecido en helperjosn
		for (PropiedadDTO propiedadDTO : propiedadedBase) {
			boolean agregar = true;
			if (propiedadDTO.getKey().compareTo(Propiedades.TEMPORIZADOR) == 0)
				agregar = false; // Cuando copio esta propiedad queda mal y duplicada
			if (propiedadDTO.getKey().compareTo(Propiedades.PERIODO_LIMPIEZA_HISTORICO) == 0)
				agregar = false; // Cuando copio esta propiedad queda mal y duplicada
			if (propiedadDTO.getKey().compareTo(Propiedades.CAMPO_DIFERENCIAS) == 0)
				agregar = false; // Cuando copio esta propiedad queda mal y duplicada
			if (propiedadDTO.getKey().compareTo(Propiedades.PLANTILLA_DIFERENCIAS) == 0)
				agregar = false; // Cuando copio esta propiedad queda mal y duplicada
			if (propiedadDTO.getKey().compareTo(Propiedades.PERMISO_PLANTILLA_MODIFICAR) == 0)
				agregar = false; // Cuando copio esta propiedad se crea la plantilla de modificar y no es la idea
			if (propiedadDTO.getKey().compareTo(Propiedades.PLANTILLA_ANULAR) == 0)
				agregar = false; // CAsi siempre se borran estos permisos
			if (propiedadDTO.getKey().compareTo(Propiedades.PLANTILLA_ACTIVAR) == 0)
				agregar = false; // CAsi siempre se borran estos permisos
			if (agregar) {
				PropiedadDTO newPropiedad = new PropiedadDTO();
				newPropiedad.setCampo(entidad);
				// newPropiedad.setCodigo(propiedadDTO.getCodigo());
				newPropiedad.setKey(propiedadDTO.getKey());
				newPropiedad.setMotivo(propiedadDTO.getMotivo());
				// newPropiedad.setNecesario(propiedadDTO.getNecesario());
				newPropiedad.setNombre(propiedadDTO.getNombre());
				newPropiedad.setPropiedadValor(propiedadDTO.getPropiedadValor());
				newPropiedad.setTipo(propiedadDTO.getTipo());
				newPropiedad.setRol(propiedadDTO.getRol());
				newPropiedad.setUsuario(propiedadDTO.getUsuario());
				newPropiedad.setFechaInicial(propiedadDTO.getFechaInicial());
				newPropiedad.setFechaFinal(propiedadDTO.getFechaFinal());
				if (propiedadDTO.getKey().compareTo(Propiedades.REPORTE_IMAGEN) == 0
						|| propiedadDTO.getKey().compareTo(Propiedades.OPCIONES) == 0
						|| propiedadDTO.getKey().compareTo(Propiedades.API_CODE_REPLACE) == 0
						|| propiedadDTO.getKey().compareTo(Propiedades.API_CODE_ESPECIAL) == 0
						|| propiedadDTO.getKey().compareTo(Propiedades.API_EXTRACTION) == 0
						|| propiedadDTO.getKey().compareTo(Propiedades.BODEGA_MOVIMIENTO) == 0
						|| propiedadDTO.getKey().compareTo(Propiedades.API_EXTRACTION_NO_ERROR) == 0
						|| propiedadDTO.getKey().compareTo(Propiedades.API_EXTRACTION_TO_BASE_64) == 0) {
					newPropiedad.setTexto(propiedadDTO.getTexto());
					newPropiedad.setValor(propiedadDTO.getValor());
				} else {
					// Sucede que los campos de una plantilla los copiaba mal referenciados
					newPropiedad.setValor(propiedadDTO.getTexto());
					if (newPropiedad.getValor() == null) {
						newPropiedad.setValor(propiedadDTO.getValor());
					}
				}
				newPropiedad = guardar(newPropiedad);
				result.add(newPropiedad);
				relacionService.copyFromProperty(propiedadDTO.getLlaveTabla(), newPropiedad.getLlaveTabla(),
						propiedadDTO.getUsuarioCreacion(), false);
			}
		}
		return result;
	}

	private void identificadorValorProceso(PropiedadDTO dto) throws ServerException {
		if (dto.getValor().compareTo("1") == 0)
			return;
		if (dto.getValor().compareTo("2") == 0)
			return;
		if (dto.getValor().compareTo("0") == 0)
			return;
		identificadorCampo(dto);
	}

	private void identificadorJRXML(PropiedadDTO dto) throws ServerException {
		if (dto.getValor().contains("language=\"groovy\""))
			throw new ServerException("El lenguaje del reporte debe ser java.");
		int imageCount = StringUtils.countMatches(dto.getValor(), "<image ");
		if (imageCount != 0) {
			if (StringUtils.countMatches(dto.getValor(), "onErrorType=\"Blank\"") < imageCount)
				throw new ServerException(
						"Todas las imagenes del reporte deben tener la propiedad On Error Type con valor = Blank.");
			if (StringUtils.countMatches(dto.getValor(), "imageExpression><![CDATA[$") + StringUtils
					.countMatches(dto.getValor(), "imageExpression><![CDATA[new ByteArrayInputStream") < imageCount) {
				/*
				 * ReporteBaseDTO report = reporteService.consultaXId(dto.getCampo()); if
				 * (report.getVariables() != null &&
				 * report.getVariables().toUpperCase().contains("HTML")) { if
				 * (StringUtils.countMatches(dto.getValor(), "isLazy=\"true\"") < imageCount)
				 * throw new ServerException(
				 * "Todas las imagenes de un reporte deben tener la propiedad isLazy con valor = true."
				 * ); } else { // throw new ServerException( // "Todas las imagenes del reporte
				 * deben instanciarse como una propiedad REPORTE // IMAGEN en el reporte " // +
				 * report.getNombre() + " de la plantilla " + report.getPlantillaNombre()); }
				 */
			}
		}
		reportCacheService.clearCache();
	}

	private void vaildarBase64(PropiedadDTO dto) throws ServerException {
		int imageCount = StringUtils.countMatches(dto.getValor(), ",");
		if (imageCount != 1)
			throw new ServerException("Incluya la parte inicial del codigo base 64");
		if (dto.getTexto() == null || dto.getTexto().isEmpty())
			throw new ServerException("No olvides colocar el nombre del parametro");
	}

	public void actualizarValorPropiedad(String key, String name, String code) {
		PropiedadDTO filter = new PropiedadDTO();
		filter.setValor(key);
		filter.setTexto(name);
		filter.setCodigo(code);
		propiedadMapper.actualizarValorPropiedad(filter);
	}

	/*
	 * La uso en pedidoventa para listar los campos que se realacionan en un
	 * heredable de muchas plantillas lo empeza a usar en campo filtro para
	 * simplificar el paso de las propiedades
	 */
	public List<String> camposRelacionados(PropiedadDTO propiedad) throws ServerException {
		List<String> result = null;
		List<RelacionInternaDTO> relaciones = relacionService.relacionesPropiedad(propiedad.getLlaveTabla());
		if (relaciones == null || relaciones.isEmpty())
			return null;
		result = new ArrayList<String>();
		for (RelacionInternaDTO relacionInternaDTO : relaciones) {
			result.add(relacionInternaDTO.getCampo());
		}
		return result;
	}

	/*
	 * La uso para programar tareas automaticas
	 */
	public List<PropiedadDTO> consultarTemporizadoresPendientes() {
		return propiedadMapper.consultarTemporizadoresPendientes();
	}

	public List<PropiedadDTO> listarProductoSimplificar(List<ProductoDTO> productos) {
		if (productos == null || productos.isEmpty())
			return new ArrayList<PropiedadDTO>();
		return propiedadMapper.listarProductoSimplificado(productos);
	}

	public PropiedadDTO getByIdWithType(String llave) throws ServerException {
		if (llave == null)
			throw new ServerException("La llave del DTO se encuentra vacia. Propiedad");
		return propiedadMapper.getByIdWithType(llave);
	}

	public String ubicarPropiedad(PropiedadDTO propiedad) throws ServerException {
		if (propiedad == null || propiedad.getTipo() == null)
			throw new ServerException("Los datos de la propiedad estan nulos");
		switch (propiedad.getTipo()) {
		case PropiedadValorDefinidoDTO.API_SERVICE:
			return "SERVICIO API";
		case PropiedadValorDefinidoDTO.CAMPO:
			return "CAMPO";
		case PropiedadValorDefinidoDTO.ESTADO:
			return "ESTADO";
		case PropiedadValorDefinidoDTO.ORGANIZACION:
			return "ORGANIZACION";
		case PropiedadValorDefinidoDTO.PLANTILLA:
			DocumentoPlantillaDTO plantillaBD = plantillaService.consultaXId(propiedad.getCampo());
			return "PLANTILLA : " + plantillaBD.getNombre().toLowerCase();
		case PropiedadValorDefinidoDTO.PROCESO:
			return "PROCESO";
		case PropiedadValorDefinidoDTO.REPORTE:
			return "REPORTE";
		case PropiedadValorDefinidoDTO.TRANSICION:
			ProcesoTransicionDTO bdTR = transicionService.consultaXId(propiedad.getCampo());
			return "TRANSICION : " + bdTR.getNombre().toLowerCase() + " \n PROCESO: "
					+ bdTR.getNodoSuperiorNombre().toLowerCase() + " \nPLANTILLA : "
					+ bdTR.getPlantillaNombre().toLowerCase() + "\n\n";
		}
		return "";
	}

	public List<PropiedadDTO> clearResponseProperties(List<PropiedadDTO> pProperties) {
		if (pProperties == null)
			return new ArrayList<>();
		for (PropiedadDTO propiedadDTO : pProperties) {
			if (propiedadDTO.getKey().contains("SQL"))
				propiedadDTO.setValor("");
			propiedadDTO.setUsuario(null);
			propiedadDTO.setUsuarioExcluyente(null);
			propiedadDTO.setUsuarioExcluyenteNombre(null);
			propiedadDTO.setUsuarioNombre(null);
			propiedadDTO.setRol(null);
			propiedadDTO.setRolExcluyente(null);
			propiedadDTO.setRolExcluyenteNombre(null);
			propiedadDTO.setRolNombre(null);
			propiedadDTO.setUsuarioCreacion(null);
			propiedadDTO.setUsuarioEliminacion(null);
			propiedadDTO.setFechaDefinicion(null);
			propiedadDTO.setFechaEliminacion(null);
			propiedadDTO.setFechaFinal(null);
			propiedadDTO.setFechaInicial(null);
			propiedadDTO.setBloqueo(null);
		}
		return pProperties;
	}

	public void guardarEnCasoQueNoExista(PropiedadDTO dto) throws ServerException {
		// Lo copie de guardar depronto lo puedo refacorizar
		PropiedadFilterDTO existeFilter = new PropiedadFilterDTO();
		existeFilter.setCampo(dto.getCampo());
		if (dto.getPropiedadValor() == null)
			existeFilter.setPropiedadValor(consultarValorDefinido(dto.getTipo(), dto.getKey()).getLlaveTabla());
		existeFilter.setEstado(SharedConstants.STATE_ACTIVE);
		existeFilter.setKey(dto.getKey());
		existeFilter.setTipo(dto.getTipo());
		List<PropiedadDTO> _actualProperties = listarConsulta(existeFilter);
		if (_actualProperties == null || _actualProperties.isEmpty()) {
			guardar(dto);
		}
	}

	public boolean usuarioPermisosCompletos() throws ServerException {
		String user = SessionContext.getCurrentUser();
		if (user.compareTo("PROCESS") == 0)
			return true;
		return permisosCompletos(user);
	}

	public boolean usuarioPermisosAuditor() throws ServerException {
		String user = SessionContext.getCurrentUser();
		if (user.compareTo("PROCESS") == 0)
			return true;
		return permisosAuditor(user);
	}

	public boolean permisosCompletos(String user) throws ServerException {
		String _main = cacheService.getMainOrganization();
		return (cacheService.obtenerPropiedad(PropiedadValorDefinidoDTO.ORGANIZACION, _main, Propiedades.APP_ADMIN,
				user) != null);
	}

	// Esto toca unirlo con lo anterior lo estoy haciendo rapido
	public boolean permisosAuditor(String user) throws ServerException {
		String _main = cacheService.getMainOrganization();
		return (cacheService.obtenerPropiedad(PropiedadValorDefinidoDTO.ORGANIZACION, _main, Propiedades.APP_READER,
				user) != null);
	}

}