package ma.bankatiii.emsimylearning.service;

import ma.bankatiii.emsimylearning.model.Certificat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.File;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;


    public void envoyerCertificatParEmail(Certificat certificat, String emailEtudiant) {
        try {
            System.out.println("=== ENVOI DE CERTIFICAT PAR EMAIL ===");
            System.out.println("Email destinataire: " + emailEtudiant);
            System.out.println("Certificat ID: " + certificat.getId());

            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Configuration de l'email
            helper.setTo(emailEtudiant);
            helper.setSubject("🎓 Félicitations ! Votre certificat EMSI MyLearning est prêt");
            helper.setFrom("emsimylearning@gmail.com");

            // Contenu HTML de l'email
            String contenuEmail = genererContenuEmail(certificat);
            helper.setText(contenuEmail, true); // true pour HTML

            // Ajouter le PDF en pièce jointe
            File fichierCertificat = new File(certificat.getLienFichier());
            if (fichierCertificat.exists()) {
                FileSystemResource file = new FileSystemResource(fichierCertificat);
                helper.addAttachment("Certificat_" + certificat.getNomCours() + "_" + certificat.getNomEtudiant() + ".pdf", file);
                System.out.println("✅ Pièce jointe ajoutée: " + fichierCertificat.getName());
            } else {
                System.out.println("⚠️ Fichier certificat non trouvé: " + certificat.getLienFichier());
            }

            // Envoyer l'email
            emailSender.send(message);
            System.out.println("✅ Email envoyé avec succès à " + emailEtudiant);
            System.out.println("=== FIN ENVOI EMAIL ===\n");

        } catch (MessagingException e) {
            System.err.println("❌ Erreur lors de l'envoi de l'email: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue lors de l'envoi de l'email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Génère le contenu HTML de l'email
     */
    private String genererContenuEmail(Certificat certificat) {
        return """
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Certificat EMSI MyLearning</title>
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        max-width: 600px;
                        margin: 0 auto;
                        padding: 20px;
                        background-color: #f8f9fa;
                    }
                    .email-container {
                        background: white;
                        border-radius: 10px;
                        padding: 30px;
                        box-shadow: 0 4px 15px rgba(0,0,0,0.1);
                    }
                    .header {
                        text-align: center;
                        margin-bottom: 30px;
                        padding-bottom: 20px;
                        border-bottom: 2px solid #28a745;
                    }
                    .logo {
                        font-size: 24px;
                        font-weight: bold;
                        color: #28a745;
                        margin-bottom: 10px;
                    }
                    .subtitle {
                        color: #666;
                        font-size: 16px;
                    }
                    .congratulations {
                        text-align: center;
                        margin: 30px 0;
                    }
                    .congratulations h2 {
                        color: #28a745;
                        margin-bottom: 10px;
                    }
                    .student-name {
                        font-size: 20px;
                        font-weight: bold;
                        color: #333;
                        margin-bottom: 5px;
                    }
                    .certificate-details {
                        background: #f8f9fa;
                        padding: 20px;
                        border-radius: 8px;
                        margin: 20px 0;
                        border-left: 4px solid #28a745;
                    }
                    .detail-row {
                        margin-bottom: 10px;
                    }
                    .detail-label {
                        font-weight: bold;
                        color: #495057;
                    }
                    .detail-value {
                        color: #007bff;
                    }
                    .grade {
                        font-size: 18px;
                        font-weight: bold;
                        color: #28a745;
                    }
                    .download-section {
                        text-align: center;
                        margin: 30px 0;
                        padding: 20px;
                        background: #e8f5e8;
                        border-radius: 8px;
                    }
                    .download-btn {
                        display: inline-block;
                        background: #28a745;
                        color: white;
                        padding: 15px 30px;
                        text-decoration: none;
                        border-radius: 8px;
                        font-weight: bold;
                        font-size: 16px;
                        box-shadow: 0 4px 15px rgba(40,167,69,0.3);
                        transition: all 0.3s ease;
                    }
                    .download-btn:hover {
                        background: #218838;
                        transform: translateY(-2px);
                        box-shadow: 0 6px 20px rgba(40,167,69,0.4);
                    }
                    .note {
                        background: #fff3cd;
                        border: 1px solid #ffeaa7;
                        border-radius: 8px;
                        padding: 15px;
                        margin: 20px 0;
                        color: #856404;
                    }
                    .footer {
                        text-align: center;
                        margin-top: 30px;
                        padding-top: 20px;
                        border-top: 1px solid #dee2e6;
                        color: #6c757d;
                        font-size: 14px;
                    }
                    .signature {
                        margin-top: 20px;
                        text-align: center;
                    }
                    .signature strong {
                        color: #495057;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <div class="logo">EMSI MyLearning</div>
                        <div class="subtitle">École Marocaine des Sciences de l'Ingénieur</div>
                    </div>

                    <div class="congratulations">
                        <h2>🎉 Félicitations !</h2>
                        <div class="student-name">%s</div>
                    </div>

                    <div class="certificate-details">
                        <h3 style="color: #495057; margin-bottom: 20px; text-align: center;">Certificat de Réussite</h3>
                        
                        <div class="detail-row">
                            <span class="detail-label">Cours :</span>
                            <span class="detail-value">%s</span>
                        </div>
                        
                        <div class="detail-row">
                            <span class="detail-label">Note générale :</span>
                            <span class="grade">%.2f/20</span>
                        </div>
                        
                        <div class="detail-row">
                            <span class="detail-label">Date de validation :</span>
                            <span class="detail-value">%s</span>
                        </div>
                    </div>

                    <div class="download-section">
                        <p style="margin-bottom: 20px; font-weight: bold;">Votre certificat est disponible en pièce jointe</p>
                        <a href="%s" class="download-btn" target="_blank">
                            📄 Télécharger le Certificat
                        </a>
                    </div>

                    <div class="note">
                        <strong>💡 Note importante :</strong><br>
                        Ce certificat atteste de votre réussite et de votre engagement dans l'apprentissage. 
                        Continuez sur cette voie ! 🚀
                    </div>

                    <div class="footer">
                        <p>Ce certificat est généré automatiquement par le système EMSI MyLearning.</p>
                        <p>Numéro de certificat : CERT-%d</p>
                    </div>

                    <div class="signature">
                        <p>Cordialement,<br>
                        <strong>%s</strong><br>
                        Enseignant EMSI</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                certificat.getNomEtudiant().trim(),
                certificat.getNomCours(),
                certificat.getNoteGenerale(),
                certificat.getDateValidation().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")),
                certificat.getLienFichier(),
                certificat.getId(),
                certificat.getNomEnseignant().trim()
            );
    }

    public void envoyerEmailTest(String destinataire, String sujet, String contenu) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(contenu);
            message.setFrom("emsimylearning@gmail.com");
            
            emailSender.send(message);
            System.out.println("✅ Email de test envoyé avec succès à " + destinataire);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'envoi de l'email de test: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 