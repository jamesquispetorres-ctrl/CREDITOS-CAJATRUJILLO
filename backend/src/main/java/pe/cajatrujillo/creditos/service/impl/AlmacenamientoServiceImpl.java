package pe.cajatrujillo.creditos.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pe.cajatrujillo.creditos.exception.NegocioException;
import pe.cajatrujillo.creditos.exception.RecursoNoEncontradoException;
import pe.cajatrujillo.creditos.service.AlmacenamientoService;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

/** CAPA DE NEGOCIO – Guarda los adjuntos en disco (carpeta uploads/); sus metadatos van a la tabla documento. */
@Service
public class AlmacenamientoServiceImpl implements AlmacenamientoService {

    private static final List<String> EXTENSIONES = List.of("pdf", "jpg", "jpeg", "png");
    private final Path carpeta;

    public AlmacenamientoServiceImpl(@Value("${app.uploads.dir:uploads}") String directorio) {
        this.carpeta = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Override
    public String guardar(int idSolicitud, MultipartFile archivo) {
        String original = archivo.getOriginalFilename() == null ? "archivo" : Path.of(archivo.getOriginalFilename()).getFileName().toString();
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!EXTENSIONES.contains(extension)) {
            throw new NegocioException("Formato de archivo no permitido (" + original + "). Solo se aceptan PDF, JPG o PNG.");
        }
        String limpio = original.replaceAll("[^A-Za-z0-9._-]", "_");
        String nombre = "sol" + idSolicitud + "_" + System.currentTimeMillis() + "_" + limpio;
        if (nombre.length() > 120) {
            nombre = nombre.substring(0, 115 - extension.length()) + "." + extension;
        }
        try (InputStream in = archivo.getInputStream()) {
            Files.createDirectories(carpeta);
            Files.copy(in, carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
            return nombre;
        } catch (IOException e) {
            throw new NegocioException("No se pudo guardar el archivo " + original + ".");
        }
    }

    @Override
    public Resource cargar(String nombreArchivo) {
        try {
            Path ruta = carpeta.resolve(nombreArchivo).normalize();
            if (!ruta.startsWith(carpeta) || !Files.exists(ruta)) {
                throw new RecursoNoEncontradoException("El archivo no se encuentra en el servidor.");
            }
            return new UrlResource(ruta.toUri());
        } catch (MalformedURLException e) {
            throw new RecursoNoEncontradoException("El archivo no se encuentra en el servidor.");
        }
    }
}
