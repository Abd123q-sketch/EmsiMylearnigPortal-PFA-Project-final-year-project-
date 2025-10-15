package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Evaluation_finale;
import ma.bankatiii.emsimylearning.repository.CoursRepo;
import ma.bankatiii.emsimylearning.repository.Evaluation_finaleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

@Controller
public class EvaluationFinalePublicController {
    @Autowired
    private CoursRepo coursRepo;
    @Autowired
    private Evaluation_finaleRepo evaluationFinaleRepo;

    @GetMapping("/evaluation-finale/{coursId}")
    public String showEvaluationFinaleEtudiantPublic(@PathVariable Long coursId, HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            return "redirect:/login";
        }
        Optional<Cours> coursOpt = coursRepo.findById(coursId);
        if (coursOpt.isEmpty() || coursOpt.get().getEvaluation_finale() == null) {
            model.addAttribute("errorMessage", "Aucune évaluation finale trouvée pour ce cours.");
            model.addAttribute("evaluation", null);
            return "final-evaluation";
        }
        Evaluation_finale eval = coursOpt.get().getEvaluation_finale();
        model.addAttribute("evaluation", eval);
        model.addAttribute("soumission", null);
        return "final-evaluation";
    }

    @GetMapping("/evaluation-finale/eval/{evaluationId}")
    public String showEvaluationFinaleByIdPublic(@PathVariable Long evaluationId, HttpSession session, Model model) {
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            return "redirect:/login";
        }
        Optional<Evaluation_finale> evalOpt = evaluationFinaleRepo.findById(evaluationId);
        if (evalOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Aucune évaluation finale trouvée.");
            model.addAttribute("evaluation", null);
            return "final-evaluation";
        }
        model.addAttribute("evaluation", evalOpt.get());
        model.addAttribute("soumission", null);
        return "final-evaluation";
    }
} 