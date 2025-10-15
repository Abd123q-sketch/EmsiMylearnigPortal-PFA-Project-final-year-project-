package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Enseignant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EnseignantRepo extends JpaRepository<Enseignant, Long> {

    public Enseignant findByEmailAndPassword(String email , String password);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);


    @Query("SELECT MAX(e.id) FROM Enseignant e")
    Long findMaxId();

    @Query("SELECT e FROM Enseignant e JOIN e.groupeList g WHERE g.id = :groupeId")
    List<Enseignant> findAllByGroupeId(@Param("groupeId") Long groupeId);




}
