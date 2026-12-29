package d3.report.domain;

import d3.shared.domain.ServerException;

public class DescriptorConexionReporte {

	private static final String SEPARADOR = ";;";

	private final MotorReporte motor;
	private final String url;
	private final String usuario;
	private final String contrasena;

	public DescriptorConexionReporte(MotorReporte motor, String url, String usuario, String contrasena) {
		this.motor = motor;
		this.url = url;
		this.usuario = usuario;
		this.contrasena = contrasena;
	}

	public MotorReporte getMotor() {
		return motor;
	}

	public String getUrl() {
		return url;
	}

	public String getUsuario() {
		return usuario;
	}

	public String getContrasena() {
		return contrasena;
	}

	public static DescriptorConexionReporte parsear(String crudo) throws ServerException {
		if (crudo == null || crudo.trim().isEmpty())
			throw new ServerException("CONNECTION_STRING_DB esta vacia o nula", false);
		String texto = crudo.trim();
		int idxPrimero = texto.indexOf(SEPARADOR);
		if (idxPrimero < 0)
			throw new ServerException(
					"Formato invalido de CONNECTION_STRING_DB. Use MOTOR;;url;;user;;pass (por ejemplo POSTGRES;;jdbc:postgresql://host:5432/db;;user;;pass) o url;;user;;pass",
					false);
		String primerBloque = texto.substring(0, idxPrimero).trim();
		MotorReporte motorPorCodigo = MotorReporte.desdeCodigoOpcional(primerBloque);
		if (motorPorCodigo != null) {
			String resto = texto.substring(idxPrimero + SEPARADOR.length());
			DescriptorConexionReporte base = parsearTresPartes(resto);
			validarCorrespondenciaMotor(motorPorCodigo, base.getUrl());
			return new DescriptorConexionReporte(motorPorCodigo, base.getUrl(), base.getUsuario(),
					base.getContrasena());
		}
		DescriptorConexionReporte base = parsearTresPartes(texto);
		MotorReporte motorInferido = MotorReporte.desdeUrl(base.getUrl());
		return new DescriptorConexionReporte(motorInferido, base.getUrl(), base.getUsuario(), base.getContrasena());
	}

	private static DescriptorConexionReporte parsearTresPartes(String bloque) throws ServerException {
		int idxClave = bloque.lastIndexOf(SEPARADOR);
		if (idxClave < 0)
			throw new ServerException(
					"Formato incompleto de CONNECTION_STRING_DB: faltan credenciales (se esperaban url;;user;;pass)",
					false);
		String contrasena = bloque.substring(idxClave + SEPARADOR.length());
		String previo = bloque.substring(0, idxClave);
		int idxUser = previo.lastIndexOf(SEPARADOR);
		if (idxUser < 0)
			throw new ServerException(
					"Formato incompleto de CONNECTION_STRING_DB: faltan usuario y clave (se esperaban url;;user;;pass)",
					false);
		String usuario = previo.substring(idxUser + SEPARADOR.length()).trim();
		String url = previo.substring(0, idxUser).trim();
		if (url.isEmpty() || usuario.isEmpty())
			throw new ServerException("CONNECTION_STRING_DB debe incluir URL y usuario no vacios", false);
		return new DescriptorConexionReporte(null, url, usuario, contrasena);
	}

	private static void validarCorrespondenciaMotor(MotorReporte motor, String url) throws ServerException {
		if (url == null || !url.trim().toLowerCase().startsWith(motor.getPrefijoUrl()))
			throw new ServerException(
					"CONNECTION_STRING_DB: la URL no coincide con el motor " + motor.name()
							+ " indicado (PostgreSQL espera jdbc:postgresql: y SQL Server espera jdbc:sqlserver:)",
					false);
	}
}
