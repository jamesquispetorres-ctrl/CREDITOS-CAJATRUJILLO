package pe.cajatrujillo.creditos.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.cajatrujillo.creditos.dto.ClienteRequest;
import pe.cajatrujillo.creditos.model.Cliente;
import pe.cajatrujillo.creditos.model.SolicitudCredito;
import pe.cajatrujillo.creditos.service.ClienteService;

import java.util.List;

/**
 * CONTROLADOR (MVC) – Capa de presentación de la API.
 * Recibe las peticiones de la Vista (React), delega en ClienteService y devuelve JSON.
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) { this.clienteService = clienteService; }

    /** CU02 Registrar cliente. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ASESOR')")
    public Cliente registrar(@Valid @RequestBody ClienteRequest request) {
        return clienteService.registrar(request);
    }

    /** CU03 Consultar cliente por documento o nombre. */
    @GetMapping
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA')")
    public List<Cliente> buscar(@RequestParam(required = false) String documento,
                                @RequestParam(required = false) String nombre) {
        return clienteService.buscar(documento, nombre);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA')")
    public Cliente obtener(@PathVariable int id) {
        return clienteService.obtener(id);
    }

    /** Usado por el CU04 para buscar al cliente antes de registrar la solicitud. */
    @GetMapping("/documento/{numero}")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA')")
    public Cliente obtenerPorDocumento(@PathVariable String numero) {
        return clienteService.obtenerPorDocumento(numero);
    }

    @GetMapping("/{id}/solicitudes")
    @PreAuthorize("hasAnyRole('ASESOR','ANALISTA')")
    public List<SolicitudCredito> solicitudes(@PathVariable int id) {
        return clienteService.solicitudesDelCliente(id);
    }
}
