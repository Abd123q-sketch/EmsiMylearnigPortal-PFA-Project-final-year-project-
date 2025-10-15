package ma.bankatiii.emsimylearning.controller;

import ma.bankatiii.emsimylearning.model.Message;
import ma.bankatiii.emsimylearning.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.io.File;

@RestController
@RequestMapping("/messages")
public class MessageController {
    
    @Autowired
    private MessageService messageService;

    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody Message message) {
        try {
            Message sent = messageService.sendMessage(message);
            return ResponseEntity.ok(sent);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Erreur lors de l'envoi du message: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/inbox")
    public ResponseEntity<List<Message>> getInbox(@RequestParam String userType, @RequestParam Long userId) {
        return ResponseEntity.ok(messageService.getInbox(userType, userId));
    }

    @GetMapping("/sent")
    public ResponseEntity<List<Message>> getSent(@RequestParam String userType, @RequestParam Long userId) {
        return ResponseEntity.ok(messageService.getSent(userType, userId));
    }

    @GetMapping("/{messageId}")
    public ResponseEntity<Message> readMessage(@PathVariable Long messageId, @RequestParam String userType, @RequestParam Long userId) {
        Optional<Message> message = messageService.readMessage(messageId, userType, userId);
        return message.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId, @RequestParam String deletedBy, @RequestParam String userType, @RequestParam Long userId) {
        messageService.deleteMessage(messageId, deletedBy, userType, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Message>> searchMessages(@RequestParam String userType, @RequestParam Long userId, @RequestParam String query, @RequestParam(defaultValue = "inbox") String boxType) {
        return ResponseEntity.ok(messageService.searchMessages(userType, userId, query, boxType));
    }

    // Endpoint for admin to download message attachment (PDF)
    @GetMapping("/attachment/{messageId}")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long messageId, @RequestParam String userType, @RequestParam Long userId) {
        // Only allow if userType is Admin
        if (!"Admin".equals(userType)) {
            return ResponseEntity.status(403).build();
        }
        Optional<Message> optMsg = messageService.readMessage(messageId, userType, userId);
        if (optMsg.isEmpty() || optMsg.get().getAttachmentPath() == null) {
            return ResponseEntity.notFound().build();
        }
        File file = new File(optMsg.get().getAttachmentPath());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName())
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }
} 