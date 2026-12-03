package d3.users.domain;

import org.apache.ibatis.type.Alias;

import d3.shared.domain.BasicDTO;

@Alias("UsuarioDTO")
public class UsuarioDTO extends BasicDTO
{

	private String identificacion;
	private String nombre;
	private String imagen;
	private String correo;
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

	public void setImagen(String imagen) {
		this.imagen = imagen;
	}

	public String getImagen() {
		return imagen;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getCorreo() {
		return correo;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getTelefono() {
		return telefono;
	}

}
