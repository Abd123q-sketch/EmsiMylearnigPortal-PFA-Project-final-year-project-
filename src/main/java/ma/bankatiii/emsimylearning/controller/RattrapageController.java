package ma.bankatiii.emsimylearning.controller;
import jakarta.servlet.http.HttpSession;
import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.model.Message;
import ma.bankatiii.emsimylearning.repository.CoursRepo;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import ma.bankatiii.emsimylearning.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RattrapageController {
    @Autowired
    private CoursRepo coursRepo;
    @Autowired
    private EtudiantRepo etudiantRepo;
    @Autowired
    private MessageService messageService;

    @GetMapping("/rattrapage/message")
    public String showRattrapageMessage(@RequestParam Long coursId, @RequestParam Long etudiantId, Model model, HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            model.addAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
            return "redirect:/login";
        }
        Enseignant enseignant = (Enseignant) user;
        Cours cours = coursRepo.findById(coursId).orElse(null);
        Etudiant etudiant = etudiantRepo.findById(etudiantId).orElse(null);
        if (cours == null || etudiant == null) {
            model.addAttribute("errorMessage", "Cours ou étudiant introuvable");
            return "redirect:/enseignant/tests";
        }
        String messageParDefaut = "Bonjour Monsieur/Madame " + etudiant.getNom() + ",<br><br>Vous avez échoué à l'évaluation du cours \"" + cours.getTitre() + "\".<br>Un rattrapage sera programmé prochainement.<br><br>Cordialement,<br>" + enseignant.getNom();
        model.addAttribute("messageParDefaut", messageParDefaut);
        model.addAttribute("cours", cours);
        model.addAttribute("etudiant", etudiant);
        return "rattrapage-message";
    }

    @PostMapping("/rattrapage/envoyer")
    public String envoyerRattrapage(@RequestParam Long coursId, @RequestParam Long etudiantId, @RequestParam String message, HttpSession session, RedirectAttributes redirectAttributes) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Enseignant)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
            return "redirect:/login";
        }
        Enseignant enseignant = (Enseignant) user;
        Cours cours = coursRepo.findById(coursId).orElse(null);
        Etudiant etudiant = etudiantRepo.findById(etudiantId).orElse(null);
        if (cours == null || etudiant == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cours ou étudiant introuvable");
            return "redirect:/enseignant/tests";
        }
        Message msg = new Message();
        msg.setSenderType("Enseignant");
        msg.setSenderId(enseignant.getId());
        msg.setReceiverType("Etudiant");
        msg.setReceiverId(etudiant.getId());
        msg.setSubject("⏰ Rattrapage - " + cours.getTitre());
        msg.setContent(message);
        messageService.sendMessage(msg);
        redirectAttributes.addFlashAttribute("successMessage", "Message de rattrapage envoyé à l'étudiant !");
        return "redirect:/enseigant/note-generale/" + coursId + "/" + etudiantId;
    }
} 