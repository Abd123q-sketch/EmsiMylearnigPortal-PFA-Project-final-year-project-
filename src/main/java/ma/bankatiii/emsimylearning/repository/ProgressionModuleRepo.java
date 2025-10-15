package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.ProgressionModule;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProgressionModuleRepo extends JpaRepository<ProgressionModule, Long> {
    List<ProgressionModule> findByModule(Module module);
    Optional<ProgressionModule> findByEtudiantAndModule(Etudiant etudiant, Module module);
    List<ProgressionModule> findByEtudiantAndModule_Cours(Etudiant etudiant, Cours cours);
    @Query("SELECT pm FROM ProgressionModule pm WHERE pm.etudiant.id = :etudiantId AND pm.module.cours.id = :coursId")
    java.util.List<ProgressionModule> findProgressionsByEtudiantAndCours(@Param("etudiantId") Long etudiantId, @Param("coursId") Long coursId);
} 