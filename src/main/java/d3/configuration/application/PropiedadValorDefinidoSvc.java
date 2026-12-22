package d3.configuration.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import d3.shared.domain.ServerException;
import d3.shared.application.BasicSvc;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Lazy;
import d3.configuration.domain.PropiedadValorDefinidoDTO;
import d3.configuration.domain.PropiedadValorDefinidoFilterDTO;
import d3.configuration.infrastructure.PropiedadValorDefinidoMapper;

@Service("propiedadValorDefinidoService")
public class PropiedadValorDefinidoSvc extends BasicSvc<PropiedadValorDefinidoDTO, PropiedadValorDefinidoFilterDTO> {

	private final PropiedadValorDefinidoMapper propiedadValorDefinidoMapper;

	public PropiedadValorDefinidoSvc(
			@Lazy PropiedadValorDefinidoMapper propiedadValorDefinidoMapper) {
		this.propiedadValorDefinidoMapper = propiedadValorDefinidoMapper;
	}

	@Override
	public PropiedadValorDefinidoDTO consultaXId(String llave) throws ServerException {
		if (llave == null)
			throw new ServerException("La llave del DTO se encuentra vacia. PropiedadValorDefinido");
		PropiedadValorDefinidoFilterDTO dto = new PropiedadValorDefinidoFilterDTO();
		dto.setLlaveTabla(llave);
		return propiedadValorDefinidoMapper.consultar(dto);
	}

	@PostConstruct
	public void initIt() throws Exception {
		this.mapper = propiedadValorDefinidoMapper;
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public PropiedadValorDefinidoDTO actualizar(PropiedadValorDefinidoDTO dto) throws ServerException {
		dto = validarPropiedad(dto);
		return super.actualizar(dto);
	}

	public List<PropiedadValorDefinidoDTO> listarPorOrigen(PropiedadValorDefinidoFilterDTO dto) {
		return propiedadValorDefinidoMapper.listarPorOrigen(dto);
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public PropiedadValorDefinidoDTO guardar(PropiedadValorDefinidoDTO dto) throws ServerException {
		dto = validarPropiedad(dto);
		return super.guardar(dto);
	}

	private PropiedadValorDefinidoDTO validarPropiedad(PropiedadValorDefinidoDTO dto) throws ServerException {
		if (dto.getOrigenCategoria() != null && dto.getOrigenCategoria().isEmpty())
			dto.setOrigenCategoria(null);
		if (dto.getValoresPermitidos() != null && dto.getValoresPermitidos().isEmpty())
			dto.setValoresPermitidos(null);
		ValoresPermitidosUtil.clasificar(dto.getValoresPermitidos());
		return dto;
	}

}