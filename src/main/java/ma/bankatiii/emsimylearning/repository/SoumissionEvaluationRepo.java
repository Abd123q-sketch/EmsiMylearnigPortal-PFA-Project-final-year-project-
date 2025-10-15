package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.SoumissionEvaluation;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Evaluation_finale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SoumissionEvaluationRepo extends JpaRepository<SoumissionEvaluation, Long> {
    Optional<SoumissionEvaluation> findByEtudiantAndEvaluationFinale(Etudiant etudiant, Evaluation_finale evaluationFinale);
    List<SoumissionEvaluation> findByEvaluationFinale(Evaluation_finale evaluationFinale);
    @Query("SELECT se FROM SoumissionEvaluation se WHERE se.etudiant.id = :etudiantId AND se.evaluationFinale.cours.id = :coursId")
    java.util.List<SoumissionEvaluation> findSoumissionsByEtudiantAndCours(@Param("etudiantId") Long etudiantId, @Param("coursId") Long coursId);
} 