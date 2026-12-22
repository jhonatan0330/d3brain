package d3.configuration.domain;

public enum TipoValidacionPropiedad {
	LIBRE,
	VALORES_PERMITIDOS,
	REGEX,
	INTERNA_CAMPO,
	INTERNA_PROCESO,
	INTERNA_PLANTILLA,
	INTERNA_REPORTE,
	INTERNA_API,
	INTERNA_USUARIO,
	INTERNA_CATALOGO,
	INTERNA_PRODUCTO,
	INTERNA_TARIFARIO,
	INTERNA_COLOR,
	INTERNA_TEMPORIZADOR;

	public boolean esInterna() {
		return name().startsWith("INTERNA_");
	}

	public String getPrefijo() {
		if (esInterna())
			return "INTERNA:" + name().substring("INTERNA_".length());
		switch (this) {
		case REGEX:
			return "REGEX:";
		case VALORES_PERMITIDOS:
			return "OPCIONES:";
		default:
			return "LIBRE";
		}
	}

	public static TipoValidacionPropiedad interna(String sufijo) {
		if (sufijo == null)
			return null;
		try {
			return valueOf("INTERNA_" + sufijo.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
