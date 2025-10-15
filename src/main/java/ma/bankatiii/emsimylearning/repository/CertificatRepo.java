package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Certificat;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CertificatRepo extends JpaRepository<Certificat, Long> {
    

    List<Certificat> findByEtudiantOrderByDateGenerationDesc(Etudiant etudiant);

    List<Certificat> findByCoursOrderByDateGenerationDesc(Cours cours);

    List<Certificat> findByEnseignantOrderByDateGenerationDesc(ma.bankatiii.emsimylearning.model.Enseignant enseignant);
    

    Optional<Certificat> findByEtudiantAndCours(Etudiant etudiant, Cours cours);

    boolean existsByEtudiantAndCours(Etudiant etudiant, Cours cours);

    List<Certificat> findByEtatOrderByDateGenerationDesc(Certificat.EtatCertificat etat);

    @Query("SELECT c FROM Certificat c WHERE c.dateGeneration >= :date ORDER BY c.dateGeneration DESC")
    List<Certificat> findRecentCertificats(@Param("date") java.time.LocalDateTime date);
} 