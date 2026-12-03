package d3.upload.application;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import d3.shared.application.SessionContext;
import d3.shared.domain.ServerException;
import d3.upload.domain.CargaArchivoDTO;
import d3.users.application.ServidorSvc;
import d3.users.domain.ServidorDTO;

@Service("uploadService")
public class UploadSvc {

	private final CargaArchivoSvc cargaService;
	private final ServidorSvc servidorService;

	public UploadSvc(@Lazy CargaArchivoSvc cargaService, @Lazy ServidorSvc servidorService) {
		this.cargaService = cargaService;
		this.servidorService = servidorService;
	}

	public String uploadFile(byte[] bytes, String name, String typeFile, String pVisibility) throws ServerException {
		return uploadFileDTO(bytes, name, typeFile, pVisibility).getUrl();
	}

	public CargaArchivoDTO uploadFileDTO(byte[] bytes, String name, String typeFile, String pVisibility)
			throws ServerException {
		if (typeFile == null)
			typeFile = "files";
		CargaArchivoDTO registro = new CargaArchivoDTO();
		registro.setFechaInicio(new Date());
		registro.setSize(bytes.length);
		registro.setUsuario(SessionContext.getCurrentUserOrNull());
		ServidorDTO _server = servidorService.resolveServer();
		registro.setServidor(_server.getLlaveTabla());

		try {
			registro.setUrl(uploadWithServer(_server, bytes, name, typeFile, pVisibility));
		} catch (Exception e) {
			registro.setError(e.getMessage());
			throw new ServerException(e.getMessage(), e);
		} finally {
			cargaService.guardar(registro);
		}
		return registro;
	}

	private String uploadWithServer(ServidorDTO pServer, byte[] pBytes, String pName, String pType, String pVisibility)
			throws IOException, ServerException {
		if (pServer == null || pServer.getTipo() == null)
			return null;
		if (pServer.getTipo().equals(ServidorDTO.FTP)) {
			return uploadToFTP(pServer, pBytes, pName, pType);
		}
		return uploadToLocal(pServer, pBytes, pName, pType, pVisibility);

	}

	private String uploadToLocal(ServidorDTO pServer, byte[] pBytes, String pName, String pType, String pVisibility)
			throws IOException, ServerException {

		String baseDir = Optional.ofNullable(pServer.getBase())
				.orElseThrow(() -> new ServerException("No se configuró la carpeta base para almacenamiento local"));

		Calendar cal = Calendar.getInstance();
		String year = String.valueOf(cal.get(Calendar.YEAR));
		String month = String.format("%02d", cal.get(Calendar.MONTH) + 1);
		String day = String.format("%02d", cal.get(Calendar.DAY_OF_MONTH));

		Path uploadDir = Paths.get(baseDir, pVisibility, pType, year, month, day);
		Files.createDirectories(uploadDir);

		String extension = getExtension(pName);
		String uniqueName = UUID.randomUUID().toString().replace("-", "") + extension;
		Path filePath = uploadDir.resolve(uniqueName);

		Files.write(filePath, pBytes, StandardOpenOption.CREATE_NEW);

		return filePath.toString().replace(baseDir, "");
	}

	private String uploadToFTP(ServidorDTO server, byte[] bytes, String name, String type) throws ServerException {

		FTPClient ftpClient = new FTPClient();
		String host = server.getUrl();
		int port = 21;
		String user = server.getUsuario();
		String pass = server.getClave();
		String urlBase = server.getUrlConexion();
		String folderBase = server.getBase();

		if (host == null || user == null || pass == null)
			throw new ServerException("Parámetros FTP incompletos");

		if (urlBase == null)
			throw new ServerException("No se configuró la URL base del servidor FTP");

		if (folderBase == null)
			throw new ServerException("No se configuró la carpeta base del servidor FTP");

		String extension = getExtension(name);
		String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

		String finalUrl;
		try {
			ftpClient.connect(host, port);
			int reply = ftpClient.getReplyCode();
			if (!FTPReply.isPositiveCompletion(reply))
				throw new ServerException("Respuesta del servidor no positiva: " + showServerReply(ftpClient));

			if (!ftpClient.login(user, pass))
				throw new ServerException("No se pudo iniciar sesión en el servidor FTP");

			ftpClient.enterLocalPassiveMode();
			ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

			// Crear estructura de carpetas
			String remoteDir = buildFTPDirectory(ftpClient, folderBase, type);

			// Subir archivo
			boolean stored = ftpClient.storeFile(fileName, new ByteArrayInputStream(bytes));
			if (!stored)
				throw new ServerException("No se pudo subir el archivo. " + showServerReply(ftpClient));

			// Construir URL final
			finalUrl = new URI(urlBase + "/" + remoteDir + "/" + fileName).normalize().toString();

		} catch (IOException | URISyntaxException e) {
			throw new ServerException("Error en FTP: " + e.getMessage(), e);
		} finally {
			try {
				if (ftpClient.isConnected()) {
					ftpClient.logout();
					ftpClient.disconnect();
				}
			} catch (IOException ignore) {
			}
		}

		return finalUrl;
	}

	// --------------------------------------------------------
	// CREAR DIRECTORIOS EN FTP
	// --------------------------------------------------------
	private String buildFTPDirectory(FTPClient ftpClient, String base, String type) throws IOException {

		Calendar cal = Calendar.getInstance();
		String year = String.valueOf(cal.get(Calendar.YEAR));
		String month = String.format("%02d", cal.get(Calendar.MONTH) + 1);
		String day = String.format("%02d", cal.get(Calendar.DAY_OF_MONTH));

		List<String> dirs = Arrays.asList(base, type, year, month, day);
		StringBuilder currentPath = new StringBuilder();

		for (String dir : dirs) {
			if (dir == null || dir.isEmpty())
				continue;
			currentPath.append(dir).append("/");
			if (!ftpClient.changeWorkingDirectory(dir)) {
				ftpClient.makeDirectory(dir);
				ftpClient.changeWorkingDirectory(dir);
			}
		}

		return currentPath.toString().replaceAll("/$", "");
	}

	private String getExtension(String name) {
		if (name != null && name.contains(".")) {
			return name.substring(name.lastIndexOf("."));
		}
		return "";
	}

	private static String showServerReply(FTPClient ftpClient) {
		StringBuilder sb = new StringBuilder("SERVER: ");
		String[] replies = ftpClient.getReplyStrings();
		if (replies != null)
			for (String reply : replies)
				sb.append(reply).append(" ");
		return sb.toString();
	}

	public byte[] transformBase64ToPDF(String b64) {
		return Base64.getDecoder().decode(b64);
	}
}
