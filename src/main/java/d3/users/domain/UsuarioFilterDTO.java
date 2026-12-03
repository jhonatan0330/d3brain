package d3.users.domain;


import org.apache.ibatis.type.Alias;

import d3.shared.domain.BasicFilterDTO;

@Alias("UsuarioFilterDTO")
public class UsuarioFilterDTO extends BasicFilterDTO {

	private String identificacion;
	private String nombre;
	private String rol;
	private String telefono;

	public void setIdentificacion(String identificacion) {
		this.identificacion = identificacion;
	}

	public String getIdentificacion() {
		return identificacion;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getNombre() {
		return nombre;
	}

	public void setRol(String rol) {
		this.rol = rol;
	}

	public String getRol() {
		return rol;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getTelefono() {
		return telefono;
	}

}
