package ma.bankatiii.emsimylearning.controller;
import ma.bankatiii.emsimylearning.model.*;
import ma.bankatiii.emsimylearning.model.Module;
import ma.bankatiii.emsimylearning.repository.*;
import ma.bankatiii.emsimylearning.service.CourseService;
import ma.bankatiii.emsimylearning.service.CertificatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/course-learning")
public class CourseLearningController {

    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CoursRepo coursRepo;
    
    @Autowired
    private ModuleRepository moduleRepository;
    
    @Autowired
    private Evaluation_finaleRepo evaluationFinaleRepo;
    
    @Autowired
    private SoumissionEvaluationRepo soumissionEvaluationRepo;
    
    @Autowired
    private CertificatService certificatService;
    
    @Value("${file.upload-dir}")
    private String uploadDir;

    @GetMapping("/{coursId}")
    public String showCourseLearning(@PathVariable Long coursId, 
                                   @RequestParam(required = false) Long moduleId,
                                   Model model, 
                                   HttpSession session, 
                                   RedirectAttributes redirectAttributes) {
        try {
            // Vérification de l'authentification
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Etudiant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'étudiant");
                return "redirect:/";
            }
            
            Etudiant etudiant = (Etudiant) user;
            
            // Récupération du cours avec tous ses détails
            Optional<Cours> coursOpt = courseService.getCourseWithAllDetailsById(coursId);
            if (coursOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Cours non trouvé");
                return "redirect:/etudiant";
            }
            
            Cours cours = coursOpt.get();
            
            // Vérification que l'étudiant est inscrit à ce cours
            boolean isEnrolled = cours.getGroupes().stream()
                .anyMatch(groupe -> groupe.getEtudiants().contains(etudiant));
            
            if (!isEnrolled) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous n'êtes pas inscrit à ce cours");
                return "redirect:/etudiant";
            }
            
            // Vérification de la date de début du cours
            if (cours.getDateInscription() != null && cours.getDateInscription().isAfter(java.time.LocalDate.now())) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ce cours n'est pas encore accessible. Il sera disponible à partir du " + 
                    cours.getDateInscription().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                return "redirect:/etudiant";
            }
            
            // Récupération des modules du cours
            List<Module> modules = cours.getModules();
            
            // Sélection du module à afficher
            Module currentModule = null;
            if (moduleId != null) {
                currentModule = modules.stream()
                    .filter(m -> m.getId().equals(moduleId))
                    .findFirst()
                    .orElse(modules.isEmpty() ? null : modules.get(0));
            } else if (!modules.isEmpty()) {
                currentModule = modules.get(0);
            }

            model.addAttribute("cours", cours);
            model.addAttribute("modules", modules);
            model.addAttribute("currentModule", currentModule);
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("studentName", etudiant.getNom() + " " + etudiant.getPrenom());
            model.addAttribute("userType", "Etudiant");
            model.addAttribute("userId", etudiant.getId());


            boolean peutPasserEvaluationFinale = certificatService.tousModulesValides(etudiant, cours);
            model.addAttribute("peutPasserEvaluationFinale", peutPasserEvaluationFinale);
            
            return "course-player";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue : " + e.getMessage());
            return "redirect:/etudiant";
        }
    }
    @GetMapping("/module/{moduleId}")
    @ResponseBody
    public Module getModuleDetails(@PathVariable Long moduleId, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            return null;
        }
        
        return moduleRepository.findById(moduleId).orElse(null);
    }


    @GetMapping("/module/{moduleId}/content")
    public String getModuleContent(@PathVariable Long moduleId, 
                                 @RequestParam Long coursId,
                                 Model model, 
                                 HttpSession session) {
        try {
            // Vérification de l'authentification
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Etudiant)) {
                return "redirect:/";
            }
            
            Etudiant etudiant = (Etudiant) user;
            
            // Récupération du cours
            Optional<Cours> coursOpt = courseService.getCourseWithAllDetailsById(coursId);
            if (coursOpt.isEmpty()) {
                return "";
            }
            
            Cours cours = coursOpt.get();
            
            // Vérification que l'étudiant est inscrit à ce cours
            boolean isEnrolled = cours.getGroupes().stream()
                .anyMatch(groupe -> groupe.getEtudiants().contains(etudiant));
            
            if (!isEnrolled) {
                return "";
            }
            
            // Vérification de la date de début du cours
            if (cours.getDateInscription() != null && cours.getDateInscription().isAfter(java.time.LocalDate.now())) {
                return "";
            }
            
            // Récupération du module
            Module currentModule = moduleRepository.findById(moduleId).orElse(null);
            if (currentModule == null || !currentModule.getCours().getId().equals(coursId)) {
                return "";
            }
            
            // Vérification et nettoyage des URLs des vidéos
            if (currentModule.getRessources() != null) {
                for (Ressources ressource : currentModule.getRessources()) {
                    if ("video".equals(ressource.getType()) && ressource.getUrl() != null) {
                        // S'assurer que l'URL commence par /
                        if (!ressource.getUrl().startsWith("/")) {
                            ressource.setUrl("/" + ressource.getUrl());
                        }
                        // Vérifier que le fichier existe
                        String filePath = uploadDir + ressource.getUrl().replace("/uploads", "");
                        File videoFile = new File(filePath);
                        if (!videoFile.exists()) {
                            System.err.println("Fichier vidéo manquant: " + filePath);
                        }
                    }
                }
            }
            
            // Préparation des données pour la vue
            model.addAttribute("cours", cours);
            model.addAttribute("modules", cours.getModules());
            model.addAttribute("currentModule", currentModule);
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("studentName", etudiant.getNom() + " " + etudiant.getPrenom());
            model.addAttribute("userType", "Etudiant");
            model.addAttribute("userId", etudiant.getId());

            boolean peutPasserEvaluationFinale = certificatService.tousModulesValides(etudiant, cours);
            model.addAttribute("peutPasserEvaluationFinale", peutPasserEvaluationFinale);
            model.addAttribute("showEvaluationFinaleButton", true); // Toujours afficher le bouton
            
            // Retourner le fragment du contenu du module
            return "course-player :: module-content";
            
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * API pour tester l'accessibilité d'une vidéo
     */
    @GetMapping("/video/test/{ressourceId}")
    @ResponseBody
    public Map<String, Object> testVideoAccess(@PathVariable Long ressourceId) {
        Map<String, Object> result = new HashMap<>();
        
        try {

            
            result.put("success", true);
            result.put("message", "Test d'accessibilité vidéo");
            result.put("ressourceId", ressourceId);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/evaluation-finale/{coursId}")
    public String showEvaluationFinaleEtudiant(@PathVariable Long coursId, HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            return "redirect:/login";
        }
        Etudiant etudiant = (Etudiant) user;
        Optional<Cours> coursOpt = coursRepo.findById(coursId);
        if (coursOpt.isEmpty() || coursOpt.get().getEvaluation_finale() == null) {
            model.addAttribute("errorMessage", "Aucune évaluation finale trouvée pour ce cours.");
            return "final-evaluation";
        }
        Cours cours = coursOpt.get();
        // Vérification modules validés
        boolean peutPasserEvaluationFinale = certificatService.tousModulesValides(etudiant, cours);
        if (!peutPasserEvaluationFinale) {
            model.addAttribute("errorMessage", "Vous devez valider tous les modules/quiz avant de passer l'évaluation finale.");
            return "course-player";
        }
        Evaluation_finale eval = cours.getEvaluation_finale();
        SoumissionEvaluation soumission = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, eval).orElse(null);
        model.addAttribute("evaluation", eval);
        model.addAttribute("soumission", soumission);
        return "final-evaluation";
    }

    // Ajout d'un mapping direct pour /evaluation-finale/{coursId}
    @GetMapping("/evaluation-finale-direct/{coursId}")
    public String showEvaluationFinaleDirect(@PathVariable Long coursId, HttpSession session, Model model) {
        return showEvaluationFinaleEtudiant(coursId, session, model);
    }

    @GetMapping("/evaluation-finale/eval/{evaluationId}")
    public String showEvaluationFinaleById(@PathVariable Long evaluationId, HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            return "redirect:/login";
        }
        Optional<Evaluation_finale> evalOpt = evaluationFinaleRepo.findById(evaluationId);
        if (evalOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Aucune évaluation finale trouvée.");
            return "final-evaluation";
        }
        Evaluation_finale eval = evalOpt.get();
        Etudiant etudiant = (Etudiant) user;
        SoumissionEvaluation soumission = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, eval).orElse(null);
        model.addAttribute("evaluation", eval);
        model.addAttribute("soumission", soumission);
        return "final-evaluation";
    }

    @PostMapping("/evaluation-finale/soumettre")
    public String soumettreEvaluationFinale(@RequestParam("evaluationId") Long evaluationId,
                                            @RequestParam("fichier") MultipartFile fichier,
                                            HttpSession session,
                                            RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            return "redirect:/login";
        }
        Etudiant etudiant = (Etudiant) user;
        Optional<Evaluation_finale> evalOpt = evaluationFinaleRepo.findById(evaluationId);
        if (evalOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Évaluation finale introuvable.");
            return "redirect:/etudiant";
        }
        Evaluation_finale evaluation = evalOpt.get();
        // Vérifier si l'étudiant a déjà soumis
        if (soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, evaluation).isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous avez déjà soumis cette évaluation.");
            return "redirect:/course-learning/evaluation-finale/" + evaluation.getCours().getId();
        }
        try {
            // Vérification du fichier
            if (fichier == null || fichier.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Aucun fichier sélectionné.");
                return "redirect:/course-learning/evaluation-finale/" + evaluation.getCours().getId();
            }
            if (fichier.getSize() > 10 * 1024 * 1024) {
                redirectAttributes.addFlashAttribute("errorMessage", "Le fichier ne doit pas dépasser 10MB.");
                return "redirect:/course-learning/evaluation-finale/" + evaluation.getCours().getId();
            }
            // Sauvegarde du fichier
            String evaluationUploadDir = uploadDir + File.separator + "evaluations";
            File dir = new File(evaluationUploadDir);
            if (!dir.exists()) dir.mkdirs();
            String nomFichier = System.currentTimeMillis() + "_" + fichier.getOriginalFilename();
            String cheminFichier = evaluationUploadDir + File.separator + nomFichier;
            File dest = new File(cheminFichier);
            fichier.transferTo(dest);
            String lienFichier = "/uploads/evaluations/" + nomFichier;
            // Création et sauvegarde de la soumission
            SoumissionEvaluation soumission = new SoumissionEvaluation();
            soumission.setEtudiant(etudiant);
            soumission.setEvaluationFinale(evaluation);
            soumission.setLienFichier(lienFichier);
            soumission.setDateSoumission(LocalDateTime.now());
            soumission.setEtatCorrection(SoumissionEvaluation.EtatCorrection.EN_ATTENTE_CORRECTION);
            soumissionEvaluationRepo.save(soumission);
            redirectAttributes.addFlashAttribute("successMessage", "Soumission enregistrée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la soumission : " + e.getMessage());
            return "redirect:/course-learning/evaluation-finale/" + evaluation.getCours().getId();
        }
        return "redirect:/course-learning/evaluation-finale/" + evaluation.getCours().getId();
    }
} 