package d3.report.infrastructure;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import d3.multitenancy.application.TenantContext;
import d3.report.domain.DescriptorConexionReporte;
import d3.shared.domain.ServerException;

@Component
public class ReportConnectionResolver implements DisposableBean {

	private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}:]+)(?::([^}]*))?\\}");

	private final Environment env;
	private final ConcurrentHashMap<String, PooledDataSource> pools = new ConcurrentHashMap<String, PooledDataSource>();
	private final Object bloqueoPools = new Object();

	public ReportConnectionResolver(Environment env) {
		this.env = env;
	}

	public DataSource obtenerDataSource(String connectionString) throws ServerException {
		DescriptorConexionReporte descriptor = DescriptorConexionReporte.parsear(connectionString);
		String url = resolverVariables(descriptor.getUrl());
		String usuario = resolverVariables(descriptor.getUsuario());
		String contrasena = resolverVariables(descriptor.getContrasena());
		if (url == null || url.trim().isEmpty())
			throw new ServerException("CONNECTION_STRING_DB resolvio una URL vacia", false);
		String tenantId = TenantContext.getCurrentTenant();
		if (tenantId == null || tenantId.isBlank())
			tenantId = env.getProperty("tenant.default-id", "default");
		String llaveCache = sha256(
				descriptor.getMotor().name() + "|" + url + "|" + usuario + "|" + contrasena + "|" + tenantId);
		PooledDataSource pool = pools.get(llaveCache);
		if (pool == null) {
			synchronized (bloqueoPools) {
				pool = pools.get(llaveCache);
				if (pool == null) {
					pool = crearPool(descriptor.getMotor().getDriverClass(), url, usuario, contrasena);
					pools.put(llaveCache, pool);
				}
			}
		}
		return pool;
	}

	public Connection obtenerConexion(String connectionString) throws ServerException {
		try {
			return obtenerDataSource(connectionString).getConnection();
		} catch (SQLException e) {
			throw new ServerException(
					"No se pudo conectar a la base de datos externa del reporte (SQLState=" + e.getSQLState()
							+ "). Verifique URL, puerto, base de datos y credenciales del servidor externo",
					false);
		}
	}

	private PooledDataSource crearPool(String driver, String url, String usuario, String contrasena) throws ServerException {
		try {
			PooledDataSource ds = new PooledDataSource();
			ds.setDriver(driver);
			ds.setUrl(url);
			ds.setUsername(usuario);
			ds.setPassword(contrasena);
			ds.setPoolMaximumActiveConnections(env.getProperty("report.external.pool-max-active", Integer.class, 10));
			ds.setPoolMaximumIdleConnections(env.getProperty("report.external.pool-max-idle", Integer.class, 5));
			ds.setPoolMaximumCheckoutTime(env.getProperty("report.external.pool-checkout-time-ms", Integer.class, 30000));
			ds.setPoolTimeToWait(env.getProperty("report.external.pool-time-to-wait-ms", Integer.class, 20000));
			ds.setPoolPingEnabled(true);
			ds.setPoolPingQuery("SELECT 1");
			return ds;
		} catch (RuntimeException e) {
			throw new ServerException(
					"No se pudo inicializar el pool JDBC para CONNECTION_STRING_DB del motor " + driver, false);
		}
	}

	private String resolverVariables(String valor) throws ServerException {
		if (valor == null)
			return null;
		List<String> faltantes = new ArrayList<String>();
		Matcher matcher = PLACEHOLDER.matcher(valor);
		while (matcher.find()) {
			String nombre = matcher.group(1);
			String defecto = matcher.group(2);
			if (defecto == null && env.getProperty(nombre) == null && System.getenv(nombre) == null)
				faltantes.add(nombre);
		}
		if (!faltantes.isEmpty())
			throw new ServerException(
					"CONNECTION_STRING_DB referencia variables de entorno no definidas: " + String.join(", ", faltantes),
					false);
		try {
			return env.resolveRequiredPlaceholders(valor);
		} catch (IllegalArgumentException e) {
			throw new ServerException("No se pudieron resolver las variables ${...} de CONNECTION_STRING_DB", false);
		}
	}

	private String sha256(String texto) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder(hash.length * 2);
			for (byte b : hash)
				sb.append(String.format("%02x", b));
			return sb.toString();
		} catch (Exception e) {
			throw new IllegalStateException("SHA-256 no disponible", e);
		}
	}

	@Override
	public void destroy() throws Exception {
		for (PooledDataSource pool : pools.values()) {
			try {
				pool.forceCloseAll();
			} catch (Exception ex) {
				continue;
			}
		}
		pools.clear();
	}
}
