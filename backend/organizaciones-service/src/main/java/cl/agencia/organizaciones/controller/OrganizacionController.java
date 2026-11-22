package cl.agencia.organizaciones.controller;

import cl.agencia.organizaciones.model.Organizacion;
import cl.agencia.organizaciones.repository.OrganizacionRepository;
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
@RequestMapping("/api/organizaciones")
public class OrganizacionController {

    private final OrganizacionRepository repository;

    public OrganizacionController(OrganizacionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Organizacion> listar(@RequestParam(required = false) String region) {
        if (region == null || region.isBlank()) {
            return repository.findAllByOrderByNombreAsc();
        }
        return repository.findByRegionOrderByNombreAsc(region);
    }

    @GetMapping("/{id}")
    public Organizacion obtener(@PathVariable Long id) {
        return buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Organizacion crear(@Valid @RequestBody Organizacion datos) {
        datos.setId(null);
        return repository.save(datos);
    }

    @PutMapping("/{id}")
    public Organizacion actualizar(@PathVariable Long id, @Valid @RequestBody Organizacion datos) {
        Organizacion actual = buscar(id);
        actual.setNombre(datos.getNombre());
        actual.setTipo(datos.getTipo());
        actual.setRubro(datos.getRubro());
        actual.setComuna(datos.getComuna());
        actual.setRegion(datos.getRegion());
        return repository.save(actual);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        repository.delete(buscar(id));
    }

    private Organizacion buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organización no encontrada"));
    }
}
