package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Quiz;
import ma.bankatiii.emsimylearning.repository.QuizRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ma.bankatiii.emsimylearning.dto.QuestionResultDTO;
import ma.bankatiii.emsimylearning.dto.QuizResultDTO;
import ma.bankatiii.emsimylearning.model.Questions;
import ma.bankatiii.emsimylearning.model.Module;
import ma.bankatiii.emsimylearning.model.ProgressionModule;
import ma.bankatiii.emsimylearning.repository.ProgressionModuleRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ma.bankatiii.emsimylearning.repository.ModuleRepository;
import ma.bankatiii.emsimylearning.repository.CoursRepo;
import ma.bankatiii.emsimylearning.model.Cours;

@Controller
@RequestMapping("/quiz")
public class QuizController {

    @Autowired
    private QuizRepo quizRepo;

    @Autowired
    private ProgressionModuleRepo progressionModuleRepo;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CoursRepo coursRepo;

    private static final Logger logger = LoggerFactory.getLogger(QuizController.class);

    @GetMapping("/{quizId}")
    public String showQuiz(@PathVariable Long quizId, 
                         Model model, 
                         HttpSession session, 
                         RedirectAttributes redirectAttributes) {

        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'étudiant.");
            return "redirect:/login";
        }
        Etudiant etudiant = (Etudiant) user;


        Optional<Quiz> quizOpt = quizRepo.findById(quizId);
        if (quizOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Quiz non trouvé.");
            return "redirect:/etudiant"; // Rediriger vers le tableau de bord de l'étudiant
        }
        Quiz quiz = quizOpt.get();
        Module module = quiz.getModule();
        Cours cours = module.getCours();
        List<Module> modules = cours.getModules();
        boolean isLastModule = modules != null && !modules.isEmpty() && modules.get(modules.size() - 1).getId().equals(module.getId());
        boolean allModulesValidated = true;
        if (modules != null) {
            for (Module m : modules) {
                Optional<ProgressionModule> pm = progressionModuleRepo.findByEtudiantAndModule(etudiant, m);
                if (pm.isEmpty() || pm.get().getEtat() != ProgressionModule.EtatModule.VALIDE) {
                    allModulesValidated = false;
                    break;
                }
            }
        }
        boolean showEvaluationFinaleButton = allModulesValidated;

        // 3. Ajouter les données au modèle pour la vue
        model.addAttribute("quiz", quiz);
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("studentName", etudiant.getNom() + " " + etudiant.getPrenom());
        model.addAttribute("userType", "Etudiant");
        model.addAttribute("showEvaluationFinaleButton", showEvaluationFinaleButton);
        model.addAttribute("cours", cours);

        // 4. Retourner la nouvelle page du quiz
        return "quiz-player";
    }

    @PostMapping("/submit/{quizId}")
    @ResponseBody
    public ResponseEntity<?> submitQuiz(@PathVariable Long quizId, 
                                                    @RequestBody Map<String, String> answers, 
                                                    HttpSession session) {
        // 1. Vérifier l'authentification
        Object user = session.getAttribute("user");
        if (user == null || !(user instanceof Etudiant)) {
            return ResponseEntity.status(403).body(Map.of(
                "error", "Vous devez être connecté en tant qu'étudiant pour soumettre le quiz."
            ));
        }

        // 2. Récupérer le quiz
        Optional<Quiz> quizOpt = quizRepo.findById(quizId);
        if (quizOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of(
                "error", "Quiz non trouvé."
            ));
        }
        Quiz quiz = quizOpt.get();
        Module module = quiz.getModule();
        Etudiant etudiant = (Etudiant) user;

        // 3. Vérifier si l'étudiant a déjà validé le module
        Optional<ProgressionModule> progressionOpt = progressionModuleRepo.findByEtudiantAndModule(etudiant, module);
        if (progressionOpt.isPresent() && progressionOpt.get().getEtat() == ProgressionModule.EtatModule.VALIDE) {
            logger.info("L'étudiant {} a déjà validé le module {}. Retake interdit.", etudiant.getId(), module.getId());
            return ResponseEntity.status(403).body(Map.of(
                "error", "Vous avez déjà validé ce quiz. Retake non autorisé."
            ));
        }

        // 4. Calculer le score
        int correctAnswersCount = 0;
        List<QuestionResultDTO> questionResults = new ArrayList<>();

        for (Questions question : quiz.getQuestions()) {
            String questionIdStr = String.valueOf(question.getId());
            String userAnswer = answers.get("question-" + questionIdStr);
            boolean isCorrect = userAnswer != null && userAnswer.equalsIgnoreCase(question.getBonneréponse());
            if (isCorrect) {
                correctAnswersCount++;
            }
            questionResults.add(new QuestionResultDTO(question.getId(), userAnswer, question.getBonneréponse(), isCorrect));
        }

        double score = (double) correctAnswersCount / quiz.getQuestions().size() * 100;

        // --- ProgressionModule update ---
        ProgressionModule.EtatModule etatModule = (score >= quiz.getNoteMinimum())
            ? ProgressionModule.EtatModule.VALIDE
            : ProgressionModule.EtatModule.INVALIDE;

        progressionModuleRepo.findByEtudiantAndModule(etudiant, module).ifPresentOrElse(
            pm -> {
                pm.setEtat(etatModule);
                pm.setNoteModule(score);
                progressionModuleRepo.save(pm);
                logger.info("ProgressionModule mise à jour : etudiant={}, module={}, etat={}, note={}", etudiant.getId(), module.getId(), etatModule, score);
            },
            () -> {
                ProgressionModule pm = new ProgressionModule();
                pm.setEtudiant(etudiant);
                pm.setModule(module);
                pm.setEtat(ProgressionModule.EtatModule.EN_ATTENTE); // Par défaut
                pm.setNoteModule(0.0);
                progressionModuleRepo.save(pm);
                // Mise à jour immédiate selon le score
                pm.setEtat(etatModule);
                pm.setNoteModule(score);
                progressionModuleRepo.save(pm);
                logger.info("ProgressionModule créée et mise à jour : etudiant={}, module={}, etat={}, note={}", etudiant.getId(), module.getId(), etatModule, score);
            }
        );

        // 5. Préparer le DTO de résultat
        QuizResultDTO resultDTO = new QuizResultDTO();
        resultDTO.setScore(score);
        resultDTO.setCorrectAnswers(correctAnswersCount);
        resultDTO.setTotalQuestions(quiz.getQuestions().size());
        resultDTO.setQuestionResults(questionResults);

        // 6. Retourner la réponse
        return ResponseEntity.ok(resultDTO);
    }
} 