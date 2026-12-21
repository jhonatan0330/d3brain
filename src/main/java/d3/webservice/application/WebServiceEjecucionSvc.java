package d3.webservice.application;

import java.util.Collections;
import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import d3.document.application.DocumentoTransaccionSvc;
import d3.multitenancy.application.TenantContext;
import d3.multitenancy.application.TenantPendingWorkRegistry;
import d3.shared.application.BasicSvc;
import d3.shared.domain.ServerException;
import d3.shared.domain.SharedConstants;
import d3.webservice.domain.WebServiceDTO;
import d3.webservice.domain.WebServiceEjecucionDTO;
import d3.webservice.domain.WebServiceEjecucionFilterDTO;
import d3.webservice.infrastructure.WebServiceEjecucionMapper;
import jakarta.annotation.PostConstruct;

@Service("webServiceEjecucionService")
public class WebServiceEjecucionSvc extends BasicSvc<WebServiceEjecucionDTO, WebServiceEjecucionFilterDTO> {

	private final WebServiceEjecucionMapper webServiceEjecucionMapper;
	private final WebServiceExecuteAPI executeAPIFunction;
	private final WebServiceSvc webServiceSvc;
	private final TenantPendingWorkRegistry pendingWorkRegistry;

	public WebServiceEjecucionSvc(
			@Lazy WebServiceEjecucionMapper webServiceEjecucionMapper, 
			@Lazy WebServiceExecuteAPI executeAPIFunction, @Lazy WebServiceSvc webServiceSvc,
			@Lazy TenantPendingWorkRegistry pendingWorkRegistry) {
		this.webServiceEjecucionMapper = webServiceEjecucionMapper;
		this.executeAPIFunction = executeAPIFunction;
		this.webServiceSvc = webServiceSvc;
		this.pendingWorkRegistry = pendingWorkRegistry;
	}

	@Override
	public WebServiceEjecucionDTO consultaXId(String llave) throws ServerException {
		if (llave == null)
			throw new ServerException("La llave del DTO se encuentra vacia. WebServiceEjecucion");
		WebServiceEjecucionFilterDTO dto = new WebServiceEjecucionFilterDTO();
		dto.setLlaveTabla(llave);
		return webServiceEjecucionMapper.consultar(dto);
	}

	@PostConstruct
	public void initIt() throws Exception {
		this.mapper = webServiceEjecucionMapper;
	}

	public WebServiceEjecucionDTO ejecutarAPI(WebServiceEjecucionFilterDTO dto) throws ServerException {
		WebServiceEjecucionDTO bd = consultaXId(dto.getLlaveTabla());
		if (bd == null)
			throw new ServerException("No se encontro la ejecucion de API");
		if (bd.getFechaEjecucion() != null)
			throw new ServerException("Este API ya fue ejecutado");
		if (bd.getSincrona() == null)
			throw new ServerException("Este API no es asincrono");
		if (bd.getSincrona().compareTo(DocumentoTransaccionSvc.API_PREPARE_ASYNC) == 0) {
			executeAPIFunction.applyScheduleToExecute(consultaXId(dto.getLlaveTabla()));
		} else {
			WebServiceDTO service = webServiceSvc.consultaXId(bd.getServicio());
			executeAPIFunction.executeApi(service, bd,  null, null, null);
		}
		return consultaXId(dto.getLlaveTabla());
	}

	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public WebServiceEjecucionDTO reenviarEjecucion(WebServiceEjecucionFilterDTO dto) throws ServerException {
		if (dto == null || dto.getLlaveTabla() == null || dto.getLlaveTabla().trim().isEmpty())
			throw new ServerException("No se indico la ejecucion a reenviar");
		return executeAPIFunction.retryExecution(dto.getLlaveTabla());
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public WebServiceEjecucionDTO guardar(WebServiceEjecucionDTO dto) throws ServerException {
		WebServiceEjecucionDTO saved = super.guardar(dto);
		markApiPendingIfEligible(saved);
		return saved;
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public WebServiceEjecucionDTO save(WebServiceEjecucionDTO dto) throws ServerException {
		WebServiceEjecucionDTO saved = super.save(dto);
		markApiPendingIfEligible(saved);
		return saved;
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public WebServiceEjecucionDTO saveSimple(WebServiceEjecucionDTO dto) throws ServerException {
		WebServiceEjecucionDTO saved = super.saveSimple(dto);
		markApiPendingIfEligible(saved);
		return saved;
	}

	private void markApiPendingIfEligible(WebServiceEjecucionDTO dto) {
		markApisPending(Collections.singletonList(dto));
	}

	private void markApisPending(List<WebServiceEjecucionDTO> dtos) {
		if (dtos == null || pendingWorkRegistry == null)
			return;
		for (WebServiceEjecucionDTO dto : dtos) {
			if (dto == null)
				continue;
			if (dto.getFechaEjecucion() != null)
				continue;
			if (dto.getSincrona() == null)
				continue;
			if (dto.getEstado() != null && !SharedConstants.STATE_ACTIVE.equals(dto.getEstado()))
				continue;
			pendingWorkRegistry.markApiPending(TenantContext.getCurrentTenant());
			break;
		}
	}

	public boolean hasPendingTransactions() {
		try {
			return webServiceEjecucionMapper.countApisTransaccion() > 0;
		} catch (Exception e) {
			System.err.println("Error verificando APIs pendientes: " + e.getMessage());
			return true;
		}
	}

	public int apiToTransaction() {
		List<WebServiceEjecucionDTO> tareasPendientes = webServiceEjecucionMapper.apisTransaccion();
		markApisPending(tareasPendientes);

		if (tareasPendientes == null || tareasPendientes.isEmpty())
			return 0;
		for (WebServiceEjecucionDTO iMessage : tareasPendientes) {
			try {
				if (iMessage.getSincrona().compareTo(DocumentoTransaccionSvc.API_PREPARE_ASYNC) == 0) {
					executeAPIFunction.applyScheduleToExecute(iMessage);
				} else {
					WebServiceDTO service = webServiceSvc.consultaXId(iMessage.getServicio());
					if (service == null)
						throw new ServerException("El id del servicio " + iMessage.getServicio()
								+ " no se encuentra en la BD. Ejecucion " + iMessage.getLlaveTabla());
					executeAPIFunction.executeApi(service, iMessage, null, null, null);
				}
			} catch (Exception e) {
				System.err.println("Error ejecutando API " + iMessage.getLlaveTabla() + ": " + e.getMessage());
			}
		}
		return tareasPendientes.size();
	}

	public WebServiceEjecucionDTO getServiceVoucherActive(String pServiceId, String pDocumentId)
			throws ServerException {
		WebServiceEjecucionFilterDTO _serviceFilter = new WebServiceEjecucionFilterDTO();
		_serviceFilter.setServicio(pServiceId);
		_serviceFilter.setDocumento(pDocumentId);
		_serviceFilter.setSincrona(DocumentoTransaccionSvc.API_PREPARE_ASYNC);
		_serviceFilter.setEstado(SharedConstants.STATE_ACTIVE);
		return consultaUnica(_serviceFilter);
	}
}