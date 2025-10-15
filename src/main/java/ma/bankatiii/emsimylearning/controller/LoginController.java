package ma.bankatiii.emsimylearning.controller;
import jakarta.servlet.http.HttpSession;
import ma.bankatiii.emsimylearning.model.Administration;
import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.repository.AdminRepo;
import ma.bankatiii.emsimylearning.repository.EnseignantRepo;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired  private AdminRepo adminRepo;
    @Autowired   private  EnseignantRepo enseignantRepo;
    @Autowired  private  EtudiantRepo etudiantRepo;

    @GetMapping("/")
    public String showloginform() {
        return "login";
    }
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Administration Admin = adminRepo.findByEmailAndPassword(email, password);
        System.out.println("Login request received with email: " + email);

        if (Admin != null) {
            session.setAttribute("user", Admin);
            session.setAttribute("role", "ADMIN");
            return "redirect:/admin";
        }
        else {
            System.out.println("Admin not found");
        }
        Enseignant enseignant = enseignantRepo.findByEmailAndPassword(email, password);
        System.out.println("Login request received with email: " + email);

        if (enseignant != null) {
            session.setAttribute("user", enseignant);
            session.setAttribute("role", "ENSEIGNANT");
            return "redirect:/enseigant";
        }
        else {
            System.out.println("Enseignant not found");
        }
        Etudiant etudiant = etudiantRepo.findByEmailAndPassword(email, password);
        System.out.println("Login request received with email: " + email);
        if (etudiant != null) {
            // Charger l'étudiant avec son groupe et les enseignants (fetch join)
            Etudiant etudiantFull = etudiantRepo.findByEmailWithGroupeAndEnseignants(email);
            if (etudiantFull != null) {
                session.setAttribute("user", etudiantFull);
            } else {
                session.setAttribute("user", etudiant);
            }
            session.setAttribute("role", "ETUDIANT");
            return "redirect:/etudiant";
        }
        else {
            System.out.println("Etudiant not found");
        }

        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}



