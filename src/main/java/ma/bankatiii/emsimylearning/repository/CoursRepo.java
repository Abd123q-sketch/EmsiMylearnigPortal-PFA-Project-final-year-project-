package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CoursRepo extends JpaRepository<Cours, Long> {

    List<Cours> findByEnseignantId(Long enseignantId);

    @Query("SELECT c FROM Cours c JOIN c.groupes g JOIN g.etudiants e " +
           "WHERE e.id = :etudiantId")
    List<Cours> findByGroupes_EtudiantsId(@Param("etudiantId") Long etudiantId);

    long countByEnseignantId(Long enseignantId);
}
