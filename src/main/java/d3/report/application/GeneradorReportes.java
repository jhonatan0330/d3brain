package d3.report.application;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.sql.DataSource;

import d3.configuration.domain.PropiedadDTO;
import d3.shared.application.ProcessTemplate;
import d3.shared.domain.ServerException;
import net.sf.jasperreports.engine.JRParameter;

public class GeneradorReportes {

	private static final Logger LOGGER = Logger.getLogger(GeneradorReportes.class.getName());

	private Connection conexion;
	private JasperReportCache cache;
	private String reportKey;
	private final ProcessTemplate processTemplate;

	public Connection getConexion() {
		return conexion;
	}

	public GeneradorReportes(Connection conexionSource, JasperReportCache pCache, String pReportKey,
			ProcessTemplate pProcessTemplate) throws Exception {
		if (conexionSource == null)
			throw new ServerException("Conexion de base de datos del reporte nula", false);
		conexion = conexionSource;
		this.cache = pCache;
		this.reportKey = pReportKey;
		this.processTemplate = pProcessTemplate;
	}

	public GeneradorReportes(DataSource dataSource, JasperReportCache pCache, String pReportKey,
			ProcessTemplate pProcessTemplate) throws Exception {
		if (dataSource == null)
			throw new ServerException("DataSource de base de datos del reporte nulo", false);
		this.cache = pCache;
		this.reportKey = pReportKey;
		this.processTemplate = pProcessTemplate;
		try {
			conexion = dataSource.getConnection();
		} catch (SQLException e) {
			throw new ServerException("No se pudo abrir conexion desde el DataSource del reporte (SQLState="
					+ e.getSQLState() + ")", false);
		}
	}

	public byte[] generarReporteExcel(String pNombreReporte, Map<String, Object> pParametrosReporte) throws Exception {
		if (pParametrosReporte != null) {
			pParametrosReporte.put(JRParameter.IS_IGNORE_PAGINATION, true);
		}
		try {
			return ReportesUtil.exportarReporteExcel(pNombreReporte, pParametrosReporte, conexion, cache, reportKey);
		} catch (Exception e) {
			throw e;
		} finally {
			closeConnection();
		}
	}

	public byte[] generarReportePDF(String pNombreReporte, Map<String, Object> pParametrosReporte) throws Exception {
		try {
			return ReportesUtil.exportarReportePDF(pNombreReporte, pParametrosReporte, conexion, cache, reportKey);
		} catch (Exception e) {
			throw e;
		} finally {
			closeConnection();
		}
	}

	public byte[] generarReporteHTML(String pNombreReporte, Map<String, Object> pParametrosReporte) throws Exception {
		try {
			return ReportesUtil.exportarReporteHTML(pNombreReporte, pParametrosReporte, conexion, cache, reportKey);
		} catch (Exception e) {
			throw e;
		} finally {
			closeConnection();
		}
	}

	public byte[] generarReporteFreeMarker(String templateFTL, List<PropiedadDTO> query,
			List<PropiedadDTO> queryEncabezado, Map<String, Object> pParametrosReporte) throws Exception {
		try {
			if (pParametrosReporte == null)
				pParametrosReporte = new HashMap<String, Object>();
			if (query != null && !query.isEmpty()) {

				for (PropiedadDTO propiedadDTO : query) {
					pParametrosReporte.put(propiedadDTO.getMotivo(),
							ReportRowsFromSql.consultar(propiedadDTO.getValor(), pParametrosReporte, conexion));
				}
			}
			if (queryEncabezado != null && !queryEncabezado.isEmpty()) {

				for (PropiedadDTO propiedadDTO : queryEncabezado) {
					List<Map<String, Object>> encabezado = ReportRowsFromSql.consultar(propiedadDTO.getValor(),
							pParametrosReporte, conexion);
					if (encabezado != null && !encabezado.isEmpty())
						pParametrosReporte.put(propiedadDTO.getMotivo(), encabezado.get(0));
				}
			}

			return processTemplate.generateOutputFile(templateFTL, pParametrosReporte).getBytes(StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw e;
		} finally {
			closeConnection();
		}
	}

	public void closeConnection() {
		try {
			if (conexion != null)
				conexion.close();
		} catch (Exception ex) {
			LOGGER.log(Level.WARNING, "No se pudo cerrar la conexion del reporte", ex);
		} finally {
			conexion = null;
		}
	}
}
