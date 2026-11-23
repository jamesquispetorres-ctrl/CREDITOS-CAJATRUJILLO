package pe.cajatrujillo.creditos.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/** CAPA DE NEGOCIO: guarda y recupera los archivos adjuntos en la carpeta uploads/. */
public interface AlmacenamientoService {
    /** Valida y guarda el archivo; devuelve el nombre con el que quedó almacenado. */
    String guardar(int idSolicitud, MultipartFile archivo);
    Resource cargar(String nombreArchivo);
}
