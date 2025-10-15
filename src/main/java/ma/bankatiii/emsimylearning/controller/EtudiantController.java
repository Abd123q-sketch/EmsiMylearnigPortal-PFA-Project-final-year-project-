package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.repository.CoursRepo;
import ma.bankatiii.emsimylearning.repository.EnseignantRepo;
import ma.bankatiii.emsimylearning.repository.GroupeRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.ArrayList;

@Controller
public class EtudiantController {

    @Autowired
    private CoursRepo coursRepo;

    @Autowired
    private EnseignantRepo enseignantRepo;

    @Autowired
    private GroupeRepo groupeRepo;

    @GetMapping("/etudiant")
    public String HomeEtudiant(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Etudiant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'étudiant");
                return "redirect:/";
            }

            Etudiant etudiant = (Etudiant) user;
            List<Cours> coursList = coursRepo.findByGroupes_EtudiantsId(etudiant.getId());
            
            model.addAttribute("coursList", coursList);
            model.addAttribute("studentName", etudiant.getNom() + " " + etudiant.getPrenom());
            model.addAttribute("userType", "Etudiant");
            model.addAttribute("userId", etudiant.getId());
            model.addAttribute("etudiant", etudiant);
            return "student";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue : " + e.getMessage());
            return "redirect:/";
        }
    }

    // Endpoint REST pour la liste des enseignants (pour le filtre)
    @GetMapping("/etudiant/enseignants")
    @ResponseBody
    public List<Map<String, Object>> getAllEnseignants(HttpSession session) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Etudiant)) {
                return new ArrayList<>();
            }

            Etudiant etudiant = (Etudiant) user;
            if (etudiant.getGroupe() == null) {
                return new ArrayList<>();
            }

            // Récupérer seulement les enseignants du groupe de l'étudiant
            List<Enseignant> enseignants = groupeRepo.findEnseignantsByGroupeId(etudiant.getGroupe().getId());
            
            return enseignants.stream()
                    .map(e -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", e.getId());
                        map.put("nom", e.getNom());
                        map.put("prenom", e.getPrenom());
                        return map;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
