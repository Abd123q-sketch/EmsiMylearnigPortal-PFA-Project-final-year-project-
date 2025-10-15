package ma.bankatiii.emsimylearning.controller;
import ma.bankatiii.emsimylearning.model.*;
import ma.bankatiii.emsimylearning.repository.MessageRepository;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import ma.bankatiii.emsimylearning.repository.EnseignantRepo;
import ma.bankatiii.emsimylearning.repository.GroupeRepo;
import ma.bankatiii.emsimylearning.service.MessageService;
import ma.bankatiii.emsimylearning.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
@Controller
@RequestMapping("/test")
public class TestController {
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private EtudiantRepo etudiantRepo;
    
    @Autowired
    private EnseignantRepo enseignantRepo;
    
    @Autowired
    private GroupeRepo groupeRepo;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/messages/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getMessageCount() {
        Map<String, Object> response = new HashMap<>();
        try {
            long count = messageRepository.count();
            response.put("totalMessages", count);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/messages/all")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAllMessages() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Message> messages = messageRepository.findAll();
            response.put("messages", messages);
            response.put("count", messages.size());
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/messages/inbox")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testInbox(@RequestParam String userType, @RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Message> inbox = messageService.getInbox(userType, userId);
            response.put("inbox", inbox);
            response.put("count", inbox.size());
            response.put("userType", userType);
            response.put("userId", userId);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/messages/sent")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testSent(@RequestParam String userType, @RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Message> sent = messageService.getSent(userType, userId);
            response.put("sent", sent);
            response.put("count", sent.size());
            response.put("userType", userType);
            response.put("userId", userId);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/messages/create-test")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createTestMessage() {
        Map<String, Object> response = new HashMap<>();
        try {
            Message testMessage = new Message();
            testMessage.setSenderType("Admin");
            testMessage.setSenderId(1L);
            testMessage.setReceiverType("Etudiant");
            testMessage.setReceiverId(1L);
            testMessage.setSubject("Message de test");
            testMessage.setContent("Ceci est un message de test pour diagnostiquer les problèmes.");
            
            Message saved = messageService.sendMessage(testMessage);
            response.put("message", saved);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/debug/iir16")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> debugIIR16() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. Vérifier le groupe IIR16
            Optional<Groupe> groupeIIR16 = groupeRepo.findByGroupeContainingIgnoreCase("IIR16").stream()
                    .filter(g -> g.getGroupe().equals("IIR16"))
                    .findFirst();
            
            if (groupeIIR16.isPresent()) {
                Groupe groupe = groupeIIR16.get();
                result.put("groupe_IIR16", Map.of(
                    "id", groupe.getId(),
                    "nom", groupe.getGroupe(),
                    "enseignants_count", groupe.getEnseignants().size()
                ));
                
                // 2. Vérifier les enseignants du groupe
                List<Enseignant> enseignants = groupe.getEnseignants();
                result.put("enseignants_IIR16", enseignants.stream()
                    .map(e -> Map.of(
                        "id", e.getId(),
                        "nom", e.getNom(),
                        "prenom", e.getPrenom()
                    ))
                    .toList());
                
                // 3. Vérifier les étudiants du groupe
                List<Etudiant> etudiants = groupe.getEtudiants();
                result.put("etudiants_IIR16", etudiants.stream()
                    .map(e -> Map.of(
                        "id", e.getId(),
                        "nom", e.getNom(),
                        "prenom", e.getPrenom(),
                        "email", e.getEmail()
                    ))
                    .toList());
                
                // 4. Test de la méthode repository
                List<Enseignant> enseignantsRepo = groupeRepo.findEnseignantsByGroupeId(groupe.getId());
                result.put("enseignants_repository", enseignantsRepo.stream()
                    .map(e -> Map.of(
                        "id", e.getId(),
                        "nom", e.getNom(),
                        "prenom", e.getPrenom()
                    ))
                    .toList());
                
            } else {
                result.put("error", "Groupe IIR16 non trouvé");
            }
            
            // 5. Statistiques générales
            result.put("total_groupes", groupeRepo.count());
            result.put("total_enseignants", enseignantRepo.count());
            result.put("total_etudiants", etudiantRepo.count());
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
            e.printStackTrace();
        }
        
        return ResponseEntity.ok(result);
    }
    @GetMapping("/debug/etudiant/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> debugEtudiant(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<Etudiant> etudiantOpt = etudiantRepo.findById(id);
            if (etudiantOpt.isPresent()) {
                Etudiant etudiant = etudiantOpt.get();
                
                result.put("etudiant", Map.of(
                    "id", etudiant.getId(),
                    "nom", etudiant.getNom(),
                    "prenom", etudiant.getPrenom(),
                    "email", etudiant.getEmail()
                ));
                
                if (etudiant.getGroupe() != null) {
                    Groupe groupe = etudiant.getGroupe();
                    result.put("groupe", Map.of(
                        "id", groupe.getId(),
                        "nom", groupe.getGroupe(),
                        "enseignants_count", groupe.getEnseignants().size()
                    ));
                    
                    List<Enseignant> enseignants = groupe.getEnseignants();
                    result.put("enseignants", enseignants.stream()
                        .map(e -> Map.of(
                            "id", e.getId(),
                            "nom", e.getNom(),
                            "prenom", e.getPrenom()
                        ))
                        .toList());
                } else {
                    result.put("groupe", null);
                    result.put("enseignants", List.of());
                }
                
            } else {
                result.put("error", "Étudiant non trouvé");
            }
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
            e.printStackTrace();
        }
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/test-messaging")
    public String testMessagingPage() {
        return "test-messaging";
    }

    @GetMapping("/test-messaging-api")
    public String testMessagingApiPage() {
        return "test-messaging-api";
    }

    @GetMapping("/test-double-send")
    public String testDoubleSendPage() {
        return "test-double-send";
    }

    @GetMapping("/test-enseignants-groupe")
    public String testEnseignantsGroupePage() {
        return "test-enseignants-groupe";
    }
    
    @GetMapping("/test-iir16-group")
    public String testIIR16GroupPage() {
        return "test-iir16-group";
    }

    @PostMapping("/debug/insert-iir16")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> insertIIR16Data() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. Vérifier si le groupe IIR16 existe déjà
            Optional<Groupe> existingGroupe = groupeRepo.findByGroupeContainingIgnoreCase("IIR16").stream()
                    .filter(g -> g.getGroupe().equals("IIR16"))
                    .findFirst();
            
            if (existingGroupe.isPresent()) {
                result.put("message", "Groupe IIR16 existe déjà");
                result.put("groupe_id", existingGroupe.get().getId());
                return ResponseEntity.ok(result);
            }
            
            // 2. Créer le groupe IIR16
            Groupe groupeIIR16 = new Groupe();
            groupeIIR16.setGroupe("IIR16");
            // Note: administration_id sera défini automatiquement ou via une relation
            
            Groupe savedGroupe = groupeRepo.save(groupeIIR16);
            result.put("groupe_created", Map.of(
                "id", savedGroupe.getId(),
                "nom", savedGroupe.getGroupe()
            ));
            
            // 3. Créer les enseignants
            List<Enseignant> enseignants = new ArrayList<>();
            
            Enseignant enseignant1 = new Enseignant();
            enseignant1.setNom("Dupont");
            enseignant1.setPrenom("Pierre");
            enseignant1.setTel(611111111);
            enseignant1.setProfession("Professeur");
            enseignant1.setEmail("pierre.dupont@email.com");
            enseignant1.setPassword("$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG");
            enseignant1.setRole(Role.ENSEIGNANT);
            enseignants.add(enseignant1);
            
            Enseignant enseignant2 = new Enseignant();
            enseignant2.setNom("Martin");
            enseignant2.setPrenom("Sophie");
            enseignant2.setTel(622222222);
            enseignant2.setProfession("Professeur");
            enseignant2.setEmail("sophie.martin@email.com");
            enseignant2.setPassword("$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG");
            enseignant2.setRole(Role.ENSEIGNANT);
            enseignants.add(enseignant2);
            
            Enseignant enseignant3 = new Enseignant();
            enseignant3.setNom("Bernard");
            enseignant3.setPrenom("Marie");
            enseignant3.setTel(633333333);
            enseignant3.setProfession("Professeur");
            enseignant3.setEmail("marie.bernard@email.com");
            enseignant3.setPassword("$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG");
            enseignant3.setRole(Role.ENSEIGNANT);
            enseignants.add(enseignant3);
            
            // Sauvegarder les enseignants
            List<Enseignant> savedEnseignants = enseignantRepo.saveAll(enseignants);
            result.put("enseignants_created", savedEnseignants.stream()
                .map(e -> Map.of(
                    "id", e.getId(),
                    "nom", e.getNom(),
                    "prenom", e.getPrenom()
                ))
                .toList());
            
            // 4. Associer les enseignants au groupe
            savedGroupe.setEnseignants(savedEnseignants);
            groupeRepo.save(savedGroupe);
            
            // 5. Créer les étudiants
            List<Etudiant> etudiants = new ArrayList<>();
            
            Etudiant etudiant1 = new Etudiant();
            etudiant1.setNom("Dubois");
            etudiant1.setPrenom("Thomas");
            etudiant1.setMatricule("E006");
            etudiant1.setEmail("thomas.dubois@email.com");
            etudiant1.setPassword("$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG");
            etudiant1.setRole(Role.ETUDIANT);
            etudiant1.setTelephone(666666666);
            etudiant1.setGroupe(savedGroupe);
            etudiants.add(etudiant1);
            
            Etudiant etudiant2 = new Etudiant();
            etudiant2.setNom("Leroy");
            etudiant2.setPrenom("Emma");
            etudiant2.setMatricule("E007");
            etudiant2.setEmail("emma.leroy@email.com");
            etudiant2.setPassword("$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG");
            etudiant2.setRole(Role.ETUDIANT);
            etudiant2.setTelephone(677777777);
            etudiant2.setGroupe(savedGroupe);
            etudiants.add(etudiant2);
            
            Etudiant etudiant3 = new Etudiant();
            etudiant3.setNom("Moreau");
            etudiant3.setPrenom("Lucas");
            etudiant3.setMatricule("E008");
            etudiant3.setEmail("lucas.moreau@email.com");
            etudiant3.setPassword("$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG");
            etudiant3.setRole(Role.ETUDIANT);
            etudiant3.setTelephone(688888888);
            etudiant3.setGroupe(savedGroupe);
            etudiants.add(etudiant3);
            
            // Sauvegarder les étudiants
            List<Etudiant> savedEtudiants = etudiantRepo.saveAll(etudiants);
            result.put("etudiants_created", savedEtudiants.stream()
                .map(e -> Map.of(
                    "id", e.getId(),
                    "nom", e.getNom(),
                    "prenom", e.getPrenom(),
                    "email", e.getEmail()
                ))
                .toList());
            
            result.put("status", "success");
            result.put("message", "Données du groupe IIR16 créées avec succès");
            
        } catch (Exception e) {
            result.put("status", "error");
            result.put("error", e.getMessage());
            e.printStackTrace();
        }
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/delete-courses-except-java")
    @ResponseBody
    public String deleteCoursesExceptJava() {
        try {
            // First, let's see what courses exist
            List<Map<String, Object>> existingCourses = jdbcTemplate.queryForList("SELECT id, titre, description FROM cours");
            
            String result = "Courses before deletion:\n";
            for (Map<String, Object> course : existingCourses) {
                result += "ID: " + course.get("id") + ", Title: " + course.get("titre") + "\n";
            }
            
            // Delete all courses except "programmation java"
            int deletedCount = jdbcTemplate.update("DELETE FROM cours WHERE titre != ?", "programmation java");
            
            // Check what courses remain
            List<Map<String, Object>> remainingCourses = jdbcTemplate.queryForList("SELECT id, titre, description FROM cours");
            
            result += "\nDeleted " + deletedCount + " courses.\n";
            result += "\nRemaining courses:\n";
            for (Map<String, Object> course : remainingCourses) {
                result += "ID: " + course.get("id") + ", Title: " + course.get("titre") + "\n";
            }
            
            return result;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @GetMapping("/test-course-navigation")
    public String testCourseNavigation() {
        return "test-course-navigation";
    }

    @GetMapping("/test-certificat-message")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testCertificatMessage() {
        Map<String, Object> response = new HashMap<>();
        try {
            // Chercher un message de certificat dans la base de données
            List<Message> allMessages = messageRepository.findAll();
            
            // Chercher un message qui contient "certificat" dans le sujet ou le contenu
            Message certificatMessage = allMessages.stream()
                .filter(msg -> (msg.getSubject() != null && msg.getSubject().toLowerCase().contains("certificat")) ||
                              (msg.getContent() != null && msg.getContent().toLowerCase().contains("certificat")))
                .findFirst()
                .orElse(null);
            
            if (certificatMessage != null) {
                response.put("message", certificatMessage);
                response.put("found", true);
                response.put("subject", certificatMessage.getSubject());
                response.put("contentLength", certificatMessage.getContent().length());
                response.put("contentPreview", certificatMessage.getContent().substring(0, Math.min(200, certificatMessage.getContent().length())));
                response.put("hasHtml", certificatMessage.getContent().contains("<") && certificatMessage.getContent().contains(">"));
                response.put("hasFontAwesome", certificatMessage.getContent().contains("fas fa-"));
                response.put("hasDownloadLink", certificatMessage.getContent().contains("href="));
                response.put("status", "success");
            } else {
                response.put("found", false);
                response.put("totalMessages", allMessages.size());
                response.put("message", "Aucun message de certificat trouvé");
                response.put("status", "success");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/test-create-certificat-message")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testCreateCertificatMessage() {
        Map<String, Object> response = new HashMap<>();
        try {
            // Créer un message de test avec du HTML de certificat
            Message testMessage = new Message();
            testMessage.setSenderType("Enseignant");
            testMessage.setSenderId(1L);
            testMessage.setReceiverType("Etudiant");
            testMessage.setReceiverId(1L);
            testMessage.setSubject("🎓 Félicitations ! Votre certificat est prêt");
            
            // Contenu HTML de test (similaire à celui généré par CertificatService)
            String testContent = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; background: #f8f9fa; border-radius: 10px;">
                    <div style="text-align: center; margin-bottom: 30px;">
                        <h2 style="color: #28a745; margin-bottom: 10px;">🎉 Félicitations !</h2>
                        <p style="font-size: 18px; color: #333; margin-bottom: 5px;"><strong>Etudiant Test</strong></p>
                    </div>
                    
                    <div style="background: white; padding: 25px; border-radius: 8px; margin-bottom: 25px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
                        <h3 style="color: #495057; margin-bottom: 20px; text-align: center;">Certificat de Réussite</h3>
                        
                        <div style="margin-bottom: 20px;">
                            <p style="margin-bottom: 10px;"><strong>Cours :</strong> <span style="color: #007bff;">Cours de Test</span></p>
                            <p style="margin-bottom: 10px;"><strong>Note générale :</strong> <span style="color: #28a745; font-size: 18px; font-weight: bold;">18.50/20</span></p>
                            <p style="margin-bottom: 10px;"><strong>Date de validation :</strong> 25/01/2025 à 15:30</p>
                        </div>
                        
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="/uploads/certificats/test_certificat.pdf" target="_blank" style="display: inline-block; background: #28a745; color: white; padding: 15px 30px; text-decoration: none; border-radius: 8px; font-weight: bold; font-size: 16px; box-shadow: 0 4px 15px rgba(40,167,69,0.3); transition: all 0.3s ease;">
                                <i class="fas fa-download" style="margin-right: 8px;"></i>
                                📄 Télécharger le Certificat
                            </a>
                        </div>
                    </div>
                    
                    <div style="background: #e8f5e8; padding: 20px; border-radius: 8px; border-left: 4px solid #28a745;">
                        <p style="margin: 0; color: #155724; font-style: italic;">
                            <strong>💡 Note :</strong> Ce certificat atteste de votre réussite et de votre engagement dans l'apprentissage.
                            Continuez sur cette voie ! 🚀
                        </p>
                    </div>
                    
                    <div style="margin-top: 25px; padding-top: 20px; border-top: 1px solid #dee2e6; text-align: center;">
                        <p style="margin: 0; color: #6c757d; font-size: 14px;">
                            Cordialement,<br>
                            <strong>Enseignant Test</strong>
                        </p>
                    </div>
                </div>
                """;
            
            testMessage.setContent(testContent);
            
            Message saved = messageService.sendMessage(testMessage);
            response.put("message", saved);
            response.put("contentLength", saved.getContent().length());
            response.put("contentPreview", saved.getContent().substring(0, Math.min(200, saved.getContent().length())));
            response.put("hasHtml", saved.getContent().contains("<") && saved.getContent().contains(">"));
            response.put("hasFontAwesome", saved.getContent().contains("fas fa-"));
            response.put("hasDownloadLink", saved.getContent().contains("href="));
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/test-html-rendering")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testHtmlRendering() {
        Map<String, Object> response = new HashMap<>();
        try {
            // Créer un message de test avec du contenu HTML
            Message testMessage = new Message();
            testMessage.setId(999L);
            testMessage.setSenderType("Enseignant");
            testMessage.setSenderId(1L);
            testMessage.setReceiverType("Etudiant");
            testMessage.setReceiverId(1L);
            testMessage.setSubject("Test Rendu HTML");
            testMessage.setTimestamp(LocalDateTime.now());
            testMessage.setIsRead(false);
            testMessage.setDeletedBySender(false);
            testMessage.setDeletedByReceiver(false);
            
            // Contenu HTML de test (similaire à un certificat)
            String testContent = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; background: #f8f9fa; border-radius: 10px;">
                    <div style="text-align: center; margin-bottom: 30px;">
                        <h2 style="color: #28a745; margin-bottom: 10px;">🎉 Félicitations !</h2>
                        <p style="font-size: 18px; color: #333; margin-bottom: 5px;"><strong>Test Student</strong></p>
                    </div>
                    
                    <div style="background: white; padding: 25px; border-radius: 8px; margin-bottom: 25px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
                        <h3 style="color: #495057; margin-bottom: 20px; text-align: center;">Certificat de Réussite</h3>
                        
                        <div style="margin-bottom: 20px;">
                            <p style="margin-bottom: 10px;"><strong>Cours :</strong> <span style="color: #007bff;">Test Course</span></p>
                            <p style="margin-bottom: 10px;"><strong>Note générale :</strong> <span style="color: #28a745; font-size: 18px; font-weight: bold;">18.5/20</span></p>
                            <p style="margin-bottom: 10px;"><strong>Date de validation :</strong> 15/01/2025 à 14:30</p>
                        </div>
                        
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="/uploads/certificats/test.pdf" target="_blank" style="display: inline-block; background: #28a745; color: white; padding: 15px 30px; text-decoration: none; border-radius: 8px; font-weight: bold; font-size: 16px; box-shadow: 0 4px 15px rgba(40,167,69,0.3); transition: all 0.3s ease;">
                                <i class="fas fa-download" style="margin-right: 8px;"></i>
                                📄 Télécharger le Certificat
                            </a>
                        </div>
                    </div>
                    
                    <div style="background: #e8f5e8; padding: 20px; border-radius: 8px; border-left: 4px solid #28a745;">
                        <p style="margin: 0; color: #155724; font-style: italic;">
                            <strong>💡 Note :</strong> Ce certificat atteste de votre réussite et de votre engagement dans l'apprentissage. 
                            Continuez sur cette voie ! 🚀
                        </p>
                    </div>
                    
                    <div style="margin-top: 25px; padding-top: 20px; border-top: 1px solid #dee2e6; text-align: center;">
                        <p style="margin: 0; color: #6c757d; font-size: 14px;">
                            Cordialement,<br>
                            <strong>Test Teacher</strong>
                        </p>
                    </div>
                </div>
                """;
            
            testMessage.setContent(testContent);
            
            response.put("message", testMessage);
            response.put("contentLength", testContent.length());
            response.put("contentPreview", testContent.substring(0, Math.min(200, testContent.length())));
            response.put("hasHtml", testContent.contains("<") && testContent.contains(">"));
            response.put("hasFontAwesome", testContent.contains("fas fa-"));
            response.put("hasDownloadLink", testContent.contains("href="));
            response.put("htmlElements", Map.of(
                "div", (testContent.split("<div").length - 1),
                "p", (testContent.split("<p").length - 1),
                "a", (testContent.split("<a").length - 1),
                "i", (testContent.split("<i").length - 1),
                "span", (testContent.split("<span").length - 1)
            ));
            response.put("status", "success");
            response.put("message", "Message de test HTML créé avec succès");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la création du message de test: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/test-email")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testEmail(@RequestParam(required = false) String email) {
        Map<String, Object> response = new HashMap<>();
        try {
            String testEmail = email != null ? email : "test@example.com";
            
            // Test d'envoi d'email simple
            emailService.envoyerEmailTest(testEmail, "Test Email EMSI MyLearning", 
                "Ceci est un test d'envoi d'email depuis EMSI MyLearning.\n\n" +
                "Si vous recevez cet email, la configuration email fonctionne correctement !\n\n" +
                "Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")));
            
            response.put("status", "success");
            response.put("message", "Email de test envoyé avec succès à " + testEmail);
            response.put("timestamp", LocalDateTime.now().toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de l'envoi de l'email de test: " + e.getMessage());
            response.put("timestamp", LocalDateTime.now().toString());
            return ResponseEntity.internalServerError().body(response);
        }
    }
} 