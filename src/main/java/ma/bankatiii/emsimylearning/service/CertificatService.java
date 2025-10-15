package ma.bankatiii.emsimylearning.service;

import ma.bankatiii.emsimylearning.model.Certificat;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.model.Message;
import ma.bankatiii.emsimylearning.repository.CertificatRepo;
import ma.bankatiii.emsimylearning.repository.ProgressionModuleRepo;
import ma.bankatiii.emsimylearning.repository.SoumissionEvaluationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class CertificatService {

    @Autowired
    private CertificatRepo certificatRepo;

    @Autowired
    private ProgressionModuleRepo progressionModuleRepo;

    @Autowired
    private SoumissionEvaluationRepo soumissionEvaluationRepo;

    @Autowired
    private MessageService messageService;

    @Value("${file.upload-dir}")
    private String uploadDir;


    public boolean isCoursValide(Etudiant etudiant, Cours cours) {
        // Vérifier que tous les modules sont validés
        if (cours.getModules() == null || cours.getModules().isEmpty()) {
            return false;
        }

        for (ma.bankatiii.emsimylearning.model.Module module : cours.getModules()) {
            Optional<ma.bankatiii.emsimylearning.model.ProgressionModule> progression = 
                progressionModuleRepo.findByEtudiantAndModule(etudiant, module);
            
            if (progression.isEmpty() || 
                progression.get().getEtat() != ma.bankatiii.emsimylearning.model.ProgressionModule.EtatModule.VALIDE) {
                return false;
            }
        }

        // Vérifier l'évaluation finale
        if (cours.getEvaluation_finale() != null) {
            Optional<ma.bankatiii.emsimylearning.model.SoumissionEvaluation> soumission = 
                soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, cours.getEvaluation_finale());
            
            if (soumission.isEmpty() || soumission.get().getNote() == null || 
                soumission.get().getNote() < cours.getEvaluation_finale().getNote_minum()) {
                return false;
            }
        }

        return true;
    }

    public double calculerNoteGenerale(Etudiant etudiant, Cours cours) {
        // Moyenne des modules (40%)
        double moyenneModules = 0;
        int nbModules = 0;
        
        if (cours.getModules() != null) {
            for (ma.bankatiii.emsimylearning.model.Module module : cours.getModules()) {
                Optional<ma.bankatiii.emsimylearning.model.ProgressionModule> progression = 
                    progressionModuleRepo.findByEtudiantAndModule(etudiant, module);
                
                if (progression.isPresent() && progression.get().getNoteModule() != null) {
                    moyenneModules += progression.get().getNoteModule();
                    nbModules++;
                }
            }
        }
        
        moyenneModules = nbModules > 0 ? moyenneModules / nbModules : 0;

        double noteFinale = 0;
        if (cours.getEvaluation_finale() != null) {
            Optional<ma.bankatiii.emsimylearning.model.SoumissionEvaluation> soumission = 
                soumissionEvaluationRepo.findByEtudiantAndEvaluationFinale(etudiant, cours.getEvaluation_finale());
            
            if (soumission.isPresent() && soumission.get().getNote() != null) {
                noteFinale = soumission.get().getNote() * 5; // Conversion sur 100
            }
        }


        return moyenneModules * 0.4 + noteFinale * 0.6;
    }

    @Transactional
    public Certificat genererCertificat(Etudiant etudiant, Cours cours, Enseignant enseignant, 
                                       String modeleUtilise, String titrePersonnalise) throws IOException {
        
        // Vérifier que le cours est validé
        if (!isCoursValide(etudiant, cours)) {
            throw new IllegalArgumentException("L'étudiant n'a pas validé ce cours");
        }

        // Vérifier qu'un certificat n'existe pas déjà
        if (certificatRepo.existsByEtudiantAndCours(etudiant, cours)) {
            throw new IllegalArgumentException("Un certificat existe déjà pour cet étudiant et ce cours");
        }

        // Calculer la note générale
        double noteGenerale = calculerNoteGenerale(etudiant, cours);

        // Créer le certificat
        Certificat certificat = new Certificat();
        certificat.setEtudiant(etudiant);
        certificat.setCours(cours);
        certificat.setEnseignant(enseignant);
        certificat.setTitre(titrePersonnalise != null ? titrePersonnalise : "Certificat de réussite");
        certificat.setNomEtudiant(etudiant.getNom() + " " + etudiant.getPrenom());
        certificat.setNomCours(cours.getTitre());
        certificat.setDateValidation(LocalDateTime.now());
        certificat.setNomEnseignant(enseignant.getNom() + " " + enseignant.getPrenom());
        certificat.setDateGeneration(LocalDateTime.now());
        certificat.setModeleUtilise(modeleUtilise);
        certificat.setNoteGenerale(noteGenerale);

        // Générer le fichier PDF
        String nomFichier = "certificat_" + etudiant.getId() + "_" + cours.getId() + "_" + 
                           System.currentTimeMillis() + ".pdf";
        
        // Créer le dossier certificats s'il n'existe pas
        String certificatsDir = uploadDir + File.separator + "certificats";
        File dir = new File(certificatsDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String cheminFichier = certificatsDir + File.separator + nomFichier;
        certificat.setLienFichier("/uploads/certificats/" + nomFichier);

        // Générer le PDF
        genererPDFCertificat(certificat, cheminFichier);

        // Sauvegarder le certificat
        return certificatRepo.save(certificat);
    }

    /**
     * Génère le fichier PDF du certificat
     */
    private void genererPDFCertificat(Certificat certificat, String cheminFichier) throws IOException {
        // Créer le contenu HTML du certificat
        String htmlContent = genererHTMLCertificat(certificat);
        
        // Pour l'instant, on sauvegarde le HTML (on pourrait utiliser une librairie PDF plus tard)
        Path path = Paths.get(cheminFichier);
        Files.write(path, htmlContent.getBytes());
    }

    private String genererHTMLCertificat(Certificat certificat) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dateValidation = certificat.getDateValidation().format(formatter);
        String dateGeneration = certificat.getDateGeneration().format(formatter);
        
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Certificat - %s</title>
                <style>
                    body { font-family: 'Arial', sans-serif; margin: 0; padding: 40px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
                    .certificate { background: white; border-radius: 20px; padding: 60px; box-shadow: 0 20px 40px rgba(0,0,0,0.1); text-align: center; max-width: 800px; margin: 0 auto; }
                    .header { border-bottom: 3px solid #667eea; padding-bottom: 30px; margin-bottom: 40px; }
                    .logo { font-size: 2.5em; color: #667eea; font-weight: bold; margin-bottom: 10px; }
                    .title { font-size: 2.2em; color: #333; margin: 20px 0; font-weight: 300; }
                    .student-name { font-size: 2.8em; color: #667eea; font-weight: bold; margin: 30px 0; text-transform: uppercase; }
                    .course-name { font-size: 1.8em; color: #555; margin: 20px 0; }
                    .details { font-size: 1.2em; color: #666; line-height: 1.8; margin: 40px 0; }
                    .grade { font-size: 1.5em; color: #28a745; font-weight: bold; margin: 20px 0; }
                    .signatures { display: flex; justify-content: space-between; margin-top: 60px; }
                    .signature { text-align: center; }
                    .signature-line { border-top: 2px solid #333; width: 200px; margin: 10px auto; }
                    .date { font-size: 1.1em; color: #888; margin-top: 40px; }
                    .footer { margin-top: 40px; font-size: 0.9em; color: #999; }
                </style>
            </head>
            <body>
                <div class="certificate">
                    <div class="header">
                        <div class="logo">EMSI</div>
                        <div style="font-size: 1.2em; color: #666;">École Marocaine des Sciences de l'Ingénieur</div>
                    </div>
                    
                    <div class="title">Certificat de Réussite</div>
                    
                    <div class="details">
                        Ce certificat est décerné à
                    </div>
                    
                    <div class="student-name">%s</div>
                    
                    <div class="details">
                        pour avoir complété avec succès le cours
                    </div>
                    
                    <div class="course-name">%s</div>
                    
                    <div class="grade">
                        Note générale : %.1f/20
                    </div>
                    
                    <div class="details">
                        Date de validation : %s<br>
                        Modèle utilisé : %s
                    </div>
                    
                    <div class="signatures">
                        <div class="signature">
                            <div class="signature-line"></div>
                            <div>%s</div>
                            <div style="font-size: 0.9em; color: #666;">Enseignant</div>
                        </div>
                        <div class="signature">
                            <div class="signature-line"></div>
                            <div>EMSI</div>
                            <div style="font-size: 0.9em; color: #666;">Institution</div>
                        </div>
                    </div>
                    
                    <div class="date">
                        Généré le %s
                    </div>
                    
                    <div class="footer">
                        Ce certificat est généré automatiquement par le système EMSI MyLearning.<br>
                        Numéro de certificat : CERT-%d
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                certificat.getNomEtudiant(),
                certificat.getNomCours(),
                certificat.getNoteGenerale(),
                dateValidation,
                certificat.getModeleUtilise(),
                certificat.getNomEnseignant(),
                dateGeneration,
                certificat.getId()
            );
    }

    /**
     * Envoie le certificat par message à l'étudiant
     */
    @Transactional
    public void envoyerCertificatParMessage(Certificat certificat) {
        Message message = new Message();
        message.setSenderType("Enseignant");
        message.setSenderId(certificat.getEnseignant().getId());
        message.setReceiverType("Etudiant");
        message.setReceiverId(certificat.getEtudiant().getId());
        message.setSubject("🎓 Certificat prêt - %s".formatted(certificat.getNomCours()));
        
        // Générer le contenu HTML professionnel
        String contenu = genererContenuMessageCertificat(certificat);
        
        message.setContent(contenu);
        
        messageService.sendMessage(message);
        
        // Mettre à jour l'état du certificat
        certificat.setEtat(Certificat.EtatCertificat.ENVOYE);
        certificatRepo.save(certificat);
    }

    /**
     * Génère le contenu HTML professionnel pour le message de certificat
     */
    private String genererContenuMessageCertificat(Certificat certificat) {
        String dateValidation = certificat.getDateValidation().format(
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")
        );
        
        return """
            🎉 FÉLICITATIONS %s ! 🎉
            
            ✅ Votre certificat est prêt !
            
            📚 Cours : %s
            📊 Note : %.2f/20
            📅 Date : %s
            
            📄 <a href="%s" target="_blank" style="background: #28a745; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px; font-weight: bold;">TÉLÉCHARGER LE CERTIFICAT</a>
            
            🎯 Ce certificat atteste de votre réussite !
            
            Cordialement,
            %s
            """.formatted(
                certificat.getNomEtudiant().trim(),
                certificat.getNomCours(),
                certificat.getNoteGenerale(),
                dateValidation,
                certificat.getLienFichier(),
                certificat.getNomEnseignant().trim()
            );
    }

    /**
     * Récupère tous les certificats d'un étudiant
     */
    public List<Certificat> getCertificatsEtudiant(Etudiant etudiant) {
        return certificatRepo.findByEtudiantOrderByDateGenerationDesc(etudiant);
    }

    /**
     * Récupère tous les certificats d'un cours
     */
    public List<Certificat> getCertificatsCours(Cours cours) {
        return certificatRepo.findByCoursOrderByDateGenerationDesc(cours);
    }

    /**
     * Récupère un certificat spécifique
     */
    public Optional<Certificat> getCertificat(Long certificatId) {
        return certificatRepo.findById(certificatId);
    }

    /**
     * Marque un certificat comme téléchargé
     */
    @Transactional
    public void marquerCommeTelecharge(Long certificatId) {
        certificatRepo.findById(certificatId).ifPresent(certificat -> {
            certificat.setEtat(Certificat.EtatCertificat.TELECHARGE);
            certificatRepo.save(certificat);
        });
    }

    public boolean tousModulesValides(Etudiant etudiant, Cours cours) {
        if (cours.getModules() == null || cours.getModules().isEmpty()) return false;
        for (ma.bankatiii.emsimylearning.model.Module module : cours.getModules()) {
            Optional<ma.bankatiii.emsimylearning.model.ProgressionModule> progression = progressionModuleRepo.findByEtudiantAndModule(etudiant, module);
            if (progression.isEmpty() || progression.get().getEtat() != ma.bankatiii.emsimylearning.model.ProgressionModule.EtatModule.VALIDE) {
                return false;
            }
        }
        return true;
    }
} 