package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.VideoSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoSessionRepo extends JpaRepository<VideoSession, Long> {
    List<VideoSession> findByEnseignantId(Long enseignantId);
    List<VideoSession> findByCoursId(Long coursId);
    List<VideoSession> findByParticipantsId(Long etudiantId);
    VideoSession findBySessionId(String sessionId);
    
    @Query("SELECT vs FROM VideoSession vs JOIN vs.cours c JOIN c.etudiants e WHERE e.id = :etudiantId AND vs.isActive = true")
    List<VideoSession> findByCours_EtudiantsId(@Param("etudiantId") Long etudiantId);
    
    // Nouvelle requête pour trouver les sessions vidéo des cours auxquels l'étudiant est inscrit via les groupes
    @Query("SELECT DISTINCT vs FROM VideoSession vs " +
           "JOIN vs.cours c " +
           "JOIN c.groupes g " +
           "JOIN g.etudiants e " +
           "WHERE e.id = :etudiantId AND vs.isActive = true")
    List<VideoSession> findByCoursGroupesEtudiantsId(@Param("etudiantId") Long etudiantId);
} 