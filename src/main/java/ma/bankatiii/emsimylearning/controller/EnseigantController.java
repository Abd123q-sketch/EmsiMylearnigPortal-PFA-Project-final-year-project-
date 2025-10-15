package ma.bankatiii.emsimylearning.controller;
import ma.bankatiii.emsimylearning.model.*;
import ma.bankatiii.emsimylearning.model.Module;
import ma.bankatiii.emsimylearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

@Controller
public class EnseigantController {

    @Autowired
    private CoursRepo coursRepo;

    @Autowired
    private Evaluation_finaleRepo evaluationFinaleRepo;

    @Autowired
    private SoumissionEvaluationRepo soumissionEvaluationRepo;

    @Autowired
    private ProgressionModuleRepo progressionModuleRepo;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private EtudiantRepo etudiantRepo;

    @Autowired
    private GroupeRepo groupeRepo;

    @GetMapping("/enseigant")
    public String Homeenseigant(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }

            Enseignant enseignant = (Enseignant) user;
            model.addAttribute("professeur", enseignant);
            model.addAttribute("userType", "Enseignant");
            model.addAttribute("userId", enseignant.getId());

            // Get all courses for the current teacher
            List<Cours> teacherCourses = coursRepo.findByEnseignantId(enseignant.getId());

            // Stat 1: Total courses for this teacher
            long totalCourses = teacherCourses.size();

            // Stat 2: Total unique students for this teacher (nouvelle version via groupes)
            Set<Etudiant> uniqueStudents = new HashSet<>();
            List<Groupe> groupesAffectes = groupeRepo.findByEnseignantsContaining(enseignant);
            for (Groupe groupe : groupesAffectes) {
                if (groupe.getEtudiants() != null) {
                    uniqueStudents.addAll(groupe.getEtudiants());
                }
            }
            long totalStudents = uniqueStudents.size();

            // Stats 3 & 4: Submissions, average grade, and uncorrected tests pour tous les étudiants des groupes de l'enseignant
            List<SoumissionEvaluation> allSubmissions = new ArrayList<>();
            for (Groupe groupe : groupesAffectes) {
                if (groupe.getEtudiants() != null) {
                    for (Etudiant etudiant : groupe.getEtudiants()) {
                        // Pour chaque cours du prof, chercher la soumission de cet étudiant
                        for (Cours cours : teacherCourses) {
                            if (cours.getEvaluation_finale() != null) {
                                Optional<SoumissionEvaluation> soum = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, cours.getEvaluation_finale());
                                soum.ifPresent(allSubmissions::add);
                            }
                        }
                    }
                }
            }
            double averageGrade = allSubmissions.stream()
                .filter(s -> s.getNote() != null)
                .mapToDouble(SoumissionEvaluation::getNote)
                .average()
                .orElse(0.0);
            long uncorrectedSubmissions = allSubmissions.stream()
                .filter(s -> s.getEtatCorrection() != SoumissionEvaluation.EtatCorrection.CORRIGE)
                .count();

            model.addAttribute("totalStudents", totalStudents);
            model.addAttribute("totalCourses", totalCourses);
            model.addAttribute("averageGrade", averageGrade);
            model.addAttribute("uncorrectedSubmissions", uncorrectedSubmissions);

            return "professeur";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue : " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/enseigant/cours")
    public String mesCours(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }

            Enseignant enseignant = (Enseignant) user;
            List<Cours> coursList = coursRepo.findByEnseignantId(enseignant.getId());
            
            model.addAttribute("coursList", coursList);
            model.addAttribute("professeur", enseignant);
            return "enseigant-cours";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue : " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/enseigant/cours/fragment")
    public String mesCoursFragment(Model model, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            return "fragments/error :: notConnected";
        }
        Enseignant enseignant = (Enseignant) user;
        List<Cours> coursList = coursRepo.findByEnseignantId(enseignant.getId());
        model.addAttribute("coursList", coursList);
        return "fragments/mes-cours-table :: table";
    }

    @GetMapping("/enseigant/cours/{coursId}/soumissions")
    public String voirSoumissionsEvaluationFinale(@PathVariable Long coursId, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
            return "redirect:/";
        }
        Cours cours = coursRepo.findById(coursId).orElse(null);
        if (cours == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cours introuvable");
            return "redirect:/enseigant/cours";
        }
        Evaluation_finale evaluation = cours.getEvaluation_finale();
        if (evaluation == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Aucune évaluation finale pour ce cours");
            return "redirect:/enseigant/cours";
        }
        java.util.List<SoumissionEvaluation> soumissions = soumissionEvaluationRepo.findByEvaluationFinale(evaluation);
        model.addAttribute("cours", cours);
        model.addAttribute("evaluation", evaluation);
        model.addAttribute("soumissions", soumissions);
        return "enseignant-eval-soumissions";
    }

    @GetMapping("/enseigant/module/{moduleId}/tests")
    public String voirTestsSoumis(@PathVariable Long moduleId, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
            return "redirect:/";
        }
        Module module = moduleRepository.findById(moduleId).orElse(null);
        if (module == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Module introuvable");
            return "redirect:/enseigant/cours";
        }
        Quiz quiz = module.getQuiz();
        java.util.List<ProgressionModule> progressions = progressionModuleRepo.findByModule(module);
        model.addAttribute("module", module);
        model.addAttribute("quiz", quiz);
        model.addAttribute("progressions", progressions);
        return "enseignant-test-soumissions";
    }

    @GetMapping("/enseigant/tests")
    public String voirTousLesTestsSoumis(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
            return "redirect:/";
        }
        Enseignant enseignant = (Enseignant) user;

        List<Cours> coursList = coursRepo.findByEnseignantId(enseignant.getId());
        List<SoumissionEvaluation> allSubmissions = new ArrayList<>();

        for (Cours cours : coursList) {
            if (cours.getEvaluation_finale() != null) {
                allSubmissions.addAll(soumissionEvaluationRepo.findByEvaluationFinale(cours.getEvaluation_finale()));
            }
        }

        model.addAttribute("soumissions", allSubmissions);
        return "enseignant-tests-global";
    }

    @PostMapping("/enseigant/soumission/{soumissionId}/delete")
    public String supprimerSoumission(@PathVariable Long soumissionId, RedirectAttributes redirectAttributes) {
        soumissionEvaluationRepo.deleteById(soumissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Soumission supprimée avec succès.");
        return "redirect:/enseigant/tests";
    }

    // REST endpoint for AJAX polling: get latest test submissions for a module
    @GetMapping("/enseigant/module/{moduleId}/tests/json")
    @ResponseBody
    public ResponseEntity<?> getTestsSoumisJson(@PathVariable Long moduleId, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        Module module = moduleRepository.findById(moduleId).orElse(null);
        if (module == null) {
            return ResponseEntity.badRequest().body("Module introuvable");
        }
        Quiz quiz = module.getQuiz();
        java.util.List<ProgressionModule> progressions = progressionModuleRepo.findByModule(module);
        // Prepare a simple DTO for the frontend
        java.util.List<java.util.Map<String, Object>> data = new java.util.ArrayList<>();
        for (ProgressionModule p : progressions) {
            java.util.Map<String, Object> entry = new java.util.HashMap<>();
            entry.put("etudiantNom", p.getEtudiant().getNom());
            entry.put("etudiantPrenom", p.getEtudiant().getPrenom());
            entry.put("noteModule", p.getNoteModule());
            entry.put("etat", p.getEtat().name());
            data.add(entry);
        }
        return ResponseEntity.ok(data);
    }

    @GetMapping("/enseigant/soumission/{soumissionId}/corriger")
    public String afficherFormulaireCorrection(@PathVariable Long soumissionId, Model model, RedirectAttributes redirectAttributes) {
        SoumissionEvaluation soumission = soumissionEvaluationRepo.findById(soumissionId).orElse(null);
        if (soumission == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Soumission introuvable");
            return "redirect:/enseigant/tests";
        }
        model.addAttribute("soumission", soumission);
        return "corriger-soumission";
    }

    @PostMapping("/enseigant/soumission/{soumissionId}/corriger")
    public String corrigerSoumission(@PathVariable Long soumissionId,
                                     @RequestParam("note") Double note,
                                     @RequestParam(value = "commentaire", required = false) String commentaire,
                                     RedirectAttributes redirectAttributes) {
        System.out.println("[DEBUG] === CORRECTION SOUMISSION ===");
        System.out.println("[DEBUG] Soumission ID: " + soumissionId);
        System.out.println("[DEBUG] Note: " + note);
        System.out.println("[DEBUG] Commentaire: " + commentaire);
        
        SoumissionEvaluation soumission = soumissionEvaluationRepo.findById(soumissionId).orElse(null);
        if (soumission == null) {
            System.out.println("[DEBUG] ERREUR: Soumission introuvable");
            redirectAttributes.addFlashAttribute("errorMessage", "Soumission introuvable");
            return "redirect:/enseigant/tests";
        }
        
        System.out.println("[DEBUG] Avant correction - État: " + soumission.getEtatCorrection());
        System.out.println("[DEBUG] Avant correction - Note: " + soumission.getNote());
        
        soumission.setNote(note);
        soumission.setCommentaire(commentaire);
        soumission.setEtatCorrection(SoumissionEvaluation.EtatCorrection.CORRIGE);
        soumission.setDateCorrection(java.time.LocalDateTime.now());
        
        System.out.println("[DEBUG] Après correction - État: " + soumission.getEtatCorrection());
        System.out.println("[DEBUG] Après correction - Note: " + soumission.getNote());
        
        soumissionEvaluationRepo.save(soumission);
        
        // Vérification après sauvegarde
        SoumissionEvaluation verification = soumissionEvaluationRepo.findById(soumissionId).orElse(null);
        if (verification != null) {
            System.out.println("[DEBUG] Vérification après sauvegarde - État: " + verification.getEtatCorrection());
            System.out.println("[DEBUG] Vérification après sauvegarde - Note: " + verification.getNote());
        }
        
        redirectAttributes.addFlashAttribute("successMessage", "Correction enregistrée avec succès.");
        return "redirect:/enseigant/tests";
    }

    @GetMapping("/enseigant/calculer-note-generale/{coursId}/{etudiantId}")
    @ResponseBody
    public Map<String, Object> calculerNoteGenerale(@PathVariable Long coursId, @PathVariable Long etudiantId) {
        Map<String, Object> result = new java.util.HashMap<>();
        try {
            // Récupérer le cours et l'étudiant
            Cours cours = coursRepo.findById(coursId).orElse(null);
            if (cours == null) {
                result.put("error", "Cours introuvable");
                return result;
            }
            Etudiant etudiant = null;
            for (Etudiant e : cours.getEtudiants()) {
                if (e.getId().equals(etudiantId)) {
                    etudiant = e;
                    break;
                }
            }
            if (etudiant == null) {
                result.put("error", "Étudiant introuvable dans ce cours");
                return result;
            }
            // Moyenne des modules
            java.util.List<Module> modules = cours.getModules();
            double somme = 0;
            int nb = 0;
            if (modules != null) {
                for (Module module : modules) {
                    java.util.List<ma.bankatiii.emsimylearning.model.ProgressionModule> progressions = progressionModuleRepo.findByModule(module);
                    for (ma.bankatiii.emsimylearning.model.ProgressionModule pm : progressions) {
                        if (pm.getEtudiant().getId().equals(etudiantId) && pm.getNoteModule() != null) {
                            somme += pm.getNoteModule(); // Déjà sur 100
                            nb++;
                        }
                    }
                }
            }
            double moyenneModules = nb > 0 ? somme / nb : 0;
            // Note évaluation finale
            double noteFinale = 0;
            double noteFinalePourcentage = 0;
            Evaluation_finale eval = cours.getEvaluation_finale();
            if (eval != null) {
                java.util.Optional<ma.bankatiii.emsimylearning.model.SoumissionEvaluation> soumOpt = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, eval);
                if (soumOpt.isPresent() && soumOpt.get().getNote() != null) {
                    noteFinale = soumOpt.get().getNote(); // Sur 20
                    noteFinalePourcentage = noteFinale * 5; // Conversion en %
                }
            }
            // Calcul pondéré sur 100
            double noteGenerale = moyenneModules * 0.4 + noteFinalePourcentage * 0.6;
            double noteGeneraleSur20 = noteGenerale / 5;
            result.put("moyenneModules", moyenneModules);
            result.put("noteFinale", noteFinalePourcentage);
            result.put("noteGenerale", noteGenerale);
            result.put("noteGeneraleSur20", noteGeneraleSur20);
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        return result;
    }

    @GetMapping("/enseigant/note-generale/{coursId}/{etudiantId}")
    public String afficherNoteGenerale(@PathVariable Long coursId, @PathVariable Long etudiantId, Model model, RedirectAttributes redirectAttributes) {
        try {
            Cours cours = coursRepo.findById(coursId).orElse(null);
            if (cours == null) {
                model.addAttribute("errorMessage", "Cours introuvable");
                return "note-generale";
            }
            Etudiant etudiant = null;
            for (Etudiant e : cours.getEtudiants()) {
                if (e.getId().equals(etudiantId)) {
                    etudiant = e;
                    break;
                }
            }
            if (etudiant == null) {
                // Recherche globale si non trouvé dans le cours
                java.util.Optional<Etudiant> etuOpt = etudiantRepo.findById(etudiantId);
                if (etuOpt.isPresent()) {
                    etudiant = etuOpt.get();
                } else {
                    model.addAttribute("errorMessage", "Étudiant introuvable");
                    return "note-generale";
                }
            }
            // Moyenne des modules
            java.util.List<Module> modules = cours.getModules();
            double somme = 0;
            int nb = 0;
            if (modules != null) {
                for (Module module : modules) {
                    java.util.List<ma.bankatiii.emsimylearning.model.ProgressionModule> progressions = progressionModuleRepo.findByModule(module);
                    for (ma.bankatiii.emsimylearning.model.ProgressionModule pm : progressions) {
                        if (pm.getEtudiant().getId().equals(etudiantId) && pm.getNoteModule() != null) {
                            somme += pm.getNoteModule(); // Déjà sur 100
                            nb++;
                        }
                    }
                }
            }
            double moyenneModules = nb > 0 ? somme / nb : 0;
            // Note évaluation finale
            double noteFinale = 0;
            double noteFinalePourcentage = 0;
            Evaluation_finale eval = cours.getEvaluation_finale();
            if (eval != null) {
                java.util.Optional<ma.bankatiii.emsimylearning.model.SoumissionEvaluation> soumOpt = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, eval);
                if (soumOpt.isPresent() && soumOpt.get().getNote() != null) {
                    noteFinale = soumOpt.get().getNote(); // Sur 20
                    noteFinalePourcentage = noteFinale * 5; // Conversion en %
                }
            }
            // Calcul pondéré sur 100
            double noteGenerale = moyenneModules * 0.4 + noteFinalePourcentage * 0.6;
            double noteGeneraleSur20 = noteGenerale / 5;
            String etatCours = noteGenerale >= 50.0 ? "Validé" : "Rattrapage";
            model.addAttribute("cours", cours);
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("moyenneModules", moyenneModules);
            model.addAttribute("noteFinale", noteFinalePourcentage);
            model.addAttribute("noteGenerale", noteGenerale);
            model.addAttribute("noteGeneraleSur20", noteGeneraleSur20);
            model.addAttribute("nbModules", nb);
            model.addAttribute("etatCours", etatCours);
            return "note-generale";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Erreur lors du calcul : " + e.getMessage());
            return "note-generale";
        }
    }

    @GetMapping("/enseigant/cours/{coursId}/etudiants")
    public String etudiantsInscrits(@PathVariable Long coursId, Model model, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            return "fragments/error :: notConnected";
        }
        Cours cours = coursRepo.findById(coursId).orElse(null);
        if (cours == null) {
            model.addAttribute("errorMessage", "Cours introuvable");
            return "fragments/error :: notConnected";
        }
        
        System.out.println("[DEBUG] === CHARGEMENT ÉTUDIANTS ===");
        System.out.println("[DEBUG] Cours ID: " + coursId);
        System.out.println("[DEBUG] Cours titre: " + cours.getTitre());
        
        List<Etudiant> etudiants = new ArrayList<>();
        if (cours.getGroupes() != null) {
            for (Groupe g : cours.getGroupes()) {
                if (g.getEtudiants() != null) {
                    for (Etudiant e : g.getEtudiants()) {
                        if (!etudiants.contains(e)) {
                            etudiants.add(e);
                        }
                    }
                }
            }
        }
        
        System.out.println("[DEBUG] Nombre d'étudiants trouvés: " + etudiants.size());
        
        Map<Long, SoumissionEvaluation> soumissionsMap = new HashMap<>();
        for (Etudiant etudiant : etudiants) {
            SoumissionEvaluation soumission = null;
            if (cours.getEvaluation_finale() != null) {
                Optional<SoumissionEvaluation> soumissionOpt = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, cours.getEvaluation_finale());
                soumission = soumissionOpt.orElse(null);
                
                System.out.println("[DEBUG] Étudiant: " + etudiant.getNom() + " " + etudiant.getPrenom() + " (ID: " + etudiant.getId() + ")");
                if (soumission != null) {
                    System.out.println("[DEBUG]   - Soumission trouvée - État: " + soumission.getEtatCorrection());
                    System.out.println("[DEBUG]   - Note: " + soumission.getNote());
                    System.out.println("[DEBUG]   - Commentaire: " + (soumission.getCommentaire() != null ? soumission.getCommentaire().substring(0, Math.min(50, soumission.getCommentaire().length())) + "..." : "null"));
                } else {
                    System.out.println("[DEBUG]   - Aucune soumission trouvée");
                }
            } else {
                System.out.println("[DEBUG] Étudiant: " + etudiant.getNom() + " " + etudiant.getPrenom() + " (ID: " + etudiant.getId() + ")");
                System.out.println("[DEBUG]   - Pas d'évaluation finale pour ce cours");
            }
            soumissionsMap.put(etudiant.getId(), soumission);
        }
        
        System.out.println("[DEBUG] Taille de soumissionsMap: " + soumissionsMap.size());
        System.out.println("[DEBUG] === FIN CHARGEMENT ÉTUDIANTS ===\n");
        
        model.addAttribute("cours", cours);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("soumissionsMap", soumissionsMap);
        return "fragments/etudiants-inscrits-table";
    }

    @GetMapping("/enseigant/cours/{coursId}/etudiant/{etudiantId}/modules")
    public String modulesEtudiant(@PathVariable Long coursId, @PathVariable Long etudiantId, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
            return "redirect:/";
        }
        
        Cours cours = coursRepo.findById(coursId).orElse(null);
        if (cours == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cours introuvable");
            return "redirect:/enseigant/cours";
        }
        
        Etudiant etudiant = etudiantRepo.findById(etudiantId).orElse(null);
        if (etudiant == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Étudiant introuvable");
            return "redirect:/enseigant/cours";
        }
        
        // Récupérer les progressions des modules pour cet étudiant dans ce cours
        List<ProgressionModule> progressions = progressionModuleRepo.findProgressionsByEtudiantAndCours(etudiantId, coursId);
        
        model.addAttribute("cours", cours);
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("progressions", progressions);
        
        return "enseignant-modules-etudiant";
    }

    // === ENDPOINTS AJAX POUR LE DASHBOARD PROFESSEUR ===
    @GetMapping("/professeur/cours/fragment")
    public String getCoursFragment(Model model, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            return "fragments/error :: notConnected";
        }
        Enseignant enseignant = (Enseignant) user;
        List<Cours> coursList = coursRepo.findByEnseignantId(enseignant.getId());
        model.addAttribute("coursList", coursList);
        return "fragments/mes-cours-table :: table";
    }

    @GetMapping("/professeur/cours/{coursId}/etudiants/fragment")
    public String getEtudiantsFragment(@PathVariable Long coursId, Model model) {
        Cours cours = coursRepo.findById(coursId).orElse(null);
        if (cours == null) {
            return "fragments/error :: notFound";
        }
        // On suppose que les étudiants sont liés via les groupes du cours
        List<Etudiant> etudiants = new ArrayList<>();
        Map<Long, SoumissionEvaluation> soumissionsMap = new HashMap<>(); // Map pour stocker les soumissions de chaque étudiant
        
        if (cours.getGroupes() != null) {
            for (Groupe g : cours.getGroupes()) {
                if (g.getEtudiants() != null) {
                    for (Etudiant e : g.getEtudiants()) {
                        if (!etudiants.contains(e)) {
                            etudiants.add(e);
                            // Vérifier si cet étudiant a soumis l'évaluation finale
                            SoumissionEvaluation soumission = null;
                            if (cours.getEvaluation_finale() != null) {
                                Optional<SoumissionEvaluation> soumissionOpt = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(e, cours.getEvaluation_finale());
                                soumission = soumissionOpt.orElse(null);
                            }
                            soumissionsMap.put(e.getId(), soumission);
                        }
                    }
                }
            }
        }
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("cours", cours);
        model.addAttribute("soumissionsMap", soumissionsMap); // Ajouter la map des soumissions
        return "fragments/etudiants-inscrits-table :: main";
    }

    @GetMapping("/professeur/cours/{coursId}/etudiant/{etudiantId}/modules/fragment")
    public String getModulesFragment(@PathVariable Long coursId, @PathVariable Long etudiantId, Model model) {
        Cours cours = coursRepo.findById(coursId).orElse(null);
        Etudiant etudiant = etudiantRepo.findById(etudiantId).orElse(null);
        if (cours == null || etudiant == null) {
            return "fragments/error :: notFound";
        }
        // Récupérer la progression des modules pour cet étudiant et ce cours
        List<ProgressionModule> progressions = progressionModuleRepo.findProgressionsByEtudiantAndCours(etudiantId, coursId);
        model.addAttribute("progressions", progressions);
        model.addAttribute("cours", cours);
        model.addAttribute("etudiant", etudiant);
        return "enseignant-modules-etudiant :: main";
    }

    private double calculateStudentGradeForCourse(Etudiant etudiant, Cours cours) {
        // Step 1: Calculate average grade for modules
        List<ProgressionModule> progressions = progressionModuleRepo.findByEtudiantAndModule_Cours(etudiant, cours);
        double sumModuleGrades = progressions.stream()
            .filter(p -> p.getNoteModule() != null)
            .mapToDouble(ProgressionModule::getNoteModule)
            .sum();
        double averageModuleGrade = progressions.isEmpty() ? 0 : sumModuleGrades / progressions.size();

        // Step 2: Get the final evaluation grade
        double finalEvaluationGrade = 0;
        if (cours.getEvaluation_finale() != null) {
            Optional<SoumissionEvaluation> submission = soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, cours.getEvaluation_finale());
            if (submission.isPresent() && submission.get().getNote() != null) {
                finalEvaluationGrade = submission.get().getNote();
            }
        }

        // Step 3: Combine grades (assuming 60% modules, 40% final)
        return (averageModuleGrade * 0.6) + (finalEvaluationGrade * 0.4);
    }

    @GetMapping("/enseignant/statistiques/taux-reussite")
    @ResponseBody
    public Map<String, Object> getSuccessRateStats(HttpSession session) {
        Enseignant enseignant = (Enseignant) session.getAttribute("user");
        if (enseignant == null) {
            return Collections.emptyMap();
        }

        List<Cours> courses = coursRepo.findByEnseignantId(enseignant.getId());
        // Récupérer les groupes affectés à l'enseignant
        List<Groupe> groupesAffectes = groupeRepo.findByEnseignantsContaining(enseignant);
        Set<String> groupLabels = groupesAffectes.stream().map(Groupe::getGroupe).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, List<Double>> groupData = new LinkedHashMap<>();

        List<String> courseLabels = courses.stream().map(Cours::getTitre).collect(Collectors.toList());

        for (String groupName : groupLabels) {
            groupData.put(groupName, new ArrayList<>(Collections.nCopies(courses.size(), 0.0)));
        }

        for (int i = 0; i < courses.size(); i++) {
            Cours course = courses.get(i);
            for (Groupe group : groupesAffectes) {
                if (course.getGroupes().contains(group)) {
                    double totalGrade = 0;
                    int studentCount = 0;
                    for (Etudiant student : group.getEtudiants()) {
                        totalGrade += calculateStudentGradeForCourse(student, course);
                        studentCount++;
                    }
                    double avgGrade = (studentCount > 0) ? totalGrade / studentCount : 0;
                    groupData.get(group.getGroupe()).set(i, avgGrade);
                }
            }
        }

        List<Map<String, Object>> datasets = new ArrayList<>();
        List<String> backgroundColors = List.of(
            "rgba(54, 162, 235, 0.6)", "rgba(255, 99, 132, 0.6)", "rgba(75, 192, 192, 0.6)",
            "rgba(255, 206, 86, 0.6)", "rgba(153, 102, 255, 0.6)", "rgba(255, 159, 64, 0.6)"
        );
        int colorIndex = 0;
        for (Map.Entry<String, List<Double>> entry : groupData.entrySet()) {
            Map<String, Object> dataset = new LinkedHashMap<>();
            dataset.put("label", entry.getKey());
            dataset.put("data", entry.getValue());
            dataset.put("backgroundColor", backgroundColors.get(colorIndex % backgroundColors.size()));
            datasets.add(dataset);
            colorIndex++;
        }

        Map<String, Object> chartData = new LinkedHashMap<>();
        chartData.put("labels", courseLabels);
        chartData.put("datasets", datasets);

        return chartData;
    }
}
