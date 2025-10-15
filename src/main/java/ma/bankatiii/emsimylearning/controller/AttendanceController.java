package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Enseignant;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Groupe;
import ma.bankatiii.emsimylearning.model.Message;
import ma.bankatiii.emsimylearning.repository.EtudiantRepo;
import ma.bankatiii.emsimylearning.repository.GroupeRepo;
import ma.bankatiii.emsimylearning.repository.EnseignantRepo;
import ma.bankatiii.emsimylearning.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {
    @Autowired
    private GroupeRepo groupeRepo;
    @Autowired
    private EnseignantRepo enseignantRepo;
    @Autowired
    private EtudiantRepo etudiantRepo;
    @Autowired
    private MessageService messageService;

    @Value("${attendance.pdf.upload-dir:uploads/attachments/evaluations}")
    private String uploadDir;


    @GetMapping("/groups/{enseignantId}")
    public List<Groupe> getGroupsForEnseignant(@PathVariable Long enseignantId) {
        Enseignant enseignant = enseignantRepo.findById(enseignantId).orElse(null);
        if (enseignant == null) return List.of();
        return groupeRepo.findByEnseignantsContaining(enseignant);
    }


    @GetMapping("/students/{groupeId}")
    public List<Etudiant> getStudentsForGroup(@PathVariable Long groupeId) {
        return etudiantRepo.findByGroupe_Id(groupeId);
    }


    @PostMapping("/submit")
    public ResponseEntity<?> submitAttendance(
            @RequestParam Long enseignantId,
            @RequestParam Long groupeId,
            @RequestBody Map<Long, Boolean> attendanceMap // etudiantId -> present/absent
    ) throws IOException {

        Groupe groupe = groupeRepo.findById(groupeId).orElse(null);
        if (groupe == null) return ResponseEntity.badRequest().body("Groupe not found");
        List<Etudiant> students = etudiantRepo.findByGroupe_Id(groupeId);

        String pdfPath = AttendancePdfUtil.generateAttendancePdf(groupe, students, attendanceMap, uploadDir);

        StringBuilder html = new StringBuilder();
        html.append("<h4>Feuille d'appel - ").append(groupe.getGroupe()).append(" - ")
            .append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("</h4>");
        html.append("<table border='1' cellpadding='4' style='border-collapse:collapse;'><tr><th>#</th><th>Prénom</th><th>Nom</th><th>Statut</th></tr>");
        int i = 1;
        for (Etudiant etu : students) {
            boolean present = attendanceMap != null && attendanceMap.getOrDefault(etu.getId(), false);
            html.append("<tr><td>").append(i++).append("</td><td>")
                .append(etu.getPrenom()).append("</td><td>")
                .append(etu.getNom()).append("</td><td>")
                .append(present ? "Présent" : "Absent").append("</td></tr>");
        }
        html.append("</table>");


        Message message = new Message();
        message.setSenderType("Enseignant");
        message.setSenderId(enseignantId);
        message.setReceiverType("Admin");
        message.setReceiverId(1L); // TODO: Replace with actual admin ID logic
        message.setSubject("Feuille d'appel - " + groupe.getGroupe() + " - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        message.setContent(html.toString());
        messageService.sendMessageWithAttachment(message, pdfPath);
        return ResponseEntity.ok("Attendance submitted and PDF sent to admin.");
    }
} 