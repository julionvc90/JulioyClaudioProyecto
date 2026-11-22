package cl.agencia.oportunidades.controller;

import cl.agencia.oportunidades.model.Oportunidad;
import cl.agencia.oportunidades.repository.OportunidadRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/oportunidades")
public class OportunidadController {

    private final OportunidadRepository repository;

    public OportunidadController(OportunidadRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Oportunidad> listar(@RequestParam(required = false) String estado) {
        if (estado == null || estado.isBlank()) {
            return repository.findAllByOrderByFechaEventoAsc();
        }
        return repository.findByEstadoOrderByFechaEventoAsc(estado);
    }

    @GetMapping("/{id}")
    public Oportunidad obtener(@PathVariable Long id) {
        return buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Oportunidad crear(@Valid @RequestBody Oportunidad datos) {
        datos.setId(null);
        return repository.save(datos);
    }

    @PutMapping("/{id}")
    public Oportunidad actualizar(@PathVariable Long id, @Valid @RequestBody Oportunidad datos) {
        Oportunidad actual = buscar(id);
        actual.setNombre(datos.getNombre());
        actual.setOrganizacion(datos.getOrganizacion());
        actual.setTipo(datos.getTipo());
        actual.setEstado(datos.getEstado());
        actual.setPrioridad(datos.getPrioridad());
        actual.setFechaEvento(datos.getFechaEvento());
        actual.setComuna(datos.getComuna());
        actual.setRegion(datos.getRegion());
        actual.setResponsable(datos.getResponsable());
        actual.setNotas(datos.getNotas());
        return repository.save(actual);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        repository.delete(buscar(id));
    }

    private Oportunidad buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Oportunidad no encontrada"));
    }
}
