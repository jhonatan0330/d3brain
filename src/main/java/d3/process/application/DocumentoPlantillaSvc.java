package d3.process.application;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import d3.authorization.application.RolAccesoSvc;
import d3.authorization.domain.RolAccesoDTO;
import d3.authorization.domain.RolAccesoFilterDTO;
import d3.configuration.application.PropertyGetWithCacheService;
import d3.configuration.application.PropiedadSvc;
import d3.configuration.domain.PropiedadDTO;
import d3.configuration.domain.PropiedadValorDefinidoDTO;
import d3.document.application.field.Propiedades;
import d3.process.domain.DocumentoPlantillaCaracteristicaDTO;
import d3.process.domain.DocumentoPlantillaDTO;
import d3.process.domain.DocumentoPlantillaFilterDTO;
import d3.process.domain.ProcesoDTO;
import d3.process.domain.ProcesoEstadoDTO;
import d3.process.domain.ProcesoEstadoFilterDTO;
import d3.process.domain.ProcesoTransicionDTO;
import d3.process.domain.ProcesoTransicionFilterDTO;
import d3.process.domain.TemplateDTO;
import d3.process.infrastructure.DocumentoPlantillaMapper;
import d3.report.application.ReporteBaseSvc;
import d3.report.domain.ReporteBaseDTO;
import d3.shared.application.BasicSvc;
import d3.shared.application.D3Utils;
import d3.shared.application.SessionContext;
import d3.shared.application.SharedTokenService;
import d3.shared.domain.ServerException;
import d3.shared.domain.SharedConstants;
import jakarta.annotation.PostConstruct;

@Service("documentoPlantillaService")
public class DocumentoPlantillaSvc extends BasicSvc<DocumentoPlantillaDTO, DocumentoPlantillaFilterDTO> {

	private final DocumentoPlantillaMapper documentoPlantillaMapper;
	private final DocumentoPlantillaCaracteristicaSvc caracteristicaService;
	private final PropiedadSvc configuracionSvc;
	private final RolAccesoSvc rolService;
	private final ReporteBaseSvc reporteService;
	private final ProcesoSvc procesoService;
	private final ProcesoEstadoSvc estadoService;
	private final ProcesoTransicionSvc transicionService;
	private final PropertyGetWithCacheService cacheService;
	private final SharedTokenService sharedTokenService;

	public DocumentoPlantillaSvc(@Lazy DocumentoPlantillaMapper documentoPlantillaMapper,
			@Lazy DocumentoPlantillaCaracteristicaSvc caracteristicaService, @Lazy PropiedadSvc configuracionSvc,
			@Lazy RolAccesoSvc rolService, @Lazy ReporteBaseSvc reporteService, @Lazy ProcesoSvc procesoService,
			@Lazy ProcesoEstadoSvc estadoService, @Lazy ProcesoTransicionSvc transicionService,
			@Lazy PropertyGetWithCacheService cacheService, @Lazy SharedTokenService sharedTokenService) {
		this.documentoPlantillaMapper = documentoPlantillaMapper;
		this.caracteristicaService = caracteristicaService;
		this.configuracionSvc = configuracionSvc;
		this.rolService = rolService;
		this.reporteService = reporteService;
		this.procesoService = procesoService;
		this.estadoService = estadoService;
		this.transicionService = transicionService;
		this.cacheService = cacheService;
		this.sharedTokenService = sharedTokenService;
	}

	@Override
	public DocumentoPlantillaDTO consultaXId(String llave) throws ServerException {
		if (llave == null)
			throw new ServerException("La llave del DTO se encuentra vacia. DocumentoPlantilla");
		DocumentoPlantillaFilterDTO dto = new DocumentoPlantillaFilterDTO();
		dto.setLlaveTabla(llave);
		return documentoPlantillaMapper.consultar(dto);
	}

	@PostConstruct
	public void initIt() throws Exception {
		this.mapper = documentoPlantillaMapper;
	}

	@Override
	public DocumentoPlantillaDTO activar(DocumentoPlantillaDTO dto) throws ServerException {
		RolAccesoFilterDTO rolFilter = new RolAccesoFilterDTO();
		rolFilter.setPlantilla(dto.getLlaveTabla());
		rolFilter.setEstado(SharedConstants.STATE_INACTIVE);
		RolAccesoDTO rol = rolService.consultaUnica(rolFilter);
		if (rol != null)
			rolService.activar(rol);
		return super.activar(dto);
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public DocumentoPlantillaDTO actualizar(DocumentoPlantillaDTO dto) throws ServerException {
		DocumentoPlantillaDTO anterior = (dto.getLlaveTabla() == null) ? null : consultaXId(dto.getLlaveTabla());
		dto.setCodigo(D3Utils.formatFunction(dto.getCodigo()).toUpperCase());
		if(dto.getTipo().equals(DocumentoPlantillaDTO.PRINCIPAL) || dto.getTipo().equals(DocumentoPlantillaDTO.ROL) || dto.getTipo().equals(DocumentoPlantillaDTO.REPORTE))
			dto.setNodoSuperior(dto.getProceso());
		dto = super.actualizar(dto);
		if (anterior != null && anterior.getProceso() != null && dto.getProceso() != null
				&& !anterior.getProceso().equals(dto.getProceso()))
			documentoPlantillaMapper.actualizarProcesoPlantillasHijas(dto.getLlaveTabla(), dto.getProceso());
		configuracionSvc.actualizarValorPropiedad(dto.getLlaveTabla(), dto.getNombre(), dto.getCodigo());
		return dto;
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public DocumentoPlantillaDTO inactivar(DocumentoPlantillaDTO dto) throws ServerException {
		ProcesoTransicionFilterDTO validar = new ProcesoTransicionFilterDTO();
		validar.setEstado(SharedConstants.STATE_ACTIVE);
		validar.setPlantilla(dto.getLlaveTabla());
		List<ProcesoTransicionDTO> pUsados = transicionService.listarConsulta(validar);
		if (pUsados != null && !pUsados.isEmpty()) {
			String mensaje = "La plantilla se esta usando en las siguientes transiciones : \n";
			for (ProcesoTransicionDTO iUsado : pUsados) {
				mensaje = mensaje + "Proceso: " + iUsado.getNodoSuperiorNombre() + "  -> Transicion: " + iUsado.getNombre()
						+ "\n";
			}
			throw new ServerException(mensaje);
		}
		List<PropiedadDTO> pPropiedades = configuracionSvc.obtenerPropiedadesRelacionadasPlantilla(dto.getLlaveTabla());
		if (pPropiedades != null && !pPropiedades.isEmpty()) {
			String mensaje = "La plantilla se esta usando en las siguientes propiedades : \n";
			for (PropiedadDTO iPropiedad : pPropiedades) {
				mensaje = mensaje + configuracionSvc.describirPropiedadRelacionada(iPropiedad) + "\n";
			}
			throw new ServerException(mensaje);
		}
		RolAccesoFilterDTO rolFilter = new RolAccesoFilterDTO();
		rolFilter.setPlantilla(dto.getLlaveTabla());
		rolFilter.setEstado(SharedConstants.STATE_ACTIVE);
		RolAccesoDTO rol = rolService.consultaUnica(rolFilter);
		if (rol != null) {
			rolService.inactivar(rol);
		}
		return super.inactivar(dto);
	}

	public TemplateDTO obtenerCampos(TemplateDTO dto, boolean external)
			throws ServerException {
		if (dto == null)
			return null;
		dto.setCaracteristicas(
				caracteristicaService.listarCamposPlantillaConComplementos(dto.getLlaveTabla(),  external));
		int order = 0;
		boolean modificar = !Propiedades.obtenerValor(dto, Propiedades.PERMISO_PLANTILLA_MODIFICAR).isEmpty();
		// En caso que busca desde la interfaz
		if (dto.getPropiedades() == null) {
			modificar = true;
		}
		for (DocumentoPlantillaCaracteristicaDTO campo : dto.getCaracteristicas()) {
			order++;
			campo.setPrioridad(order);
			if (campo.getImagen() == null) {
				String imagenCampo = Propiedades.obtenerValor(campo, Propiedades.PLANTILLA_AUXILIAR);
				if (!imagenCampo.isEmpty()) {
					DocumentoPlantillaDTO plantillaAuxiliar = consultaXId(imagenCampo);
					if (plantillaAuxiliar != null)
						campo.setImagen(plantillaAuxiliar.getImagen());
				}
			}
			if (!modificar)
				Propiedades.retirarPropiedad(campo, Propiedades.PERMISO_CAMPO_MODIFICABLE);
		}
		return dto;
	}

	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public DocumentoPlantillaDTO duplicar(DocumentoPlantillaDTO dto) throws ServerException {
		DocumentoPlantillaDTO bd = consultaXId(dto.getLlaveTabla());
		// Copio plantilla
		DocumentoPlantillaDTO copy = new DocumentoPlantillaDTO();
		copy.setProceso(bd.getProceso());
		copy.setNombre("COPY_" + bd.getNombre());

		configurarInicioPlantilla(copy);
		copy = super.save(copy);
		// Copio campos
		List<DocumentoPlantillaCaracteristicaDTO> pFieldsBD = 
				caracteristicaService.listarCamposPlantillaConComplementos(bd.getLlaveTabla(),  false);
		List<DocumentoPlantillaCaracteristicaDTO> pFieldsCopy =  new ArrayList<>();
		for (DocumentoPlantillaCaracteristicaDTO iCampo : pFieldsBD) {
			DocumentoPlantillaCaracteristicaDTO newCampo = new DocumentoPlantillaCaracteristicaDTO();
			newCampo.setCodigo(iCampo.getCodigo());
			newCampo.setTipo(iCampo.getTipo());
			newCampo.setNombre(iCampo.getNombre());
			newCampo.setPrioridad(iCampo.getPrioridad());
			newCampo.setNodoSuperior(copy.getLlaveTabla());
			pFieldsCopy.add(caracteristicaService.guardar(newCampo));
		}
		// Primero las propiedades de rol para evitar duplicar
		RolAccesoFilterDTO rolFiltroFilter = new RolAccesoFilterDTO();
		rolFiltroFilter.setEstado(SharedConstants.STATE_ACTIVE);
		rolFiltroFilter.setPlantilla(bd.getLlaveTabla());
		RolAccesoDTO rolFiltro = rolService.consultaUnica(rolFiltroFilter);
		if (rolFiltro != null) {
			RolAccesoDTO newRol = new RolAccesoDTO();
			newRol.setPlantilla(copy.getLlaveTabla());
			newRol = rolService.guardar(newRol);
			// rolFiltro.setPropiedades(
			// configuracionSvc.obtenerPropiedades(PropiedadValorDefinidoDTO.ROL,
			// rolFiltro.getLlaveTabla(),null, null));
			// configuracionSvc.copiarPropiedades(rolFiltro.getPropiedades(),
			// newRol.getLlaveTabla(), token);
		}
		// Copio propiedades plantilla
		List<PropiedadDTO> propiedadesBD = obtenerPropiedadesPlantilla(bd.getLlaveTabla(), null);
		configuracionSvc.copiarPropiedades(propiedadesBD, copy.getLlaveTabla());
		// Copio reportes
		List<ReporteBaseDTO> pReportes = reporteService.listarDisponiblesDocumento(bd.getLlaveTabla());
		for (ReporteBaseDTO iReporte : pReportes) {
			ReporteBaseDTO newReporte = new ReporteBaseDTO();
			String newCode = copy.getCodigo() + "-" + iReporte.getCodigo();
			newReporte.setCodigo(newCode.substring(0, Math.min(newCode.length(), 16)));
			// newReporte.setJasperText(iReporte.getJasperText());
			String newName = copy.getCodigo() + "-" + iReporte.getNombre();
			newReporte.setNombre(newName);
			newReporte.setNodoSuperior(copy.getLlaveTabla());
			newReporte = reporteService.guardar(newReporte);
			configuracionSvc.copiarPropiedades(iReporte.getPropiedades(), newReporte.getLlaveTabla());
		}
		for (DocumentoPlantillaCaracteristicaDTO iCampo : pFieldsCopy) {
			for (DocumentoPlantillaCaracteristicaDTO source : pFieldsBD) {
				if (source.getCodigo().compareTo(iCampo.getCodigo()) == 0) {
					iCampo.setPropiedades(
							configuracionSvc.copiarPropiedades(source.getPropiedades(), iCampo.getLlaveTabla()));
					break;
				}
			}
		}
		return copy;
	}

	public List<TemplateDTO> consultaAdministrador() throws ServerException {
		boolean todosPermisos = configuracionSvc.usuarioPermisosCompletos();
		if (!todosPermisos)
			throw new ServerException(
					"En los roles que tienes asignados no tienes un rol que tenga permisos de consultar todas las plantillas");
		return listarPlantillasUsuario( "ADMIN");
	}

	public List<TemplateDTO> consultaAuditor() throws ServerException {
		boolean todosPermisos = configuracionSvc.usuarioPermisosAuditor();
		if (!todosPermisos)
			throw new ServerException("En los roles que tienes asignados no tienes el permiso de auditor");
		return listarPlantillasUsuario( "READER");
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public DocumentoPlantillaDTO guardar(DocumentoPlantillaDTO dto) throws ServerException {
		configurarInicioPlantilla(dto);
		dto = super.guardar(dto);
		return dto;
	}

	public DocumentoPlantillaDTO consultarPorCodigo(String codigo) throws ServerException {
		if (codigo == null || codigo.isEmpty())
			throw new ServerException("Es obligatorio colocar la plantilla");
		DocumentoPlantillaFilterDTO filtro = new DocumentoPlantillaFilterDTO();
		filtro.setCodigo(codigo);
		filtro.setEstado(SharedConstants.STATE_ACTIVE);
		return consultaUnica(filtro);
	}

	public List<DocumentoPlantillaDTO> listarPlantillaRol(boolean todosPermisos)
			throws ServerException {
		
		try {
			if (todosPermisos) {
				return documentoPlantillaMapper.getProcessBoardsToMenu();
			} 
			
			return documentoPlantillaMapper.listarMenu(SessionContext.getCurrentToken());
			
		} catch (Exception e) {
			throw new ServerException(e.getCause().getMessage());
		}
	}

	public TemplateDTO obtenerConfiguracionSinCampos(DocumentoPlantillaFilterDTO dto, boolean fullPermisos)
			throws ServerException {
		if (dto.getLlaveTabla() == null)
			throw new ServerException("No se puede realizar la consulta sin id de la plantilla");
		DocumentoPlantillaDTO plantilla = consultaUnica(dto);
		if (plantilla == null)
			throw new ServerException("Consulta de la plantilla incorrecta");
		if (plantilla.getEstado().compareTo(SharedConstants.STATE_ACTIVE) != 0)
			throw new ServerException("La plantilla " + plantilla.getNombre() + "se encuentra inactiva");
		TemplateDTO template = TemplateDTO.fromDocumentoPlantilla(plantilla);
		if (fullPermisos) {
			template.setPropiedades(cacheService.obtenerEspecialFullPermisos(dto.getLlaveTabla()));
		} else {
			template.setPropiedades(obtenerPropiedadesPlantilla(plantilla.getLlaveTabla(), SessionContext.getCurrentTokenOrNull()));
		}
		if (template.getPropiedades() == null || template.getPropiedades().isEmpty())
			throw new ServerException("El usuario no tiene permiso sobre el documento " + plantilla.getNombre());
		return template;
	}

	public List<PropiedadDTO> obtenerPropiedadesPlantilla(String plantilla, String token) throws ServerException {
		// si el token es null que traiga todos principalmente para copiar
		String usuario = (token == null) ? null : sharedTokenService.getToken(token).getUser();
		List<PropiedadDTO> propiedades = cacheService.obtenerPropiedades(PropiedadValorDefinidoDTO.PLANTILLA, plantilla,
				null, usuario);
		if (propiedades == null)
			propiedades = new ArrayList<PropiedadDTO>();
		return propiedades;
	}

	public void configurarInicioPlantilla(DocumentoPlantillaDTO dto) throws ServerException {
		// Coloco una imagen por defecto
		if (dto.getProceso() == null)
			throw new ServerException("Falta el proceso al cual pertence la plantilla");
		if (dto.getCodigo() == null) {

			ProcesoDTO _process = procesoService.consultaXId(dto.getProceso());
			if (_process == null)
				throw new ServerException("La plantilla tiene un id de proceso que no corresponde");

			DocumentoPlantillaFilterDTO filtroCantidad = new DocumentoPlantillaFilterDTO();
			int cantidadCampos = contarResultados(filtroCantidad) + 1;
			dto.setCodigo(_process.getCodigo().substring(0, 2) + cantidadCampos);
			filtroCantidad = new DocumentoPlantillaFilterDTO();
			filtroCantidad.setCodigo(dto.getCodigo());
			if (consultaUnica(filtroCantidad) != null) {
				dto.setCodigo(DocumentoPlantillaDTO.PRINCIPAL + cantidadCampos);
			}
		}
		dto.setCodigo(D3Utils.formatFunction(dto.getCodigo()).toUpperCase());
		if (dto.getTipo() == null)
			dto.setTipo(DocumentoPlantillaDTO.PRINCIPAL);
		if (dto.getNodoSuperior() == null)
			dto.setNodoSuperior(dto.getProceso());
	}

	public void actualizarTipoPadre(String plantillaId, String tipo, String padre) throws ServerException {
		if (plantillaId == null)
			throw new ServerException("Debe indicar la plantilla a actualizar");
		if (tipo == null)
			throw new ServerException("Debe indicar el tipo de la plantilla");
		DocumentoPlantillaDTO plantilla = consultaXId(plantillaId);
		if (plantilla == null)
			throw new ServerException("No se encontro la plantilla para actualizar el tipo y padre");
		String tipoActual = plantilla.getTipo();
		if (tipoActual != null && tipoActual.compareTo(DocumentoPlantillaDTO.PRINCIPAL) != 0
				&& tipo.compareTo(tipoActual) != 0 && tipo.compareTo(DocumentoPlantillaDTO.PRINCIPAL) != 0)
			throw new ServerException("La plantilla " + plantilla.getNombre() + " es de tipo "
					+ nombreTipoPlantilla(tipoActual)
					+ " y solo puede cambiar a Principal de proceso (P)");
		if (esTipoPadreProceso(tipo)) {
			if (padre == null || procesoService.consultaXId(padre) == null)
				throw new ServerException("Para el tipo " + nombreTipoPlantilla(tipo)
						+ " el padre debe ser el proceso al cual pertenece la plantilla");
		} else {
			if (padre == null || consultaXId(padre) == null)
				throw new ServerException(
						"Para el tipo " + nombreTipoPlantilla(tipo) + " el padre debe ser el formulario que lo origina");
		}
		documentoPlantillaMapper.actualizarTipoPadre(plantillaId, tipo, padre);
	}

	private boolean esTipoPadreProceso(String tipo) {
		return tipo.equals(DocumentoPlantillaDTO.PRINCIPAL) || tipo.equals(DocumentoPlantillaDTO.REPORTE)
				|| tipo.equals(DocumentoPlantillaDTO.ROL);
	}

	private String nombreTipoPlantilla(String tipo) {
		if (tipo.equals(DocumentoPlantillaDTO.PRINCIPAL))
			return "Principal de proceso";
		if (tipo.equals(DocumentoPlantillaDTO.REPORTE))
			return "Reporte";
		if (tipo.equals(DocumentoPlantillaDTO.ROL))
			return "Rol";
		if (tipo.equals(DocumentoPlantillaDTO.MODIFICACION))
			return "Modificaciones";
		if (tipo.equals(DocumentoPlantillaDTO.ANULACION))
			return "Anulacion";
		if (tipo.equals(DocumentoPlantillaDTO.ACTIVACION))
			return "Activacion";
		return "";
	}

	public DocumentoPlantillaDTO createDeleteTemplate(String templateReferenceId,  String action)
			throws ServerException {
		DocumentoPlantillaDTO principalTemplate = consultaXId(templateReferenceId);
		DocumentoPlantillaDTO templateDelete = new DocumentoPlantillaDTO();
		templateDelete.setProceso(principalTemplate.getProceso());
		templateDelete.setNombre(principalTemplate.getNombre() + " - " + action.toString());
		templateDelete = guardar(templateDelete);
		crearCampoProcesos(templateDelete.getLlaveTabla());
		crearCampoNombre(templateDelete.getLlaveTabla());
		return templateDelete;
	}

	public DocumentoPlantillaDTO createReportTemplate(String templateReferenceId) throws ServerException {
		DocumentoPlantillaDTO principalTemplate = consultaXId(templateReferenceId);
		DocumentoPlantillaDTO templateNew = new DocumentoPlantillaDTO();
		templateNew.setProceso(principalTemplate.getProceso());
		templateNew.setNombre(principalTemplate.getNombre() + " - INFORME");
		// templateDelete.setObjetivo(".");
		templateNew = guardar(templateNew);
		PropiedadDTO prop = Propiedades.crearParametro(PropiedadValorDefinidoDTO.PLANTILLA, templateNew.getLlaveTabla(),
				Propiedades.PLANTILLA_TIPO_REPORTE, templateReferenceId);
		prop.setUsuarioExcluyenteNombre(principalTemplate.getLlaveTabla());
		configuracionSvc.guardar(prop);
		return templateNew;
	}

	public DocumentoPlantillaDTO createUpdateTemplate(String templateReferenceId) throws ServerException {
		DocumentoPlantillaDTO principalTemplate = consultaXId(templateReferenceId);
		DocumentoPlantillaDTO templateUpdate = new DocumentoPlantillaDTO();
		templateUpdate.setProceso(principalTemplate.getProceso());
		templateUpdate.setNombre(principalTemplate.getNombre() + " - UPDATE");
		templateUpdate.setCodigo(principalTemplate.getCodigo() + "_U");
		templateUpdate = guardar(templateUpdate);

		DocumentoPlantillaCaracteristicaDTO campoProceso = new DocumentoPlantillaCaracteristicaDTO();
		campoProceso.setCodigo("DOCUMENTO_DIFF");
		campoProceso.setNombre("DOCUMENTO");
		campoProceso.setTipo(DocumentoPlantillaCaracteristicaDTO.PROCESO);
		campoProceso.setPrioridad(1);
		campoProceso.setNodoSuperior(templateUpdate.getLlaveTabla());
		
		campoProceso = caracteristicaService.guardar(campoProceso);
		configuracionSvc.guardar(Propiedades.crearParametro(PropiedadValorDefinidoDTO.CAMPO,
				campoProceso.getLlaveTabla(), Propiedades.PLANTILLA_AUXILIAR, templateReferenceId));
		// Copio campos
		List<DocumentoPlantillaCaracteristicaDTO> camposOriginales = 
				caracteristicaService.listarCamposPlantilla(principalTemplate.getLlaveTabla());
		for (DocumentoPlantillaCaracteristicaDTO iCampo : camposOriginales) {
			caracteristicaService.createFieldDifference(iCampo, templateUpdate.getLlaveTabla());
			// newCampo.setPropiedades(configuracionSvc.copiarPropiedades(iCampo.getPropiedades(),
			// newCampo.getLlaveTabla(), token));
		}

		configuracionSvc.guardar(Propiedades.crearParametro(PropiedadValorDefinidoDTO.PLANTILLA,
				templateUpdate.getLlaveTabla(), Propiedades.SOLICITAR_FECHAS, "1"));
		return templateUpdate;
	}

	public String crearCampoProcesos(String plantilla) throws ServerException {
		return caracteristicaService.crearCampoProcesos(plantilla);
	}

	private String crearCampoNombre(String plantilla) throws ServerException {
		return caracteristicaService.crearCampoMotivo(plantilla);
	}

	private List<ProcesoEstadoDTO> crearEstadosBasicos() {
		List<ProcesoEstadoDTO> estados;
		ProcesoEstadoDTO activo = new ProcesoEstadoDTO();
		activo.setEstadoDocumento(SharedConstants.STATE_ACTIVE);
		activo.setNombre("ACTIVO");
		ProcesoEstadoDTO inactivo = new ProcesoEstadoDTO();
		inactivo.setEstadoDocumento(SharedConstants.STATE_INACTIVE);
		inactivo.setNombre("INACTIVO");
		estados = new ArrayList<ProcesoEstadoDTO>();
		estados.add(activo);
		estados.add(inactivo);
		return estados;
	}

	public List<TemplateDTO> listarPlantillasUsuario(String pProfile)
			throws ServerException {

		String _user = SessionContext.getCurrentUserOrNull();
		if(_user ==null) return null;
		List<DocumentoPlantillaDTO> pTemplatesRol= listarPlantillaRol((pProfile != null));
		
		List<TemplateDTO> _resultTemplates = new ArrayList<TemplateDTO>();
		boolean nuevaPlantilla = true;
		if (pTemplatesRol != null && pTemplatesRol.size() != 0) {
			// obtengo todo y didtribuyo para evitar tantas consultas a la BD y para
			// optimizar tiempo

			List<ReporteBaseDTO> _reports = reporteService.listarMenu();

			ProcesoEstadoFilterDTO filtroEstado = new ProcesoEstadoFilterDTO();
			filtroEstado.setEstado(SharedConstants.STATE_ACTIVE);
			filtroEstado.setTipo(ProcesoEstadoDTO.TIPO_ESTADO);
			filtroEstado.setPaginacionRegistroFinal(5000);
			List<ProcesoEstadoDTO> estados = estadoService.listarConsulta(filtroEstado);

			String tokenTransicion = (pProfile != null) ? null : SessionContext.getCurrentToken();
			
			List<ProcesoTransicionDTO> transiciones = transicionService.listarTransicionesRol((tokenTransicion == null) ? null : sharedTokenService.getToken(tokenTransicion).getUser());
			List<ProcesoTransicionDTO> transicionesIniciales = transicionService.listarTransaccionesIniciales(null,
					null);

			List<PropiedadDTO> todasPropiedadesEvitandoConsultaBD = null;
			// Aqui colqoue la restriccion, se supone que siempre viene perfil con un
			// usuario
			if (pProfile != null && _user != null) {
				todasPropiedadesEvitandoConsultaBD = cacheService
						.obtenerEspecialFullPermisosSimplificandoBD(pTemplatesRol, pProfile, _user);
				todasPropiedadesEvitandoConsultaBD = configuracionSvc
						.clearResponseProperties(todasPropiedadesEvitandoConsultaBD);
			} else {
				todasPropiedadesEvitandoConsultaBD = cacheService.listarPlantillasSimplificar(pTemplatesRol,
						_user);
				todasPropiedadesEvitandoConsultaBD = configuracionSvc
						.clearResponseProperties(todasPropiedadesEvitandoConsultaBD);
				List<PropiedadDTO> todasPropiedadesReportesOcultos = cacheService.obtenerPropiedadesSinEntidad(
						PropiedadValorDefinidoDTO.REPORTE, null, Propiedades.OCULTAR_REPORTE, _user);
				if (todasPropiedadesReportesOcultos != null && !todasPropiedadesReportesOcultos.isEmpty()) {
					for (PropiedadDTO propiedadDTO : todasPropiedadesReportesOcultos) {
						for (ReporteBaseDTO iReport : _reports) {
							if (iReport.getLlaveTabla().compareTo(propiedadDTO.getCampo()) == 0) {
								_reports.remove(iReport);
								break;
							}
						}
					}
				}
			}
			List<PropiedadDTO> todasPropiedadesEstados = cacheService
					.obtenerPropiedadesSinEntidad(PropiedadValorDefinidoDTO.ESTADO, null, null, _user);
			todasPropiedadesEstados = configuracionSvc.clearResponseProperties(todasPropiedadesEstados);
			
			List<PropiedadDTO> todasPropiedadesTransiciones = cacheService
					.obtenerPropiedadesSinEntidad(PropiedadValorDefinidoDTO.TRANSICION, null, null, _user);
			todasPropiedadesTransiciones = configuracionSvc.clearResponseProperties(todasPropiedadesTransiciones);
			
			List<PropiedadDTO> todasPropiedadesReportes = cacheService.obtenerPropiedadesSinEntidad(
					PropiedadValorDefinidoDTO.REPORTE, null, Propiedades.REP_VISIBLE_STATE, _user);
			todasPropiedadesReportes = configuracionSvc.clearResponseProperties(todasPropiedadesReportes);
			List<PropiedadDTO> propiedadesReporteAutoPrint = cacheService.obtenerPropiedadesSinEntidad(
					PropiedadValorDefinidoDTO.REPORTE, null, Propiedades.REP_AUTOPRINT, _user);
			if (propiedadesReporteAutoPrint != null && !propiedadesReporteAutoPrint.isEmpty())
				todasPropiedadesReportes.addAll(configuracionSvc.clearResponseProperties(propiedadesReporteAutoPrint));

			List<PropiedadDTO> _propAccountTemplate = cacheService.obtenerPropiedadesSinEntidad(
					PropiedadValorDefinidoDTO.API_SERVICE, null, Propiedades.TEMPLATE_VOUCHER, _user);
			_propAccountTemplate = configuracionSvc.clearResponseProperties(_propAccountTemplate);

			List<TemplateDTO> plantillasPermitidas = pTemplatesRol.stream()
					.map(TemplateDTO::fromDocumentoPlantilla)
					.toList();
					
			for (TemplateDTO iplantillaPermitida : plantillasPermitidas) {
				nuevaPlantilla = true;
				for (TemplateDTO iBD : _resultTemplates) {
					if (iplantillaPermitida.getLlaveTabla() == null
							|| iplantillaPermitida.getLlaveTabla().compareTo(iBD.getLlaveTabla()) == 0) {
						nuevaPlantilla = false;
						break;
					}
				}
				if (nuevaPlantilla) {
					if (iplantillaPermitida.getLlaveTabla() == null)
						throw new ServerException("No se puede realizar la consulta sin id de la plantilla");
					if (iplantillaPermitida.getEstado().compareTo(SharedConstants.STATE_ACTIVE) != 0)
						throw new ServerException(
								"La plantilla " + iplantillaPermitida.getNombre() + "se encuentra inactiva");
					iplantillaPermitida.setPropiedades(new ArrayList<PropiedadDTO>());
					for (PropiedadDTO propiedadDTO : todasPropiedadesEvitandoConsultaBD) {
						if (propiedadDTO.getCampo().compareTo(iplantillaPermitida.getLlaveTabla()) == 0)
							iplantillaPermitida.getPropiedades().add(propiedadDTO);
					}

					for (PropiedadDTO _iProrTemplateVoucher : _propAccountTemplate) {
						if (_iProrTemplateVoucher.getValor().compareTo(iplantillaPermitida.getLlaveTabla()) == 0) {
							iplantillaPermitida.getPropiedades().add(_iProrTemplateVoucher);
						}
					}

					if (!iplantillaPermitida.getPropiedades().isEmpty()) {
						// throw new ServerException("El usuario no tiene permiso sobre el documento " +
						// iplantillaPermitida.getNombre());
						String procesoInicial = null;
						if (transicionesIniciales != null && !transicionesIniciales.isEmpty()) {
							for (ProcesoTransicionDTO procesoTransicionDTO : transicionesIniciales) {
								if (procesoTransicionDTO.getPlantilla()
										.compareTo(iplantillaPermitida.getLlaveTabla()) == 0) {
									procesoInicial = procesoTransicionDTO.getNodoSuperior();
									break;
								}
							}
						}
						if (procesoInicial != null) {
							statesFromProcess(estados, transiciones, todasPropiedadesEstados, iplantillaPermitida,
									procesoInicial, todasPropiedadesTransiciones);
							PropiedadDTO propertyTemplateStartProcess = new PropiedadDTO();
							propertyTemplateStartProcess.setKey(Propiedades.PLANTILLA_INICIA_PROCESO);
							iplantillaPermitida.getPropiedades().add(propertyTemplateStartProcess);
						}
						if (iplantillaPermitida.getEstados() == null)
							iplantillaPermitida.setEstados(crearEstadosBasicos());

						// iplantillaPermitida.setReportes(reporteService.listarDisponiblesDocumento(iplantillaPermitida.getLlaveTabla(),
						// false));
						if (_reports != null && !_reports.isEmpty()) {
							for (ReporteBaseDTO reporteBaseDTO : _reports) {
								if (reporteBaseDTO.getNodoSuperior().compareTo(iplantillaPermitida.getLlaveTabla()) == 0) {
									reporteBaseDTO.setPropiedades(new ArrayList<>());
									for (PropiedadDTO propiedadDTO : todasPropiedadesReportes) {
										if (propiedadDTO.getCampo().compareTo(reporteBaseDTO.getLlaveTabla()) == 0)
											reporteBaseDTO.getPropiedades().add(propiedadDTO);
									}
									if (iplantillaPermitida.getReportes() == null)
										iplantillaPermitida.setReportes(new ArrayList<ReporteBaseDTO>());
									iplantillaPermitida.getReportes().add(reporteBaseDTO);
								}
							}
						}
						_resultTemplates.add(iplantillaPermitida);
					}
				}
			}
			for (int i = plantillasPermitidas.size() - 1; i >= 0; i--) {
				TemplateDTO iplantillaPermitida = plantillasPermitidas.get(i);
				if (iplantillaPermitida.getLlaveTabla() == null) {
					statesFromProcess(estados, transiciones, todasPropiedadesEstados, iplantillaPermitida,
							iplantillaPermitida.getProceso(), todasPropiedadesTransiciones);
					_resultTemplates.add(0, iplantillaPermitida);
				}
			}
		}
		
		return _resultTemplates;
	}

	private void statesFromProcess(List<ProcesoEstadoDTO> estados, List<ProcesoTransicionDTO> transiciones,
			List<PropiedadDTO> todasPropiedadesEstados, TemplateDTO iplantillaPermitida,
			String procesoInicial, List<PropiedadDTO> todasPropiedadesTransiciones) {
		// Los tableros de control por el momento no tienen estado
		if (procesoInicial == null)
			return;
		for (ProcesoEstadoDTO procesoEstadoDTO : estados) {
			if (procesoEstadoDTO.getNodoSuperior().compareTo(procesoInicial) == 0) {
				if (iplantillaPermitida.getEstados() == null)
					iplantillaPermitida.setEstados(new ArrayList<ProcesoEstadoDTO>());
				if (procesoEstadoDTO.getPropiedades() == null) {
					procesoEstadoDTO.setPropiedades(new ArrayList<PropiedadDTO>());
					for (PropiedadDTO propiedadDTO : todasPropiedadesEstados) {
						if (propiedadDTO.getCampo().compareTo(procesoEstadoDTO.getLlaveTabla()) == 0)
							procesoEstadoDTO.getPropiedades().add(propiedadDTO);
					}
				}
				if (procesoEstadoDTO.getTransiciones() == null) {
					procesoEstadoDTO.setTransiciones(new ArrayList<ProcesoTransicionDTO>());
					for (ProcesoTransicionDTO procesoTransicionDTO : transiciones) {
						if (procesoTransicionDTO.getEstadoPartida() != null && procesoTransicionDTO.getEstadoPartida()
								.compareTo(procesoEstadoDTO.getLlaveTabla()) == 0) {
							if (procesoTransicionDTO.getPropiedades() == null) {
								procesoTransicionDTO.setPropiedades(new ArrayList<PropiedadDTO>());
								for (PropiedadDTO propiedadDTO : todasPropiedadesTransiciones) {
									if (propiedadDTO.getCampo().compareTo(procesoTransicionDTO.getLlaveTabla()) == 0)
										procesoTransicionDTO.getPropiedades().add(propiedadDTO);
								}
							}
							procesoEstadoDTO.getTransiciones().add(procesoTransicionDTO);
						}
					}
				}
				// Valida que quede empty no null, despues de validar borra
				iplantillaPermitida.getEstados().add(procesoEstadoDTO);
			}
		}
	}

	public List<DocumentoPlantillaDTO> getTemplateofCategoriesReplace()  {
		return documentoPlantillaMapper.getTemplateofCategoriesReplace();
	}

}