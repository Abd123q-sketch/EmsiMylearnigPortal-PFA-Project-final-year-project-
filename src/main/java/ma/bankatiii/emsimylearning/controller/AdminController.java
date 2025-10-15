package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Groupe;
import ma.bankatiii.emsimylearning.model.Role;
import ma.bankatiii.emsimylearning.model.Administration;
import ma.bankatiii.emsimylearning.repository.EnseignantRepo;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import ma.bankatiii.emsimylearning.repository.GroupeRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import ma.bankatiii.emsimylearning.service.CourseService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;
import ma.bankatiii.emsimylearning.model.Cours;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired private EtudiantRepo etudiantRepo;
    @Autowired private EnseignantRepo enseignantRepo;
    @Autowired private GroupeRepo groupeRepo;
    @Autowired private CourseService courseService;

    /**
     * Injecte les stats globales dans le modèle (toujours appelées en haut de page)
     */
    private void injectGlobalStats(Model model) {
        if (!model.containsAttribute("etudiants")) model.addAttribute("etudiants", etudiantRepo.findAll());
        if (!model.containsAttribute("enseigants")) model.addAttribute("enseigants", enseignantRepo.findAll());
        if (!model.containsAttribute("groupes")) model.addAttribute("groupes", groupeRepo.findAll());
        if (!model.containsAttribute("allCourses")) model.addAttribute("allCourses", courseService.getAllCourses());
    }

    @GetMapping("/admin")
    public String HomeAdmin(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Administration)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'administrateur");
                return "redirect:/";
            }
            Administration admin = (Administration) user;
            injectGlobalStats(model);
            model.addAttribute("showWelcome", true);
            model.addAttribute("userType", "Admin");
            model.addAttribute("userId", admin.getId());
            return "admin";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue : " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/admin/etudiant")
    public String afficherEtudiants(@RequestParam(required = false) Long groupeId, Model model) {
        List<Etudiant> etudiants;
        if (groupeId != null) {
            etudiants = etudiantRepo.findByGroupe_Id(groupeId);
        } else {
            etudiants = etudiantRepo.findAll();
        }
        injectGlobalStats(model);
        List<Groupe> groupes = groupeRepo.findAll();
        List<Enseignant> enseignants = enseignantRepo.findAll();
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("groupes", groupes);
        model.addAttribute("enseigants", enseignants);
        model.addAttribute("selectedGroupeId", groupeId);
        model.addAttribute("showEtudiants", true);
        model.addAttribute("showWelcome", false);
        return "admin";
    }
    @GetMapping("/admin/enseigant")
    public String afficherenseignant(Model model) {
        injectGlobalStats(model);
        List<Enseignant> enseignants = enseignantRepo.findAll();
        List<Groupe> groupes = groupeRepo.findAll();
        List<Etudiant> etudiants = etudiantRepo.findAll();
        
        model.addAttribute("enseigants", enseignants);
        model.addAttribute("groupes", groupes);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("showEnseignats", true);
        model.addAttribute("showWelcome", false);
        return "admin";
    }
    @GetMapping("/admin/groupe")
    public String afficherGroupeEtudiant(@RequestParam(required = false) Long groupeId, Model model) {
        try {
            injectGlobalStats(model);
            List<Groupe> groupes;
            if (groupeId != null) {
                groupes = groupeRepo.findById(groupeId).map(List::of).orElse(List.of());
            } else {
                groupes = groupeRepo.findAll();
            }
            
            List<Groupe> allGroupes = groupeRepo.findAll();
            List<Etudiant> etudiants = etudiantRepo.findAll();
            List<Enseignant> enseignants = enseignantRepo.findAll();
            
            model.addAttribute("groupes", groupes);
            model.addAttribute("allGroupes", allGroupes);
            model.addAttribute("selectedGroupeId", groupeId);
            model.addAttribute("etudiants", etudiants);
            model.addAttribute("enseigants", enseignants);
            model.addAttribute("showGroupe", true);
            model.addAttribute("showWelcome", false);
            return "admin";
        } catch (Exception e) {
            logger.error("Erreur lors de l'affichage des groupes", e);
            model.addAttribute("error", "Une erreur est survenue lors de l'affichage des groupes");
            return "redirect:/admin";
        }
    }
    @GetMapping("/admin/editetudiant/{id}")
    public String editEtudiant(@PathVariable Long id, Model model) {
        Etudiant etudiant = etudiantRepo.findById(id).orElseThrow();
        List<Groupe> groupes = groupeRepo.findAll();
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("groupes", groupes);
        return "EditForm";
    }
    @PostMapping("/admin/updatedetudiant")
    public String updateEtudiant(@ModelAttribute("etudiant") Etudiant etudiant, Model model) {

        Etudiant existingEtudiant = etudiantRepo.findById(etudiant.getId()).orElseThrow();

        existingEtudiant.setNom(etudiant.getNom());
        existingEtudiant.setPrenom(etudiant.getPrenom());
        existingEtudiant.setMatricule(etudiant.getMatricule());
        existingEtudiant.setEmail(etudiant.getEmail());
        existingEtudiant.setTelephone(etudiant.getTelephone());
        if (etudiant.getGroupe() != null && etudiant.getGroupe().getId() != null) {
            Optional<Groupe> groupeOpt = groupeRepo.findById(etudiant.getGroupe().getId());
            if (groupeOpt.isPresent()) {
                existingEtudiant.setGroupe(groupeOpt.get());
            } else {
                model.addAttribute("error", "Le groupe sélectionné n'existe pas");
                model.addAttribute("groupes", groupeRepo.findAll());
                return "EditForm";
            }
        } else {
            existingEtudiant.setGroupe(null);
        }
        etudiantRepo.save(existingEtudiant);
        return "redirect:/admin/etudiant";
    }


    @GetMapping("/admin/edit/{id}")
    public String editEnseigant(@PathVariable Long id, Model model) {
        Enseignant enseignant = enseignantRepo.findById(id).orElseThrow();
        List<Groupe> groupes = groupeRepo.findAll();
        model.addAttribute("enseignant", enseignant);
        model.addAttribute("groupes", groupes);
        return "edit";
    }
    @PostMapping("/admin/save")
    public String update(@ModelAttribute("enseignant") Enseignant enseignant, Model model) {
        try {

            boolean emailExists;
            if (enseignant.getId() != null) {
                emailExists = enseignantRepo.existsByEmailAndIdNot(enseignant.getEmail(), enseignant.getId());
            } else {
                emailExists = enseignantRepo.existsByEmail(enseignant.getEmail());
            }

            if (emailExists) {
                model.addAttribute("error", "Cet email est déjà utilisé par un autre enseignant.");
                model.addAttribute("enseignant", enseignant);
                model.addAttribute("groupes", groupeRepo.findAll());
                return "edit";
            }

            Enseignant existingEnseignant = enseignantRepo.findById(enseignant.getId())
                .orElseThrow(() -> new RuntimeException("Enseignant non trouvé"));

            // Mettre à jour les informations de base
            existingEnseignant.setNom(enseignant.getNom());
            existingEnseignant.setPrenom(enseignant.getPrenom());
            existingEnseignant.setTel(enseignant.getTel());
            existingEnseignant.setProfession(enseignant.getProfession());
            existingEnseignant.setEmail(enseignant.getEmail());
            // Ne mettre à jour le mot de passe que si un nouveau est fourni
            if (enseignant.getPassword() != null && !enseignant.getPassword().isEmpty()) {
                existingEnseignant.setPassword(enseignant.getPassword());
            }
            existingEnseignant.setRole(Role.ENSEIGNANT);

            // Gérer les relations avec les groupes
            if (enseignant.getGroupeList() != null) {
                // Nettoyer les anciennes relations
                for (Groupe groupe : groupeRepo.findAll()) {
                    if (groupe.getEnseignants() != null && 
                        groupe.getEnseignants().stream()
                            .anyMatch(e -> e.getId().equals(existingEnseignant.getId()))) {
                        logger.info("Suppression de l'enseignant {} du groupe {}", existingEnseignant.getId(), groupe.getId());
                        groupe.getEnseignants().remove(existingEnseignant);
                        groupeRepo.save(groupe);
                    }
                }

                // Établir les nouvelles relations
                for (Groupe groupe : enseignant.getGroupeList()) {
                    Groupe existingGroupe = groupeRepo.findById(groupe.getId())
                        .orElseThrow(() -> new RuntimeException("Groupe non trouvé"));
                    
                    if (existingGroupe.getEnseignants() == null) {
                        existingGroupe.setEnseignants(new ArrayList<>());
                    }
                    logger.info("Ajout de l'enseignant {} au groupe {}", existingEnseignant.getId(), existingGroupe.getId());
                    existingGroupe.getEnseignants().add(existingEnseignant);
                    groupeRepo.save(existingGroupe);
                    logger.info("Enseignants du groupe après mise à jour: {}", existingGroupe.getEnseignants());
                }
            }

            // Sauvegarder l'enseignant
            enseignantRepo.save(existingEnseignant);
            return "redirect:/admin/enseigant";
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de l'enseignant", e);
            model.addAttribute("error", "Une erreur est survenue lors de la mise à jour de l'enseignant");
            model.addAttribute("enseignant", enseignant);
            model.addAttribute("groupes", groupeRepo.findAll());
            return "edit";
        }
    }

    @GetMapping("/admin/delete2/{id}")
    public String delete_ById(@PathVariable Long id, Model model) {
        try {
            Enseignant enseignant = enseignantRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Enseignant non trouvé"));
            

            List<Groupe> groupes = groupeRepo.findAll();
            for (Groupe groupe : groupes) {
                if (groupe.getEnseignants() != null) {
                    groupe.getEnseignants().removeIf(e -> e.getId().equals(id));
                    groupeRepo.save(groupe);
                }
            }
            
            // Supprimer l'enseignant
            enseignantRepo.delete(enseignant);
            return "redirect:/admin/enseigant";
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'enseignant", e);
            model.addAttribute("error", "Une erreur est survenue lors de la suppression de l'enseignant");
            return "redirect:/admin/enseigant";
        }
    }

    @GetMapping("/admin/delete/{id}")
    public String deleteClientById(@PathVariable Long id, Model model) {
        Etudiant etudiant = etudiantRepo.findById(id).orElseThrow();
        etudiantRepo.delete(etudiant);
        return  "redirect:/admin/etudiant";
    }

    @GetMapping("/groupe/{id}/students")
    public String afficherParGroupe(@PathVariable Long id, Model model) {
        try {
            Groupe groupe = groupeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé"));
            
            List<Etudiant> etudiants = etudiantRepo.findByGroupe_Id(id);
            List<Enseignant> enseignants = enseignantRepo.findAll();
            List<Groupe> groupes = groupeRepo.findAll();
            
            model.addAttribute("etudiants", etudiants);
            model.addAttribute("enseigants", enseignants);
            model.addAttribute("groupes", groupes);
            model.addAttribute("groupe", groupe);
            model.addAttribute("showEtudiants", true);
            return "liste_etudiants_par_groupe";
        } catch (Exception e) {
            logger.error("Erreur lors de l'affichage des étudiants du groupe", e);
            model.addAttribute("error", "Le groupe n'a pas été trouvé. Veuillez retourner à la liste des groupes.");
            return "redirect:/admin/groupe";
        }
    }

    @GetMapping("add/etudiant/groupe/{id}")
    public String addEtudiant(@PathVariable Long id, Model model) {

        Groupe groupe = groupeRepo.findById(id).orElseThrow();
        Etudiant etudiant = new Etudiant();
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("groupe", groupe);
        return "add_etudiant";

    }
    @PostMapping("add/student/groupe/{id}")
    public String addStudent(@PathVariable Long id, Model model , @ModelAttribute Etudiant etudiant) {
        Groupe groupe = groupeRepo.findById(id).orElseThrow();
        etudiant.setId(null);
        etudiant.setRole(Role.valueOf("ETUDIANT"));
        etudiant.setGroupe(groupe);
        etudiantRepo.save(etudiant);
        return "redirect:/admin/groupe";
    }
    @GetMapping("add/teacher/groupe/{id}")
    public String addteacher(@PathVariable Long id, Model model) {
        try {

            Groupe groupe = groupeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé"));
            

            Enseignant enseignant = new Enseignant();
            enseignant.setRole(Role.ENSEIGNANT);
            
            // Ajouter les attributs au modèle
            model.addAttribute("enseignant", enseignant);
            model.addAttribute("groupe", groupe);
            model.addAttribute("showGroupe", true);
            model.addAttribute("showWelcome", false);
            
            return "add_teacher";
        } catch (Exception e) {
            logger.error("Erreur lors de l'affichage du formulaire d'ajout d'enseignant", e);
            model.addAttribute("error", "Le groupe n'a pas été trouvé. Veuillez retourner à la liste des groupes.");
            return "redirect:/admin/groupe";
        }
    }
    @PostMapping("add/teacher/groupe/{id}")
    public String addteacher(@PathVariable Long id, Model model, @ModelAttribute Enseignant enseignant) {
        try {
            // Vérifier si le groupe existe
            Groupe groupe = groupeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé"));
            
            // Vérifier si l'email existe déjà
            if (enseignantRepo.existsByEmail(enseignant.getEmail())) {
                model.addAttribute("error", "Cet email est déjà utilisé par un autre enseignant.");
                model.addAttribute("enseignant", enseignant);
                model.addAttribute("groupe", groupe);
                return "add_teacher";
            }

            // Créer un nouvel enseignant
            Enseignant newEnseignant = new Enseignant();
            newEnseignant.setNom(enseignant.getNom());
            newEnseignant.setPrenom(enseignant.getPrenom());
            newEnseignant.setTel(enseignant.getTel());
            newEnseignant.setProfession(enseignant.getProfession());
            newEnseignant.setEmail(enseignant.getEmail());
            newEnseignant.setPassword(enseignant.getPassword());
            newEnseignant.setRole(Role.ENSEIGNANT);
            
            // Initialiser la liste des groupes
            newEnseignant.setGroupeList(new ArrayList<>());
            
            // Établir la relation bidirectionnelle
            newEnseignant.getGroupeList().add(groupe);
            if (groupe.getEnseignants() == null) {
                groupe.setEnseignants(new ArrayList<>());
            }
            groupe.getEnseignants().add(newEnseignant);
            

            Enseignant savedEnseignant = enseignantRepo.save(newEnseignant);
            logger.info("Enseignant sauvegardé avec ID: {}", savedEnseignant.getId());

            groupeRepo.save(groupe);
            logger.info("Groupe sauvegardé avec ID: {}", groupe.getId());
            logger.info("Enseignants du groupe après sauvegarde: {}", groupe.getEnseignants());
            
            return "redirect:/admin/groupe";
        } catch (Exception e) {
            logger.error("Erreur lors de l'ajout d'un enseignant au groupe", e);
            model.addAttribute("error", "Une erreur est survenue lors de l'ajout de l'enseignant au groupe: " + e.getMessage());
            return "redirect:/admin/groupe";
        }
    }

    @GetMapping("/add/groupe")
    public String addgroupe(Model model) {
        try {
            model.addAttribute("showGroupe", true);
            model.addAttribute("showWelcome", false);
            return "admin";
        } catch (Exception e) {
            logger.error("Erreur lors de l'affichage du formulaire d'ajout de groupe", e);
            model.addAttribute("error", "Une erreur est survenue");
            return "redirect:/admin";
        }
    }
    @PostMapping("add/groupe")
    public String addgroupe(@RequestParam String groupe, RedirectAttributes redirectAttributes) {
        try {
            if (groupe == null || groupe.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Le nom du groupe ne peut pas être vide");
                return "redirect:/admin/groupe";
            }
            
            Groupe newGroupe = new Groupe();
            newGroupe.setGroupe(groupe.trim());
            groupeRepo.save(newGroupe);
            
            redirectAttributes.addFlashAttribute("successMessage", "Groupe ajouté avec succès");
            return "redirect:/admin/groupe";
        } catch (Exception e) {
            logger.error("Erreur lors de l'ajout d'un groupe", e);
            redirectAttributes.addFlashAttribute("error", "Une erreur est survenue lors de l'ajout du groupe");
            return "redirect:/admin/groupe";
        }
    }

    /**
     * Endpoint pour les stats de réussite par cours (admin)
     */
    @GetMapping("/admin/statistiques/taux-reussite")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSuccessStatsForAllCourses() {
        var stats = courseService.getSuccessStatsForAllCourses();
        Map<String, Object> result = new HashMap<>();
        result.put("labels", stats.stream().map(o -> o[0]).toList());
        result.put("data", stats.stream().map(o -> o[1]).toList());
        result.put("counts", stats.stream().map(o -> o[2]).toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Page de gestion des cours pour l'admin
     */
    @GetMapping("/admin/cours")
    public String showAdminCoursesPage(Model model, @RequestParam(required = false) Long enseignantId) {
        injectGlobalStats(model);
        List<Cours> coursList;
        if (enseignantId != null) {
            coursList = courseService.getAllCourses().stream()
                .filter(c -> c.getEnseignant() != null && c.getEnseignant().getId().equals(enseignantId))
                .toList();
        } else {
            coursList = courseService.getAllCourses();
        }
        if (coursList == null) coursList = java.util.Collections.emptyList();
        List<Enseignant> enseignants = enseignantRepo.findAll();
        if (enseignants == null) enseignants = java.util.Collections.emptyList();
        model.addAttribute("coursList", coursList);
        model.addAttribute("enseignants", enseignants);
        model.addAttribute("selectedEnseignantId", enseignantId);
        model.addAttribute("showCourses", true);
        model.addAttribute("showWelcome", false);
        return "admin";
    }

    /**
     * Endpoint REST pour la liste filtrée des cours (AJAX)
     */
    @GetMapping("/admin/cours/list")
    @ResponseBody
    public List<Cours> getCoursesByEnseignant(@RequestParam(required = false) Long enseignantId) {
        if (enseignantId != null) {
            return courseService.getAllCourses().stream()
                .filter(c -> c.getEnseignant() != null && c.getEnseignant().getId().equals(enseignantId))
                .toList();
        } else {
            return courseService.getAllCourses();
        }
    }

}
