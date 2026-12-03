package d3.tariff.domain;

import org.apache.ibatis.type.Alias;

import d3.shared.domain.BasicFilterDTO;

@Alias("TarifaFilterDTO")
public class TarifaFilterDTO extends BasicFilterDTO {

	private String tarifario;
	private String documento;
	private String producto;
	private String productoDocumento;
	private String recurso;
	private Integer cantidadMinima;
	private Integer cantidadMaxima;
	private String dimension2;
	private String dimension3;
	private String dimension4;

	public void setTarifario(String tarifario) {
		this.tarifario = tarifario;
	}

	public String getTarifario() {
		return tarifario;
	}

	public void setProducto(String producto) {
		this.producto = producto;
	}

	public String getProducto() {
		return producto;
	}

	public void setRecurso(String recurso) {
		this.recurso = recurso;
	}

	public String getRecurso() {
		return recurso;
	}

	public void setCantidadMinima(Integer cantidadMinima) {
		this.cantidadMinima = cantidadMinima;
	}

	public Integer getCantidadMinima() {
		return cantidadMinima;
	}

	public void setCantidadMaxima(Integer cantidadMaxima) {
		this.cantidadMaxima = cantidadMaxima;
	}

	public Integer getCantidadMaxima() {
		return cantidadMaxima;
	}

	public void setDimension2(String dimension2) {
		this.dimension2 = dimension2;
	}

	public String getDimension2() {
		return dimension2;
	}

	public void setDimension3(String dimension3) {
		this.dimension3 = dimension3;
	}

	public String getDimension3() {
		return dimension3;
	}

	public void setDimension4(String dimension4) {
		this.dimension4 = dimension4;
	}

	public String getDimension4() {
		return dimension4;
	}

	public String getDocumento() {
		return documento;
	}

	public void setDocumento(String documento) {
		this.documento = documento;
	}

	public String getProductoDocumento() {
		return productoDocumento;
	}

	public void setProductoDocumento(String productoDocumento) {
		this.productoDocumento = productoDocumento;
	}

}
