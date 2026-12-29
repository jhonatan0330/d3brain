package d3.report.domain;

import d3.shared.domain.ServerException;

public enum MotorReporte {

	POSTGRES("org.postgresql.Driver", "jdbc:postgresql:"),
	SQLSERVER("com.microsoft.sqlserver.jdbc.SQLServerDriver", "jdbc:sqlserver:");

	private final String driverClass;
	private final String prefijoUrl;

	MotorReporte(String driverClass, String prefijoUrl) {
		this.driverClass = driverClass;
		this.prefijoUrl = prefijoUrl;
	}

	public String getDriverClass() {
		return driverClass;
	}

	public String getPrefijoUrl() {
		return prefijoUrl;
	}

	public static MotorReporte desdeCodigoOpcional(String codigo) {
		if (codigo == null)
			return null;
		String limpio = codigo.trim().toUpperCase();
		if ("POSTGRES".equals(limpio) || "POSTGRESQL".equals(limpio) || "PG".equals(limpio))
			return POSTGRES;
		if ("SQLSERVER".equals(limpio) || "SQL_SERVER".equals(limpio) || "MSSQL".equals(limpio))
			return SQLSERVER;
		return null;
	}

	public static MotorReporte desdeUrl(String url) throws ServerException {
		if (url != null) {
			String normalizada = url.trim().toLowerCase();
			for (MotorReporte motor : values()) {
				if (normalizada.startsWith(motor.getPrefijoUrl()))
					return motor;
			}
		}
		throw new ServerException(
				"No se reconoce el motor JDBC de CONNECTION_STRING_DB. Use una URL que inicie con jdbc:postgresql: o jdbc:sqlserver:, o anteponga el motor como POSTGRES;;url;;user;;pass o SQLSERVER;;url;;user;;pass",
				false);
	}
}
