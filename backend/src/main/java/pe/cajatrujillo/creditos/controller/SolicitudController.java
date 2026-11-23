package pe.cajatrujillo.creditos.controller;

import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.cajatrujillo.creditos.dto.CambioEstadoRequest;
import pe.cajatrujillo.creditos.dto.FiltroSolicitud;
import pe.cajatrujillo.creditos.dto.ResumenEstadoDTO;
import pe.cajatrujillo.creditos.dto.SolicitudDetalleDTO;
import pe.cajatrujillo.creditos.dto.SolicitudRequest;
import pe.cajatrujillo.creditos.dto.UsuarioAutenticado;
import pe.cajatrujillo.creditos.model.Documento;
import pe.cajatrujillo.creditos.model.HistorialEstado;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.AlmacenamientoService;
import pe.cajatrujillo.creditos.service.SolicitudService;
import pe.cajatrujillo.creditos.service.impl.SolicitudServiceImpl;

import java.time.LocalDate;
import java.util.List;

/**
 * CONTROLADOR (MVC) – Solicitudes de crédito (CU04, CU05, CU06, CU09).
 * Flujo: Vista (React) → SolicitudController → SolicitudService → SolicitudCreditoDAO → MySQL.
 */
@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final SolicitudService solicitudService;
    private final AlmacenamientoService almacenamientoService;

    public SolicitudController(SolicitudService solicitudService, AlmacenamientoService almacenamientoService) {
        this.solicitudService = solicitudService;
        this.almacenamientoService = almacenamientoService;
    }

    /** CU04 Registrar solicitud con documentos adjuntos (multipart/form-data). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ASESOR')")
    public SolicitudCredito registrar(@Valid @RequestPart("solicitud") SolicitudRequest solicitud,
                                      @RequestPart(value = "archivos", required = false) List<MultipartFile> archivos,
                                      @RequestParam(value = "tiposDocumento", required = false) List<String> tiposDocumento,
                                      @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return solicitudService.registrar(solicitud, archivos, tiposDocumento, usuario.idUsuario());
    }

    /** CU04 Registrar solicitud sin adjuntos (JSON), útil para Postman. */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ASESOR')")
    public SolicitudCredito registrarJson(@Valid @RequestBody SolicitudRequest solicitud,
                                          @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return solicitudService.registrar(solicitud, null, null, usuario.idUsuario());
    }

    @PostMapping(value = "/{id}/documentos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA')")
    public Documento adjuntar(@PathVariable int id, @RequestPart("archivo") MultipartFile archivo,
                              @RequestParam(value = "tipo", required = false) String tipo) {
        return solicitudService.adjuntarDocumento(id, archivo, tipo);
    }

    @GetMapping("/tipos-credito")
    public List<String> tiposCredito() {
        return SolicitudServiceImpl.TIPOS_CREDITO;
    }

    /** CU05 Consultar solicitudes con filtros por estado, fechas y cliente. */
    @GetMapping
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA','APROBADOR')")
    public List<SolicitudCredito> listar(@RequestParam(required = false) String estado,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                         @RequestParam(required = false) String cliente) {
        return solicitudService.listar(new FiltroSolicitud(estado, desde, hasta, cliente));
    }

    /** Totales por estado para el Dashboard (todos los roles). */
    @GetMapping("/resumen")
    public List<ResumenEstadoDTO> resumen() {
        return solicitudService.resumenPorEstado();
    }

    /** CU05 / CU09 Detalle y seguimiento. */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA','APROBADOR')")
    public SolicitudDetalleDTO detalle(@PathVariable int id) {
        return solicitudService.obtenerDetalle(id);
    }

    /** CU09 Línea de tiempo del historial de estados. */
    @GetMapping("/{id}/historial")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA','APROBADOR')")
    public List<HistorialEstado> historial(@PathVariable int id) {
        return solicitudService.historial(id);
    }

    /** CU06 Actualizar estado de solicitud. */
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA')")
    public SolicitudCredito cambiarEstado(@PathVariable int id, @Valid @RequestBody CambioEstadoRequest request) {
        return solicitudService.cambiarEstado(id, request);
    }

    /** Descarga de un documento adjunto. */
    @GetMapping("/documentos/{idDocumento}")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA','APROBADOR')")
    public ResponseEntity<Resource> descargar(@PathVariable int idDocumento) {
        Documento d = solicitudService.obtenerDocumento(idDocumento);
        Resource archivo = almacenamientoService.cargar(d.getNombreArchivo());
        MediaType tipo = MediaTypeFactory.getMediaType(d.getNombreArchivo()).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(d.getNombreArchivo()).build().toString())
                .body(archivo);
    }
}
