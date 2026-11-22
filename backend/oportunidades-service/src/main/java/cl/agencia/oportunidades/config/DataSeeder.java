package cl.agencia.oportunidades.config;

import cl.agencia.oportunidades.model.Oportunidad;
import cl.agencia.oportunidades.repository.OportunidadRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final OportunidadRepository repository;

    public DataSeeder(OportunidadRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        LocalDate hoy = LocalDate.now();
        repository.save(crear("Activación Feria de Beneficios", "Municipalidad Ciudad Demo", "JORNADA_BENEFICIOS",
                "CONTACTO_PENDIENTE", "ALTA", hoy.plusDays(6), "Puente Alto", "Región Metropolitana",
                "Usuario Demo 1", "Dato ficticio de ejemplo"));
        repository.save(crear("Activación Día del Trabajador", "Empresa Ficticia S.A.", "ACTIVIDAD_TRABAJADORES",
                "PROPUESTA_ENVIADA", "MEDIA", hoy.plusDays(18), "Santiago", "Región Metropolitana",
                "Usuario Demo 1", "Dato ficticio de ejemplo"));
        repository.save(crear("Stand Feria Empresarial", "Asociación Demo de Ferias", "FERIA_EMPRESARIAL",
                "EN_ESPERA", "ALTA", hoy.plusDays(40), "Valparaíso", "Región de Valparaíso",
                "Usuario Demo 2", "Dato ficticio de ejemplo"));
    }

    private Oportunidad crear(String nombre, String organizacion, String tipo, String estado, String prioridad,
                              LocalDate fecha, String comuna, String region, String responsable, String notas) {
        Oportunidad o = new Oportunidad();
        o.setNombre(nombre);
        o.setOrganizacion(organizacion);
        o.setTipo(tipo);
        o.setEstado(estado);
        o.setPrioridad(prioridad);
        o.setFechaEvento(fecha);
        o.setComuna(comuna);
        o.setRegion(region);
        o.setResponsable(responsable);
        o.setNotas(notas);
        return o;
    }
}
