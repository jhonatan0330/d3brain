package d3.configuration.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import d3.shared.application.D3Utils;
import d3.shared.domain.ServerException;
import d3.shared.domain.SharedConstants;

public final class ValoresPermitidosUtil {

	public static final String FORMATO = "CODIGO=Descripcion;;CODIGO=Descripcion";
	public static final String EJEMPLO = "S=Sumando;;R=Restando";

	private ValoresPermitidosUtil() {
	}

	public static Map<String, String> parsear(String texto) throws ServerException {
		Map<String, String> opciones = new LinkedHashMap<String, String>();
		String contenido = D3Utils.cleanStartEndSpaces(texto);
		if (contenido == null || contenido.isEmpty())
			return opciones;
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
}
