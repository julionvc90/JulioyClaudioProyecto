package cl.agencia.oportunidades.repository;

import cl.agencia.oportunidades.model.Oportunidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OportunidadRepository extends JpaRepository<Oportunidad, Long> {

    List<Oportunidad> findAllByOrderByFechaEventoAsc();

    List<Oportunidad> findByEstadoOrderByFechaEventoAsc(String estado);
}
