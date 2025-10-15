package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Cours, Long> {

    @Query("SELECT DISTINCT c FROM Cours c " +
           "LEFT JOIN FETCH c.modules " +
           "LEFT JOIN FETCH c.evaluation_finale " +
           "WHERE c.id = :id")
    Optional<Cours> findByIdWithAllDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT c FROM Cours c " +
           "LEFT JOIN FETCH c.groupes " +
           "WHERE c.id = :id")
    Optional<Cours> findByIdWithGroups(@Param("id") Long id);
} 