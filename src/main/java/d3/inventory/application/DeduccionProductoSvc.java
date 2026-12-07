package d3.inventory.application;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import d3.inventory.domain.DeduccionProductoDTO;
import d3.inventory.domain.DeduccionProductoFilterDTO;
import d3.inventory.domain.TrazabilidadProductoInventarioDTO;
import d3.inventory.domain.TrazabilidadProductoInventarioFilterDTO;
import d3.inventory.infrastructure.DeduccionProductoMapper;
import d3.shared.application.BasicSvc;
import d3.shared.domain.ServerException;
import jakarta.annotation.PostConstruct;

@Service("deduccionProductoService")
public class DeduccionProductoSvc extends BasicSvc<DeduccionProductoDTO, DeduccionProductoFilterDTO> {

	private final DeduccionProductoMapper deduccionProductoMapper;
	private final TrazabilidadProductoInventarioSvc trazabilidadProductoInventarioService;

	public DeduccionProductoSvc(
			@Lazy DeduccionProductoMapper deduccionProductoMapper,
			@Lazy TrazabilidadProductoInventarioSvc trazabilidadProductoInventarioService) {
		this.deduccionProductoMapper = deduccionProductoMapper;
		this.trazabilidadProductoInventarioService = trazabilidadProductoInventarioService;
	}

	@Override
	public DeduccionProductoDTO consultaXId(String llave) throws ServerException {
		if (llave == null)
			throw new ServerException("La llave del DTO se encuentra vacia. DeduccionProducto");
		DeduccionProductoFilterDTO dto = new DeduccionProductoFilterDTO();
		dto.setLlaveTabla(llave);
		return deduccionProductoMapper.consultar(dto);
	}

	@PostConstruct
	public void initIt() throws Exception {
		this.mapper = deduccionProductoMapper;
	}

	@Override
	public DeduccionProductoDTO activar(DeduccionProductoDTO dto) throws ServerException {
		return super.activar(dto);
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public DeduccionProductoDTO actualizar(DeduccionProductoDTO dto) throws ServerException {
		return super.actualizar(dto);
	}

	@Override
	@Transactional(value = "transactionManager", rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
	public DeduccionProductoDTO inactivar(DeduccionProductoDTO dto) throws ServerException {
		dto = super.inactivar(dto);
		TrazabilidadProductoInventarioFilterDTO trazabilidadFilter = new TrazabilidadProductoInventarioFilterDTO();
		trazabilidadFilter.setDeduccionProducto(dto.getLlaveTabla());
		List<TrazabilidadProductoInventarioDTO> trazas = trazabilidadProductoInventarioService
				.listarConsulta(trazabilidadFilter);
		if (trazas != null && trazas.size() != 0) {
			TrazabilidadProductoInventarioDTO trazabilidad = new TrazabilidadProductoInventarioDTO();
			trazabilidad.setProducto(dto.getProducto());
			trazabilidad.setCantidad(BigDecimal.ZERO);
			trazabilidad.setBodega(dto.getBodega());
			for (TrazabilidadProductoInventarioDTO trazabilidadProductoInventarioDTO : trazas) {
				trazabilidad.setCantidad(
						trazabilidad.getCantidad().add(trazabilidadProductoInventarioDTO.getCantidad().negate()));
			}
			trazabilidad.setDeduccionProducto(dto.getLlaveTabla());
			trazabilidadProductoInventarioService.guardar(trazabilidad);
		}
		return dto;
	}

	@Override
	public DeduccionProductoDTO consultaUnica(DeduccionProductoFilterDTO dto) throws ServerException {
		return super.consultaUnica(dto);
	}

	@Override
	public int contarResultados(DeduccionProductoFilterDTO dto) throws ServerException {
		return super.contarResultados(dto);
	}

	@Override
	public List<DeduccionProductoDTO> listarConsulta(DeduccionProductoFilterDTO dto) throws ServerException {
		return super.listarConsulta(dto);
	}

	@Override
	public DeduccionProductoDTO guardar(DeduccionProductoDTO dto) throws ServerException {
		if (dto.getFecha() == null)
			dto.setFecha(new Date());
		if (dto.getCantidad() == null || dto.getCantidad().compareTo(BigDecimal.ZERO) == 0)
			throw new ServerException("No se puede realizar una deduccion sin cantidad");
		dto = super.guardar(dto);
		TrazabilidadProductoInventarioDTO trazabilidad = new TrazabilidadProductoInventarioDTO();
		trazabilidad.setProducto(dto.getProducto());
		trazabilidad.setCantidad(dto.getCantidad());
		trazabilidad.setBodega(dto.getBodega());
		trazabilidad.setDeduccionProducto(dto.getLlaveTabla());
		trazabilidad = trazabilidadProductoInventarioService.guardar(trazabilidad);
		return dto;
	}

}