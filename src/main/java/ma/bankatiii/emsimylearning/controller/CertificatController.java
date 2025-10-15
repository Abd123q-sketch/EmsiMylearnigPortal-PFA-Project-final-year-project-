package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.model.Certificat;
import ma.bankatiii.emsimylearning.repository.CoursRepo;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import ma.bankatiii.emsimylearning.repository.CertificatRepo;
import ma.bankatiii.emsimylearning.service.CertificatService;
import ma.bankatiii.emsimylearning.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;

@Controller
public class CertificatController {

    private static final Logger logger = LoggerFactory.getLogger(CertificatController.class);

    @Autowired
    private CoursRepo coursRepo;
    @Autowired
    private EtudiantRepo etudiantRepo;
    @Autowired
    private CertificatService certificatService;
    @Autowired
    private CertificatRepo certificatRepo;
    @Autowired
    private EmailService emailService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @GetMapping("/certificat/create")
    public String showCertificatCreate(@RequestParam Long coursId, @RequestParam Long etudiantId, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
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
            return "redirect:/enseigant/tests";
        }
        // Empêcher la génération si déjà existant
        if (certificatRepo.existsByEtudiantAndCours(etudiant, cours)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Un certificat existe déjà pour cet étudiant et ce cours.");
            return "redirect:/enseigant/note-generale/" + coursId + "/" + etudiantId;
        }
        model.addAttribute("cours", cours);
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("enseignant", enseignant);
        return "certificat-create";
    }

    @PostMapping("/certificat/generer")
    public String genererCertificat(@RequestParam Long coursId,
                                    @RequestParam Long etudiantId,
                                    @RequestPart("certificatPdf") MultipartFile certificatPdf,
                                    @RequestParam("noteGenerale") Double noteGenerale,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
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
            return "redirect:/enseigant/tests";
        }
        
        // Vérifier qu'un certificat n'existe pas déjà pour cet étudiant et ce cours
        if (certificatRepo.existsByEtudiantAndCours(etudiant, cours)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Un certificat existe déjà pour cet étudiant et ce cours.");
            return "redirect:/enseigant/note-generale/" + coursId + "/" + etudiantId;
        }
        
        if (certificatPdf == null || certificatPdf.isEmpty() || !certificatPdf.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            model.addAttribute("errorMessage", "Veuillez uploader un fichier PDF valide.");
            model.addAttribute("cours", cours);
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("enseignant", enseignant);
            return "certificat-create";
        }
        try {
            // Sauvegarder le PDF dans /uploads/certificats/
            String certificatsDir = uploadDir + File.separator + "certificats";
            File dir = new File(certificatsDir);
            if (!dir.exists()) dir.mkdirs();
            String nomFichier = "certificat_" + etudiant.getId() + "_" + cours.getId() + "_" + System.currentTimeMillis() + ".pdf";
            String cheminFichier = certificatsDir + File.separator + nomFichier;
            certificatPdf.transferTo(new File(cheminFichier));
            String lienFichier = "/certificats/" + nomFichier;

            // Créer et sauvegarder le certificat
            Certificat certificat = new Certificat();
            certificat.setEtudiant(etudiant);
            certificat.setCours(cours);
            certificat.setEnseignant(enseignant);
            certificat.setTitre("Certificat personnalisé Canva");
            certificat.setNomEtudiant(etudiant.getNom().trim() + " " + etudiant.getPrenom().trim());
            certificat.setNomCours(cours.getTitre());
            certificat.setDateValidation(LocalDateTime.now());
            certificat.setNomEnseignant(enseignant.getNom().trim() + " " + enseignant.getPrenom().trim());
            certificat.setDateGeneration(LocalDateTime.now());
            certificat.setModeleUtilise("canva-pdf");
            certificat.setNoteGenerale(noteGenerale != null ? noteGenerale : 0.0);
            certificat.setLienFichier(lienFichier);
            certificat.setEstvalide(true);
            
            try {
                certificatRepo.save(certificat);
            } catch (org.springframework.dao.DataIntegrityViolationException e) {
                // Gérer l'erreur de contrainte d'unicité
                logger.warn("Tentative de création d'un certificat en double pour l'étudiant {} et le cours {}", 
                           etudiant.getNom() + " " + etudiant.getPrenom(), cours.getTitre());
                redirectAttributes.addFlashAttribute("errorMessage", "Un certificat existe déjà pour cet étudiant et ce cours.");
                return "redirect:/enseigant/note-generale/" + coursId + "/" + etudiantId;
            }

            // Envoyer le message à l'étudiant
            certificatService.envoyerCertificatParMessage(certificat);
            
            // Envoyer également par email si l'étudiant a un email
            if (etudiant.getEmail() != null && !etudiant.getEmail().trim().isEmpty()) {
                try {
                    emailService.envoyerCertificatParEmail(certificat, etudiant.getEmail());
                    logger.info("Certificat envoyé par email à l'étudiant {} (Email: {})", etudiant.getNom() + " " + etudiant.getPrenom(), etudiant.getEmail());
                } catch (Exception e) {
                    logger.warn("Échec de l'envoi par email pour l'étudiant {}: {}", etudiant.getNom() + " " + etudiant.getPrenom(), e.getMessage());
                    // On continue même si l'email échoue, le message interne est suffisant
                }
            }
            
            logger.info("Certificat PDF envoyé avec succès à l'étudiant {} (ID={}) pour le cours {} (ID={})", etudiant.getNom() + " " + etudiant.getPrenom(), etudiant.getId(), cours.getTitre(), cours.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Certificat PDF envoyé avec succès par message interne et email !");
            return "redirect:/enseigant/note-generale/" + coursId + "/" + etudiantId;
        } catch (IOException e) {
            model.addAttribute("errorMessage", "Erreur lors de l'upload du PDF : " + e.getMessage());
            model.addAttribute("cours", cours);
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("enseignant", enseignant);
            return "certificat-create";
        } catch (Exception e) {
            logger.error("Erreur inattendue lors de la génération du certificat : {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Erreur inattendue lors de la génération du certificat : " + e.getMessage());
            model.addAttribute("cours", cours);
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("enseignant", enseignant);
            return "certificat-create";
        }
    }
} 