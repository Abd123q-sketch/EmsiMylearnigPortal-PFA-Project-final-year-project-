package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.*;
import ma.bankatiii.emsimylearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/video-session")
public class VideoSessionController {

    @Autowired
    private VideoSessionRepo videoSessionRepo;

    @Autowired
    private EnseignantRepo enseignantRepo;

    @Autowired
    private CoursRepo coursRepo;

    @Autowired
    private EtudiantRepo etudiantRepo;

    @GetMapping("/create")
    public String showCreateForm(Model model, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            return "redirect:/";
        }

        Enseignant enseignant = (Enseignant) user;
        List<Cours> cours = coursRepo.findByEnseignantId(enseignant.getId());
        
        model.addAttribute("cours", cours);
        model.addAttribute("enseignant", enseignant);
        return "video-session/create";
    }

    @PostMapping("/create")
    public String createSession(
            @RequestParam String titre,
            @RequestParam String description,
            @RequestParam Long coursId,
            @RequestParam(required = false) String dateDebut,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("error", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }

            Enseignant enseignant = (Enseignant) user;
            Cours cours = coursRepo.findById(coursId)
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé"));

            // Vérifier si l'enseignant est bien le propriétaire du cours
            if (!cours.getEnseignant().getId().equals(enseignant.getId())) {
                redirectAttributes.addFlashAttribute("error", "Vous n'êtes pas autorisé à créer une session pour ce cours");
                return "redirect:/video-session/create";
            }

            VideoSession videoSession = new VideoSession();
            videoSession.setTitre(titre);
            videoSession.setDescription(description);
            videoSession.setEnseignant(enseignant);
            videoSession.setCours(cours);
            videoSession.setSessionId(UUID.randomUUID().toString());
            videoSession.setActive(true);
            
            if (dateDebut != null && !dateDebut.isEmpty()) {
                videoSession.setDateDebut(LocalDateTime.parse(dateDebut));
            } else {
                videoSession.setDateDebut(LocalDateTime.now());
            }

            videoSessionRepo.save(videoSession);
            redirectAttributes.addFlashAttribute("success", "Session créée avec succès");
            return "redirect:/video-session/list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création de la session: " + e.getMessage());
            return "redirect:/video-session/create";
        }
    }

    @GetMapping("/list")
    public String listSessions(Model model, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }

        List<VideoSession> sessions;
        if (user instanceof Enseignant) {
            Enseignant enseignant = (Enseignant) user;
            sessions = videoSessionRepo.findByEnseignantId(enseignant.getId());
        } else if (user instanceof Etudiant) {
            Etudiant etudiant = (Etudiant) user;
            
            // Récupérer les sessions des cours auxquels l'étudiant est inscrit directement
            List<VideoSession> sessionsDirectes = videoSessionRepo.findByCours_EtudiantsId(etudiant.getId());
            
            // Récupérer les sessions des cours auxquels l'étudiant est inscrit via les groupes
            List<VideoSession> sessionsViaGroupes = videoSessionRepo.findByCoursGroupesEtudiantsId(etudiant.getId());
            
            // Combiner les deux listes et supprimer les doublons
            sessions = new ArrayList<>();
            sessions.addAll(sessionsDirectes);
            
            for (VideoSession sessionViaGroupe : sessionsViaGroupes) {
                if (!sessions.contains(sessionViaGroupe)) {
                    sessions.add(sessionViaGroupe);
                }
            }
            
            // Trier par date de début (plus récent en premier)
            sessions.sort((s1, s2) -> s2.getDateDebut().compareTo(s1.getDateDebut()));
            
        } else {
            return "redirect:/";
        }

        model.addAttribute("sessions", sessions);
        model.addAttribute("user", user);
        return "video-session/list";
    }

    @GetMapping("/join/{sessionId}")
    public String joinSession(@PathVariable String sessionId, Model model, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }

        VideoSession videoSession = videoSessionRepo.findBySessionId(sessionId);
        if (videoSession == null || !videoSession.isActive()) {
            return "redirect:/video-session/list";
        }

        // Vérifier si l'utilisateur a le droit d'accéder à la session
        if (user instanceof Etudiant) {
            Etudiant etudiant = (Etudiant) user;

            // Vérifier l'inscription directe au cours
            boolean inscritDirect = videoSession.getCours()
                    .getEtudiants()
                    .stream()
                    .anyMatch(e -> e.getId().equals(etudiant.getId()));

            // Vérifier l'inscription via les groupes
            boolean inscritViaGroupe = videoSession.getCours()
                    .getGroupes()
                    .stream()
                    .anyMatch(groupe -> groupe.getEtudiants() != null && 
                            groupe.getEtudiants().stream()
                                    .anyMatch(e -> e.getId().equals(etudiant.getId())));

            if (!inscritDirect && !inscritViaGroupe) {
                return "redirect:/video-session/list";
            }

        } else if (user instanceof Enseignant) {
            Enseignant enseignant = (Enseignant) user;
            if (!videoSession.getEnseignant().getId().equals(enseignant.getId())) {
                return "redirect:/video-session/list";
            }
        }
        model.addAttribute("session", videoSession);
        model.addAttribute("user", user);
        model.addAttribute("sessionId", sessionId);
        // Add user role to the model
        if (user instanceof Etudiant) {
            model.addAttribute("userRole", "STUDENT");
        } else if (user instanceof Enseignant) {
            model.addAttribute("userRole", "TEACHER");
        }
        return "video-session/room";
    }


    @PostMapping("/end/{sessionId}")
    public String endSession(@PathVariable String sessionId, HttpSession session, RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            return "redirect:/";
        }

        VideoSession videoSession = videoSessionRepo.findBySessionId(sessionId);
        if (videoSession == null || !videoSession.isActive()) {
            redirectAttributes.addFlashAttribute("error", "Session non trouvée ou déjà terminée");
            return "redirect:/video-session/list";
        }

        Enseignant enseignant = (Enseignant) user;
        if (!videoSession.getEnseignant().getId().equals(enseignant.getId())) {
            redirectAttributes.addFlashAttribute("error", "Vous n'êtes pas autorisé à terminer cette session");
            return "redirect:/video-session/list";
        }

        // Marquer la session comme inactive
        videoSession.setActive(false);
        videoSession.setDateFin(LocalDateTime.now());
        videoSessionRepo.save(videoSession);

        redirectAttributes.addFlashAttribute("success", "Session terminée avec succès");
        return "redirect:/video-session/list";
    }
} 