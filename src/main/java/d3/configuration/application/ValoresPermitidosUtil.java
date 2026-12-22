package d3.configuration.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import d3.configuration.domain.TipoValidacionPropiedad;
import d3.shared.application.D3Utils;
import d3.shared.domain.ServerException;
import d3.shared.domain.SharedConstants;

public final class ValoresPermitidosUtil {

	public static final String FORMATO = "CODIGO=Descripcion;;CODIGO=Descripcion";
	public static final String EJEMPLO = "S=Sumando;;R=Restando";
	public static final String PREFIJO_OPCIONES = "OPCIONES:";
	public static final String PREFIJO_REGEX = "REGEX:";
	public static final String PREFIJO_INTERNA = "INTERNA:";
	public static final String VALOR_LIBRE = "LIBRE";

	private ValoresPermitidosUtil() {
	}

	public static TipoValidacionPropiedad clasificar(String texto) throws ServerException {
		String contenido = D3Utils.cleanStartEndSpaces(texto);
		if (contenido == null || contenido.isEmpty() || VALOR_LIBRE.equalsIgnoreCase(contenido))
			return TipoValidacionPropiedad.LIBRE;
		if (contenido.startsWith(PREFIJO_INTERNA)) {
			TipoValidacionPropiedad tipo = TipoValidacionPropiedad
					.interna(contenido.substring(PREFIJO_INTERNA.length()));
			if (tipo == null)
				throw new ServerException(mensajeEnumInvalido());
			return tipo;
		}
		if (contenido.startsWith(PREFIJO_OPCIONES)) {
			parsear(contenido);
			return TipoValidacionPropiedad.VALORES_PERMITIDOS;
		}
		if (contenido.startsWith(PREFIJO_REGEX)) {
			compilarRegex(contenido);
			return TipoValidacionPropiedad.REGEX;
		}
		if (esFormatoOpciones(contenido)) {
			parsear(contenido);
			return TipoValidacionPropiedad.VALORES_PERMITIDOS;
		}
		compilarRegex(contenido);
		return TipoValidacionPropiedad.REGEX;
	}

	public static boolean esFormatoOpciones(String texto) {
		String contenido = D3Utils.cleanStartEndSpaces(texto);
		if (contenido == null || contenido.isEmpty())
			return false;
		for (String parte : contenido.split(SharedConstants.PUNTO_COMA_DOBLE)) {
			String opcion = D3Utils.cleanStartEndSpaces(parte);
			int posicionIgual = opcion.indexOf(SharedConstants.IGUAL);
			if (posicionIgual <= 0)
				return false;
			if (D3Utils.cleanStartEndSpaces(opcion.substring(0, posicionIgual)).isEmpty()
					|| D3Utils.cleanStartEndSpaces(opcion.substring(posicionIgual + 1)).isEmpty())
				return false;
		}
		return true;
	}

	public static Pattern compilarRegex(String texto) throws ServerException {
		String contenido = obtenerRegex(texto);
		if (contenido.isEmpty())
			throw new ServerException(mensajeFormatoInvalido());
		try {
			return Pattern.compile(contenido);
		} catch (PatternSyntaxException e) {
			throw new ServerException("La expresion regular de valores permitidos no es correcta: "
					+ e.getDescription());
		}
	}

	public static String obtenerRegex(String texto) {
		String contenido = D3Utils.cleanStartEndSpaces(texto);
		if (contenido == null)
			return "";
		if (contenido.startsWith(PREFIJO_REGEX))
			contenido = D3Utils.cleanStartEndSpaces(contenido.substring(PREFIJO_REGEX.length()));
		return contenido == null ? "" : contenido;
	}

	public static Map<String, String> parsear(String texto) throws ServerException {
		Map<String, String> opciones = new LinkedHashMap<String, String>();
		String contenido = D3Utils.cleanStartEndSpaces(texto);
		if (contenido == null || contenido.isEmpty())
			return opciones;
		if (contenido.startsWith(PREFIJO_OPCIONES))
			contenido = D3Utils.cleanStartEndSpaces(contenido.substring(PREFIJO_OPCIONES.length()));
		if (contenido == null || contenido.isEmpty())
			throw new ServerException(mensajeFormatoInvalido());
		for (String parte : contenido.split(SharedConstants.PUNTO_COMA_DOBLE)) {
			String opcion = D3Utils.cleanStartEndSpaces(parte);
			int posicionIgual = opcion.indexOf(SharedConstants.IGUAL);
			if (posicionIgual <= 0)
				throw new ServerException(mensajeFormatoInvalido());
			String codigo = D3Utils.cleanStartEndSpaces(opcion.substring(0, posicionIgual));
			String descripcion = D3Utils.cleanStartEndSpaces(opcion.substring(posicionIgual + 1));
			if (codigo.isEmpty() || descripcion.isEmpty())
				throw new ServerException(mensajeFormatoInvalido());
			opciones.put(codigo, descripcion);
		}
		if (opciones.isEmpty())
			throw new ServerException(mensajeFormatoInvalido());
		return opciones;
	}

	public static String formatear(Map<String, String> opciones) {
		return String.join(SharedConstants.PUNTO_COMA_DOBLE, partes(opciones));
	}

	public static String describir(Map<String, String> opciones) {
		return String.join(", ", partes(opciones));
	}

	private static List<String> partes(Map<String, String> opciones) {
		List<String> partes = new ArrayList<String>();
		for (Map.Entry<String, String> opcion : opciones.entrySet())
			partes.add(opcion.getKey() + SharedConstants.IGUAL + opcion.getValue());
		return partes;
	}

	public static String mensajeFormatoInvalido() {
		return "Los valores permitidos no son correctos. Use el formato " + FORMATO + ", por ejemplo " + EJEMPLO;
	}

	public static String mensajeEnumInvalido() {
		List<String> sufijos = new ArrayList<String>();
		for (TipoValidacionPropiedad tipo : TipoValidacionPropiedad.values())
			if (tipo.esInterna())
				sufijos.add(tipo.getPrefijo().substring(PREFIJO_INTERNA.length()));
		return "El enum de validacion no es correcto. Opciones permitidas: "
				+ String.join(", ", sufijos) + " (use el prefijo " + PREFIJO_INTERNA + ")";
	}
}
