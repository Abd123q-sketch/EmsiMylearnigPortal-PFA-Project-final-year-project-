package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Groupe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EtudiantRepo extends JpaRepository<Etudiant, Long> {

   public Etudiant findByEmailAndPassword(String email , String password);

   @Query("SELECT e FROM Etudiant e LEFT JOIN FETCH e.groupe WHERE e.id = :etudiantId")
   Optional<Etudiant> findByIdWithGroupe(@Param("etudiantId") Long etudiantId);

   List<Etudiant> findByGroupe_Id(Long id);

   @Query("SELECT e FROM Etudiant e JOIN FETCH e.groupe g JOIN FETCH g.enseignants WHERE e.email = :email")
   Etudiant findByEmailWithGroupeAndEnseignants(@Param("email") String email);


   public Etudiant findById(int etudiantid ) ;

}
