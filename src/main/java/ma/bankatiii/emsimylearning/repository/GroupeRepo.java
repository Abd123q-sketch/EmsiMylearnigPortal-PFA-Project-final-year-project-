package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Groupe;
import ma.bankatiii.emsimylearning.model.Enseignant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupeRepo extends JpaRepository<Groupe, Long> {
    List<Groupe> findByGroupeContainingIgnoreCase(String groupe);
    List<Groupe> findByEnseignantsContaining(Enseignant enseignant);
    
    @Query("SELECT e FROM Groupe g JOIN g.enseignants e WHERE g.id = :groupeId")
    List<Enseignant> findEnseignantsByGroupeId(@Param("groupeId") Long groupeId);
}
