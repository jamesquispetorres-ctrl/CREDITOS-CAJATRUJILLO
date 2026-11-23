package pe.cajatrujillo.creditos.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.cajatrujillo.creditos.dto.EvaluacionRequest;
import pe.cajatrujillo.creditos.dto.ResultadoRequest;
import pe.cajatrujillo.creditos.dto.UsuarioAutenticado;
import pe.cajatrujillo.creditos.model.Evaluacion;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.EvaluacionService;

/** CONTROLADOR (MVC) – CU07 Registrar evaluación y CU08 Registrar resultado. */
@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    public EvaluacionController(EvaluacionService evaluacionService) { this.evaluacionService = evaluacionService; }

    /** CU07 (Analista). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ANALISTA')")
    public Evaluacion registrar(@Valid @RequestBody EvaluacionRequest request,
                                @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return evaluacionService.registrarEvaluacion(request, usuario.idUsuario());
    }

    /** CU08 (Aprobador). */
    @PostMapping("/solicitud/{idSolicitud}/resultado")
    @PreAuthorize("hasRole('APROBADOR')")
    public SolicitudCredito registrarResultado(@PathVariable int idSolicitud, @Valid @RequestBody ResultadoRequest request,
                                               @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return evaluacionService.registrarResultado(idSolicitud, request, usuario.idUsuario());
    }

    @GetMapping("/solicitud/{idSolicitud}")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA','APROBADOR')")
    public Evaluacion obtener(@PathVariable int idSolicitud) {
        return evaluacionService.obtenerPorSolicitud(idSolicitud);
    }
}
