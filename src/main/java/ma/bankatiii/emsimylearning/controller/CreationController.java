package ma.bankatiii.emsimylearning.controller;
import ma.bankatiii.emsimylearning.model.*;
import ma.bankatiii.emsimylearning.repository.ModuleRepository;
import ma.bankatiii.emsimylearning.repository.QuizRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ma.bankatiii.emsimylearning.service.CourseService;
import jakarta.servlet.http.HttpSession;
import ma.bankatiii.emsimylearning.model.Module;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import ma.bankatiii.emsimylearning.model.Evaluation_finale;
import ma.bankatiii.emsimylearning.repository.Evaluation_finaleRepo;
import jakarta.annotation.PostConstruct;
import ma.bankatiii.emsimylearning.repository.GroupeRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/creation")
public class CreationController {

    private static final Logger logger = LoggerFactory.getLogger(CreationController.class);

    @Autowired private CourseService courseService;
    @Autowired private ModuleRepository moduleRepository;
    @Autowired private QuizRepo quizRepo;
    @Autowired private Evaluation_finaleRepo evaluationFinaleRepo;
    @Autowired private GroupeRepo groupeRepo;
    @Autowired private EtudiantRepo etudiantRepo;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostConstruct
    public void init() {
        File uploadDirFile = new File(uploadDir);
        if (!uploadDirFile.exists()) {
            uploadDirFile.mkdirs();
        }
        File evaluationsDir = new File(uploadDirFile, "evaluations");
        if (!evaluationsDir.exists()) {
            evaluationsDir.mkdirs();
        }
    }
    @GetMapping("/course")
    public String showCourseCreationForm(Model model, HttpSession session) {
        Cours course = (Cours) session.getAttribute("currentCourse");
        if (course == null) {
            course = new Cours();
        }
        model.addAttribute("course", course);
        return "course-creation";
    }
    @PostMapping("/course/save")
    public String saveCourse(@RequestParam String titre,
                           @RequestParam String description,
                           @RequestParam(required = false) String dateInscription,
                           @RequestParam(required = false) String dateFin,
                           @RequestParam(required = false) String nbrModules,
                           HttpSession session,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }
            Enseignant enseignant = (Enseignant) user;

            if (titre == null || titre.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Le titre du cours est obligatoire");
                return "course-creation";
            }
            if (description == null || description.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "La description du cours est obligatoire");
                return "course-creation";
            }
            Cours course = new Cours();
            course.setTitre(titre.trim());
            course.setDescription(description.trim());
            course.setEnseignant(enseignant);

            if (dateInscription != null && !dateInscription.isEmpty()) {
                try {
                    course.setDateInscription(LocalDate.parse(dateInscription));
                } catch (DateTimeParseException e) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Format de date d'inscription invalide");
                    return "course-creation";
                }
            }
            if (dateFin != null && !dateFin.isEmpty()) {
                try {
                    course.setDateFin(LocalDate.parse(dateFin));
                } catch (DateTimeParseException e) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Format de date de fin invalide");
                    return "course-creation";
                }
            }
            if (nbrModules != null && !nbrModules.isEmpty()) {
                try {
                    course.setNbrModules(Integer.parseInt(nbrModules));
                } catch (NumberFormatException e) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Le nombre de modules doit être un nombre entier");
                    return "course-creation";
                }
            }
            courseService.saveCourse(course);

            session.setAttribute("currentCourse", course);

            return "redirect:/creation/step2";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue lors de la création du cours : " + e.getMessage());
            return "redirect:/creation/failed-page";
        }
    }

    @GetMapping("/step2")
    public String showStep2() {
        return "step2";
    }

    @GetMapping("/success-page")
    public String showSuccessPage(Model model) {
        return "succes-form";
    }

    @GetMapping("/failed-page")
    public String showFailedPage(Model model) {
        return "failed-form";
    }

    @PostMapping("/cours/save")
    public String saveModule(@RequestParam String titre,
                             @RequestParam String contenu,
                             @RequestParam(required = false) List<MultipartFile> videos,
                             @RequestParam(required = false) List<String> ressources,
                             @RequestParam(required = false) String quizTitre,
                             @RequestParam(required = false) String quizDescription,
                             @RequestParam(required = false, defaultValue = "10.0") double noteMinimum,
                             @RequestParam(required = false) List<String> questions,
                             @RequestParam(required = false) List<String> choixA,
                             @RequestParam(required = false) List<String> choixB,
                             @RequestParam(required = false) List<String> choixC,
                             @RequestParam(required = false) List<String> choixD,
                             @RequestParam(required = false) List<String> bonneréponses,
                             @RequestParam(required = false) String action,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }

            Cours cours = (Cours) session.getAttribute("currentCourse");
            if (cours == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Aucun cours en cours de création");
                return "redirect:/creation/course";
            }

            if (titre == null || titre.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Le titre du module est obligatoire");
                return "redirect:/creation/step2";
            }

            if (contenu == null || contenu.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Le contenu du module est obligatoire");
                return "redirect:/creation/step2";
            }

            Module module = new Module();
            module.setTitre(titre.trim());
            module.setContenu(contenu.trim());


            String videoUploadDir = uploadDir + File.separator + "videos";
            File dir = new File(videoUploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            if (videos != null && !videos.isEmpty()) {
                for (MultipartFile video : videos) {
                    if (video != null && !video.isEmpty()) {
                        String fileName = System.currentTimeMillis() + "_" + video.getOriginalFilename();
                        File dest = new File(videoUploadDir + File.separator + fileName);
                        video.transferTo(dest);
                        
                        Ressources ressource = new Ressources();
                        ressource.setNom(video.getOriginalFilename());
                        ressource.setType("video");
                        ressource.setUrl("/uploads/videos/" + fileName);
                        module.addRessource(ressource);
                    }
                }
            }

            // Traitement des ressources
            if (ressources != null && !ressources.isEmpty()) {
                for (String ressource : ressources) {
                    if (ressource != null && !ressource.trim().isEmpty()) {
                        Ressources res = new Ressources();
                        res.setNom(ressource.trim());
                        res.setType("lien");
                        res.setUrl(ressource.trim());
                        module.addRessource(res);
                    }
                }
            }

            if (quizTitre != null && !quizTitre.trim().isEmpty()) {
                Quiz quiz = new Quiz();
                quiz.setTitre(quizTitre.trim());
                quiz.setDescription(quizDescription != null ? quizDescription.trim() : "");
                quiz.setNoteMinimum(noteMinimum);
                quiz.setModule(module);
                module.setQuiz(quiz);

                if (questions != null && !questions.isEmpty()) {
                    for (int i = 0; i < questions.size(); i++) {
                        if (questions.get(i) != null && !questions.get(i).trim().isEmpty()) {
                            Questions q = new Questions();
                            q.setQuestion(questions.get(i).trim());
                            q.setChoixA(choixA != null && i < choixA.size() ? choixA.get(i).trim() : "");
                            q.setChoixB(choixB != null && i < choixB.size() ? choixB.get(i).trim() : "");
                            q.setChoixC(choixC != null && i < choixC.size() ? choixC.get(i).trim() : "");
                            q.setChoixD(choixD != null && i < choixD.size() ? choixD.get(i).trim() : "");
                            q.setBonneréponse(bonneréponses != null && i < bonneréponses.size() ? bonneréponses.get(i).trim() : "");
                            quiz.addQuestion(q);
                        }
                    }
                }
            }


            cours.addModule(module);
            cours = courseService.saveCourse(cours);
            session.setAttribute("currentCourse", cours);


            if ("next".equals(action)) {
                return "redirect:/creation/final-evaluation";
            } else {
                return "redirect:/creation/step2";
            }

        } catch (Exception e) {
            logger.error("Erreur lors de la création du module", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue lors de la création du module : " + e.getMessage());
            return "redirect:/creation/step2";
        }
    }

    @GetMapping("/final-evaluation")
    public String showFinalEvaluationForm(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Cours cours = (Cours) session.getAttribute("currentCourse");
        if (cours == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Aucun cours en cours de création");
            return "redirect:/creation/course";
        }
        model.addAttribute("course", cours);
        return "final-evaluation-create";
    }

    @PostMapping("/final-evaluation/save")
    public String saveFinalEvaluation(@RequestParam String titre,
                                    @RequestParam String description,
                                    @RequestParam(required = false, defaultValue = "10.0") double noteMinimum,
                                    @RequestParam("fichier") MultipartFile fichier,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }

            Cours cours = (Cours) session.getAttribute("currentCourse");
            if (cours == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Aucun cours en cours de création");
                return "redirect:/creation/course";
            }

            if (titre == null || titre.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Le titre de l'évaluation est obligatoire");
                return "redirect:/creation/final-evaluation";
            }

            if (description == null || description.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "La description de l'évaluation est obligatoire");
                return "redirect:/creation/final-evaluation";
            }

            Evaluation_finale evaluation = new Evaluation_finale();
            evaluation.setTitre(titre.trim());
            evaluation.setDescription(description.trim());
            evaluation.setNote_minum((float) noteMinimum);
            evaluation.setCours(cours);
            cours.setEvaluation_finale(evaluation);

            if (fichier != null && !fichier.isEmpty()) {

                if (fichier.getSize() > 10 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Le fichier ne doit pas dépasser 10MB");
                    return "redirect:/creation/final-evaluation";
                }

                // Création du dossier pour les évaluations s'il n'existe pas
                String evaluationUploadDir = uploadDir + File.separator + "evaluations";
                File dir = new File(evaluationUploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                // Génération d'un nom de fichier unique
                String nomFichier = System.currentTimeMillis() + "_" + fichier.getOriginalFilename();
                String cheminFichier = evaluationUploadDir + File.separator + nomFichier;

                // Sauvegarde du fichier
                File dest = new File(cheminFichier);
                fichier.transferTo(dest);

                // Mise à jour du lien de téléchargement
                evaluation.setLien_telechargement("/uploads/evaluations/" + nomFichier);
            }

            // Sauvegarde du cours
            courseService.saveCourse(cours);

            return "redirect:/creation/publish-course";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue lors de la création de l'évaluation finale : " + e.getMessage());
            return "redirect:/creation/failed-page";
        }
    }

    @GetMapping("/publish-course")
    public String showPublishCourseForm(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }
            Enseignant enseignant = (Enseignant) user;

            // Récupération du cours en cours de création
            Cours cours = (Cours) session.getAttribute("currentCourse");
            if (cours == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Aucun cours en cours de création");
                return "redirect:/creation/course";
            }

            // Récupération uniquement des groupes de l'enseignant
            List<Groupe> enseignantsGroupes = groupeRepo.findByEnseignantsContaining(enseignant);
            
            model.addAttribute("course", cours);
            model.addAttribute("allGroupes", enseignantsGroupes);
            
            return "publish-course";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue : " + e.getMessage());
            return "redirect:/creation/failed-page";
        }
    }

    @PostMapping("/publish-course/save")
    public String publishCourse(@RequestParam(required = false) List<Long> selectedGroupes,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            // Vérification de l'authentification
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }
            Enseignant enseignant = (Enseignant) user;

            // Récupération du cours en cours de création
            Cours cours = (Cours) session.getAttribute("currentCourse");
            if (cours == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Aucun cours en cours de création");
                return "redirect:/creation/course";
            }

            // Chargement des modules et de l'évaluation finale
            cours = courseService.getCourseWithAllDetailsById(cours.getId())
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé"));

            // Vérification des modules
            if (cours.getModules() == null || cours.getModules().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Le cours doit contenir au moins un module");
                return "redirect:/creation/step2";
            }

            // Vérification de l'évaluation finale
            if (cours.getEvaluation_finale() == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Une évaluation finale est requise");
                return "redirect:/creation/final-evaluation";
            }

            // Vérification des groupes
            if (selectedGroupes == null || selectedGroupes.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Veuillez sélectionner au moins un groupe");
                return "redirect:/creation/publish-course";
            }

            // Chargement des groupes
            cours = courseService.getCourseWithGroupsById(cours.getId())
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé"));

            // Récupération et validation des groupes
            List<Groupe> groupes = groupeRepo.findAllById(selectedGroupes);
            if (groupes.size() != selectedGroupes.size()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Certains groupes sélectionnés n'existent pas");
                return "redirect:/creation/publish-course";
            }

            // Vérification que l'enseignant a accès à tous les groupes
            for (Groupe groupe : groupes) {
                logger.info("Vérification de l'accès pour le groupe: {}", groupe.getGroupe());
                logger.info("Enseignants du groupe (avant vérification contains): {}", groupe.getEnseignants());
                logger.info("Enseignant actuel: {}", enseignant.getId());
                logger.info("Enseignant actuel email: {}", enseignant.getEmail());
                logger.info("Enseignant actuel nom: {}", enseignant.getNom());
                
                // Log des IDs des enseignants du groupe pour le débogage
                boolean hasAccess = false;
                if (groupe.getEnseignants() != null) {
                    for (Enseignant teacherInGroup : groupe.getEnseignants()) {
                        logger.info("ID Enseignant dans groupe {}: {}", groupe.getGroupe(), teacherInGroup.getId());
                        if (teacherInGroup.getId().equals(enseignant.getId())) {
                            hasAccess = true;
                            break;
                        }
                    }
                }

                if (!hasAccess) {
                    logger.error("Accès refusé - L'enseignant {} n'est pas dans la liste des enseignants du groupe {}", 
                        enseignant.getId(), groupe.getGroupe());
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        "Vous n'avez pas accès au groupe : " + groupe.getGroupe());
                    return "redirect:/creation/publish-course";
                }
            }

            // Mise à jour des groupes du cours
            cours.setGroupes(groupes);

            // Sauvegarde du cours
            cours = courseService.saveCourse(cours);

            // Nettoyage de la session
            session.removeAttribute("currentCourse");

            redirectAttributes.addFlashAttribute("successMessage", "Le cours a été publié avec succès");
            return "redirect:/creation/success-page";

        } catch (Exception e) {
            logger.error("Erreur lors de la publication du cours", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Une erreur est survenue lors de la publication du cours : " + e.getMessage());
            return "redirect:/creation/failed-page";
        }
    }

    // New confirmation overview page (Part 2)
    @GetMapping("/confirmation")
    public String showConfirmationOverview(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Cours cours = (Cours) session.getAttribute("currentCourse");
        if (cours == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Aucun cours en cours de création");
            return "redirect:/creation/course";
        }
        // Load full course details including modules, evaluation, and groups
        Cours fullCourse = courseService.getCourseWithAllDetailsById(cours.getId())
                                    .orElseThrow(() -> new RuntimeException("Cours non trouvé avec tous les détails"));
        model.addAttribute("course", fullCourse);
        return "confirmation-overview";
    }

    @GetMapping("/passer-evaluation/{moduleId}")
    public String passerEvaluation(@PathVariable Long moduleId, Model model, HttpSession session) {
        try {
            Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));
            
            Cours cours = module.getCours();
            session.setAttribute("currentCourse", cours);
            
            model.addAttribute("course", cours);
            return "final-evaluation";
        } catch (Exception e) {
            return "redirect:/courses";
        }
    }

    @GetMapping("/teacher/my-classes")
    public String showMyClasses(Model model,
                                HttpSession session,
                                RedirectAttributes redirectAttributes,
                                @RequestParam(required = false) Long groupeId) {
        try {
            Object user = session.getAttribute("user");
            if (user == null || !(user instanceof Enseignant)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous devez être connecté en tant qu'enseignant");
                return "redirect:/";
            }
            Enseignant enseignant = (Enseignant) user;

            List<Groupe> enseignantsGroupes = groupeRepo.findByEnseignantsContaining(enseignant);
            List<Etudiant> students = new ArrayList<>();

            if (groupeId != null) {
                // Si un groupe est sélectionné, récupérer uniquement les étudiants de ce groupe
                Groupe selectedGroupe = enseignantsGroupes.stream()
                                                    .filter(g -> g.getId().equals(groupeId))
                                                    .findFirst()
                                                    .orElse(null);
                if (selectedGroupe != null) {
                    students.addAll(selectedGroupe.getEtudiants());
                }
            } else {
                // Sinon, récupérer tous les étudiants de tous les groupes de l'enseignant
                for (Groupe groupe : enseignantsGroupes) {
                    students.addAll(groupe.getEtudiants());
                }
            }

            model.addAttribute("students", students);
            model.addAttribute("allGroupes", enseignantsGroupes); // Pour le filtre déroulant
            model.addAttribute("selectedGroupeId", groupeId); // Pour maintenir le groupe sélectionné
            model.addAttribute("enseignant", enseignant);

            return "my-classes";
        } catch (Exception e) {
            logger.error("Erreur lors de l'affichage des classes de l'enseignant", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur est survenue lors de l'affichage de vos classes : " + e.getMessage());
            return "redirect:/"; // Rediriger vers l'accueil ou une page d'erreur
        }
    }

}
