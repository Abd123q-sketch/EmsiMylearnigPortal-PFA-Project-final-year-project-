package ma.bankatiii.emsimylearning.controller;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
    @MessageMapping("/video")
    public class VideoSignalingController {

        private final Map<String, Set<Integer>> sessions = new ConcurrentHashMap<>();

        private final SimpMessagingTemplate messagingTemplate;

        public VideoSignalingController(SimpMessagingTemplate messagingTemplate) {
            this.messagingTemplate = messagingTemplate;
        }

        @MessageMapping("/create-session")
        public void createSession(@Payload Map<String, Object> payload, Principal principal) {
            Integer userId = (Integer) payload.get("userId");
            Boolean isTeacher = (Boolean) payload.get("isTeacher");

            String sessionId = UUID.randomUUID().toString();
            Set<Integer> participants = ConcurrentHashMap.newKeySet();
            participants.add(userId);
            sessions.put(sessionId, participants);

            // Envoyer confirmation au créateur en privé
            messagingTemplate.convertAndSendToUser(userId.toString(), "/queue/video", Map.of(
                    "type", "SESSION_CREATED",
                    "sessionId", sessionId
            ));
        }

        @MessageMapping("/message")
        public void handleMessage(@Payload Map<String, Object> message, Principal principal) {
            String sessionId = (String) message.get("sessionId");
            Integer fromUserId = (Integer) message.get("fromUserId");
            Integer toUserId = (Integer) message.get("toUserId");

            if (!sessions.containsKey(sessionId)) {
                System.out.println("Session inconnue : " + sessionId);
                return;
            }

            Set<Integer> participants = sessions.get(sessionId);

            // S'il s'agit d'un message broadcast (ex: participant joined/left)
            if (toUserId == null) {
                // Envoyer à tous dans la session
                messagingTemplate.convertAndSend("/topic/video/" + sessionId, message);
                return;
            }

            // Sinon message ciblé vers un participant spécifique
            if (participants.contains(toUserId)) {
                messagingTemplate.convertAndSendToUser(toUserId.toString(), "/queue/video", message);
            }
        }

        // Ici, tu peux aussi ajouter des méthodes pour gérer l’arrivée ou départ des participants (avec /join-session, etc.)
    }

