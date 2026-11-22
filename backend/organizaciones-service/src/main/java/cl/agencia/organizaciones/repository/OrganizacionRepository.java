package cl.agencia.organizaciones.repository;

import cl.agencia.organizaciones.model.Organizacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizacionRepository extends JpaRepository<Organizacion, Long> {

    List<Organizacion> findAllByOrderByNombreAsc();

    List<Organizacion> findByRegionOrderByNombreAsc(String region);
}
