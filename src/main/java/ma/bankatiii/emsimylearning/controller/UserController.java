package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.model.Administration;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import ma.bankatiii.emsimylearning.repository.EnseignantRepo;
import ma.bankatiii.emsimylearning.repository.AdminRepo;
import ma.bankatiii.emsimylearning.repository.GroupeRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private EtudiantRepo etudiantRepo;
    
    @Autowired
    private EnseignantRepo enseignantRepo;
    
    @Autowired
    private AdminRepo adminRepo;
    
    @Autowired
    private GroupeRepo groupeRepo;

    @GetMapping("/etudiant")
    public ResponseEntity<List<Etudiant>> getAllEtudiants() {
        return ResponseEntity.ok(etudiantRepo.findAll());
    }

    @GetMapping("/enseignant")
    public ResponseEntity<List<Enseignant>> getAllEnseignants(@RequestParam(required = false) Long etudiantId) {
        logger.info("Reçu une requête pour les enseignants avec etudiantId: {}", etudiantId);

        // Si un étudiant est spécifié, filtrer les enseignants selon son groupe
        if (etudiantId != null) {
            // Utiliser la nouvelle méthode pour garantir que le groupe est chargé
            Optional<Etudiant> etudiantOpt = etudiantRepo.findByIdWithGroupe(etudiantId);
            
            if (etudiantOpt.isPresent()) {
                Etudiant etudiant = etudiantOpt.get();
                logger.info("Étudiant trouvé: {} {}", etudiant.getNom(), etudiant.getPrenom());

                if (etudiant.getGroupe() != null) {
                    Long groupeId = etudiant.getGroupe().getId();
                    logger.info("L'étudiant appartient au groupe ID: {}. Nom du groupe: {}", groupeId, etudiant.getGroupe().getGroupe());
                    
                    // Fiabilisation : Au lieu de se fier à la collection interne potentiellement
                    // incomplète, on utilise la requête directe du repository, qui est plus robuste.
                    List<Enseignant> enseignants = enseignantRepo.findAllByGroupeId(groupeId);
                    
                    logger.info("Nombre d'enseignants trouvés via EnseignantRepo.findAllByGroupeId: {}", enseignants.size());
                    enseignants.forEach(e -> logger.info("  -> [Repo] Enseignant: {} {} (ID: {})", e.getPrenom(), e.getNom(), e.getId()));

                    return ResponseEntity.ok(enseignants);
                } else {
                    logger.warn("L'étudiant ID: {} n'a pas de groupe assigné.", etudiantId);
                    // L'étudiant n'a pas de groupe assigné, retourner une liste vide
                    return ResponseEntity.ok(List.of());
                }
            } else {
                logger.error("Aucun étudiant trouvé pour l'ID: {}", etudiantId);
                return ResponseEntity.notFound().build();
            }
        }
        
        logger.info("Aucun etudiantId fourni. Retour de tous les enseignants pour l'administrateur.");
        // Si aucun étudiant n'est spécifié, retourner tous les enseignants (pour les admins)
        List<Enseignant> allEnseignants = enseignantRepo.findAll();
        return ResponseEntity.ok(allEnseignants);
    }

    @GetMapping("/admin")
    public ResponseEntity<List<Administration>> getAllAdmins() {
        return ResponseEntity.ok(adminRepo.findAll());
    }

    @GetMapping("/etudiant/{id}")
    public ResponseEntity<Etudiant> getEtudiantById(@PathVariable Long id) {
        return etudiantRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/enseignant/{id}")
    public ResponseEntity<Enseignant> getEnseignantById(@PathVariable Long id) {
        return enseignantRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<Administration> getAdminById(@PathVariable Long id) {
        return adminRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
} 