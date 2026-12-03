package d3.inventory.domain;


import org.apache.ibatis.type.Alias;

import d3.shared.domain.BasicFilterDTO;

@Alias("ProductoFilterDTO")
public class ProductoFilterDTO extends BasicFilterDTO {

	private String categoria;
	private String usuarioRol;
	private String documento;
	private String productoBase;

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setUsuarioRol(String usuarioRol) {
		this.usuarioRol = usuarioRol;
	}

	public String getUsuarioRol() {
		return usuarioRol;
	}

	public void setDocumento(String documento) {
		this.documento = documento;
	}

	public String getDocumento() {
		return documento;
	}

	public void setProductoBase(String productoBase) {
		this.productoBase = productoBase;
	}

	public String getProductoBase() {
		return productoBase;
	}

}
