package cl.agencia.organizaciones.config;

import cl.agencia.organizaciones.model.Organizacion;
import cl.agencia.organizaciones.repository.OrganizacionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final OrganizacionRepository repository;

    public DataSeeder(OrganizacionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(crear("Municipalidad Ciudad Demo", "Municipalidad", "Servicios públicos",
                "Puente Alto", "Región Metropolitana"));
        repository.save(crear("Empresa Ficticia S.A.", "Empresa", "Retail",
                "Santiago", "Región Metropolitana"));
        repository.save(crear("Asociación Demo de Ferias", "Organizador de eventos", "Eventos",
                "Valparaíso", "Región de Valparaíso"));
        repository.save(crear("Instituto Ejemplo", "Institución privada", "Educación",
                "Concepción", "Región del Biobío"));
    }

    private Organizacion crear(String nombre, String tipo, String rubro, String comuna, String region) {
        Organizacion o = new Organizacion();
        o.setNombre(nombre);
        o.setTipo(tipo);
        o.setRubro(rubro);
        o.setComuna(comuna);
        o.setRegion(region);
        return o;
    }
}
