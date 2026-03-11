package med.voll.api.domain.topico;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TopicoRepository extends JpaRepository<Topico, Long> {

    boolean existsByTituloAndMensaje(String titulo, String mensaje);

    @Query("SELECT t FROM Topico t WHERE LOWER(t.curso) LIKE LOWER(CONCAT('%', :curso, '%')) AND YEAR(t.fechaCreacion) = :anio")
    Page<Topico> findByCursoAndAnio(String curso, int anio, Pageable paginacion);
}
