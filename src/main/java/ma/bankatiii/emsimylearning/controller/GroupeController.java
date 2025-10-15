package ma.bankatiii.emsimylearning.controller;
import ma.bankatiii.emsimylearning.model.Groupe;
import ma.bankatiii.emsimylearning.repository.GroupeRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@RequestMapping("/groupes")
public class GroupeController {
    
    @Autowired
    private GroupeRepo groupeRepo;

    @GetMapping
    public String listGroupes(Model model) {
        model.addAttribute("groupes", groupeRepo.findAll());
        model.addAttribute("newGroupe", new Groupe());
        return "groupes";
    }

    @PostMapping("/add")
    public String addGroupe(@RequestParam String groupeName, RedirectAttributes redirectAttributes) {
        try {
            if (groupeName == null || groupeName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Le nom du groupe est obligatoire");
                return "redirect:/groupes";
            }

            Groupe groupe = new Groupe();
            groupe.setGroupe(groupeName.trim());
            groupeRepo.save(groupe);
            
            redirectAttributes.addFlashAttribute("successMessage", "Groupe ajouté avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de l'ajout du groupe: " + e.getMessage());
        }
        return "redirect:/groupes";
    }
}
