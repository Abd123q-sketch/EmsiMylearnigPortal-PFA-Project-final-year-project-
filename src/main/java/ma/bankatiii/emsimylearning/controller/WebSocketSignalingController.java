package ma.bankatiii.emsimylearning.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.context.event.EventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Autowired;

@Controller
public class WebSocketSignalingController {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketSignalingController.class);
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    // Map to store active sessions and their participants
    // sessionId -> Map<userId, userDetails>
    private final Map<String, Map<String, Map<String, Object>>> activeSessions = new ConcurrentHashMap<>();

    @MessageMapping("/video-session/join")
    public void handleJoin(Map<String, Object> joinMessage) {
        String sessionId = String.valueOf(joinMessage.get("sessionId"));
        String userId = String.valueOf(joinMessage.get("userId"));
        String userName = String.valueOf(joinMessage.get("userName"));
        String role = String.valueOf(joinMessage.get("role"));
        Boolean micActive = (Boolean) joinMessage.get("micActive");
        Boolean videoActive = (Boolean) joinMessage.get("videoActive");

        logger.info("=== DEBUG: handleJoin ===");
        logger.info("User joining session - SessionId: {}, UserId: {}, UserName: {}, Role: {}", 
            sessionId, userId, userName, role);
        logger.info("Join message payload: {}", joinMessage);

        // Get or create session participants map
        Map<String, Map<String, Object>> sessionParticipants = activeSessions.computeIfAbsent(
            sessionId, k -> new ConcurrentHashMap<>());

        // Add user to session participants
        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("id", userId);
        userDetails.put("name", userName);
        userDetails.put("role", role);
        userDetails.put("mic", micActive);
        userDetails.put("video", videoActive);
        sessionParticipants.put(userId, userDetails);

        logger.info("Current session participants after join: {}", sessionParticipants.keySet());

        // Notify all participants about the new user
        Map<String, Object> joinSignal = new HashMap<>();
        joinSignal.put("type", "join");
        joinSignal.put("sessionId", sessionId);
        joinSignal.put("from", userId);
        joinSignal.put("data", userDetails);

        logger.info("Notifying all participants about new user - SessionId: {}, UserId: {}", sessionId, userId);
        logger.info("Join signal payload: {}", joinSignal);
        
        // Send join signal to all participants
        sessionParticipants.forEach((participantId, participantDetails) -> {
            if (!participantId.equals(userId)) {
                String destination = "/user/" + participantId + "/topic/video-session/" + sessionId;
                logger.info("Sending join signal to participant - ParticipantId: {}, Destination: {}", 
                    participantId, destination);
                messagingTemplate.convertAndSendToUser(participantId, "/topic/video-session/" + sessionId, joinSignal);
            }
        });

        // Send complete participant list to all participants including the new one
        List<Map<String, Object>> participantList = new ArrayList<>(sessionParticipants.values());
        logger.info("Sending complete participant list to all participants - Count: {}", participantList.size());
        logger.info("Participant list content: {}", participantList);
        
        // Send to all participants using public topic
        try {
            messagingTemplate.convertAndSend(
                "/topic/video-session/participants/" + sessionId,
                participantList
            );
            logger.info("Successfully sent participant list to all participants");
        } catch (Exception e) {
            logger.error("Error sending participant list: {}", e.getMessage());
        }
    }

    @MessageMapping("/video-session/leave")
    public void leaveSession(Map<String, Object> message) {
        String sessionId = String.valueOf(message.get("sessionId"));
        String userId = String.valueOf(message.get("userId"));

        logger.info("User leaving session - SessionId: {}, UserId: {}", sessionId, userId);

        Map<String, Map<String, Object>> sessionParticipants = activeSessions.get(sessionId);
        if (sessionParticipants != null) {
            // Remove user from session
            sessionParticipants.remove(userId);

            // Notify remaining participants
            Map<String, Object> leaveSignal = new HashMap<>();
            leaveSignal.put("type", "user-disconnected");
            leaveSignal.put("sessionId", sessionId);
            leaveSignal.put("fromUserId", userId);

            sessionParticipants.forEach((participantId, participantDetails) -> {
                messagingTemplate.convertAndSendToUser(participantId, "/topic/video-session/" + sessionId, leaveSignal);
            });

            // Update participant list for remaining participants
            broadcastParticipantList(sessionId);

            // Clean up empty sessions
            if (sessionParticipants.isEmpty()) {
                activeSessions.remove(sessionId);
                logger.info("Removed empty session - SessionId: {}", sessionId);
            }
        }
    }

    @MessageMapping("/video-session/signal")
    public void handleSignal(Map<String, Object> signal) {
        String type = String.valueOf(signal.get("type"));
        String to = String.valueOf(signal.get("to"));
        String from = String.valueOf(signal.get("from"));
        String sessionId = String.valueOf(signal.get("sessionId"));
        
        logger.info("=== DEBUG: handleSignal ===");
        logger.info("Received signal - Type: {}, SessionId: {}, From: {}, To: {}", 
            type, sessionId, from, to);
        logger.info("Signal payload: {}", signal);

        // Verify that both users are in the same session
        Map<String, Map<String, Object>> sessionParticipants = activeSessions.get(sessionId);
        if (sessionParticipants == null || 
            !sessionParticipants.containsKey(from) || 
            !sessionParticipants.containsKey(to)) {
            logger.error("Invalid signal: Users not in same session - SessionId: {}, From: {}, To: {}", 
                sessionId, from, to);
            return;
        }

        // Add from to the signal for consistency
        signal.put("from", from);
        
        String destination = "/user/" + to + "/topic/video-session/" + sessionId;
        logger.info("Forwarding signal to destination: {}", destination);
        logger.info("Signal being forwarded: {}", signal);
        
        messagingTemplate.convertAndSendToUser(to, "/topic/video-session/" + sessionId, signal);
        logger.info("Signal forwarded successfully");
    }

    @MessageMapping("/video-session/chat")
    public void sendChat(@DestinationVariable String sessionId, Map<String, Object> message) {
        messagingTemplate.convertAndSend("/topic/video-session/chat/" + sessionId, message);
    }

    @MessageMapping("/video-session/mic-state")
    public void updateMicState(Map<String, Object> message) {
        String sessionId = (String) message.get("sessionId");
        String userId = (String) message.get("userId");
        Boolean micActive = (Boolean) message.get("micActive");

        Map<String, Map<String, Object>> sessionParticipants = activeSessions.get(sessionId);
        if (sessionParticipants != null && sessionParticipants.containsKey(userId)) {
            sessionParticipants.get(userId).put("mic", micActive);
            broadcastParticipantState(sessionId, userId, micActive, (Boolean) sessionParticipants.get(userId).get("video"));
        }
    }

    @MessageMapping("/video-session/video-state")
    public void updateVideoState(Map<String, Object> message) {
        String sessionId = (String) message.get("sessionId");
        String userId = (String) message.get("userId");
        Boolean videoActive = (Boolean) message.get("videoActive");

        Map<String, Map<String, Object>> sessionParticipants = activeSessions.get(sessionId);
        if (sessionParticipants != null && sessionParticipants.containsKey(userId)) {
            sessionParticipants.get(userId).put("video", videoActive);
            broadcastParticipantState(sessionId, userId, (Boolean) sessionParticipants.get(userId).get("mic"), videoActive);
        }
    }

    @MessageMapping("/video-session/request-participants")
    public void requestParticipants(Map<String, Object> message) {
        String sessionId = String.valueOf(message.get("sessionId"));
        String userId = String.valueOf(message.get("userId"));

        logger.info("=== DEBUG: requestParticipants ===");
        logger.info("User requesting participants list - SessionId: {}, UserId: {}", sessionId, userId);
        logger.info("Request message payload: {}", message);

        Map<String, Map<String, Object>> sessionParticipants = activeSessions.get(sessionId);
        logger.info("Active sessions: {}", activeSessions.keySet());
        logger.info("Session participants for {}: {}", sessionId, sessionParticipants != null ? sessionParticipants.keySet() : "null");
        
        if (sessionParticipants != null) {
            List<Map<String, Object>> participantList = new ArrayList<>(sessionParticipants.values());
            logger.info("Sending participants list to requesting user - Count: {}", participantList.size());
            logger.info("Participant list content: {}", participantList);
            
            try {
                messagingTemplate.convertAndSend(
                    "/topic/video-session/participants/" + sessionId,
                    participantList
                );
                logger.info("Successfully sent participants list to all participants");
            } catch (Exception e) {
                logger.error("Error sending participants list: {}", e.getMessage());
            }
        } else {
            logger.warn("No active session found for sessionId: {}", sessionId);
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());

        String sessionId = (String) headerAccessor.getSessionAttributes().get("sessionId");
        String userId = (String) headerAccessor.getSessionAttributes().get("userId");
        String userName = (String) headerAccessor.getSessionAttributes().get("userName");

        logger.info("User disconnecting - SessionId: {}, UserId: {}, UserName: {}", sessionId, userId, userName);

        if (sessionId != null && userId != null) {
            Map<String, Map<String, Object>> sessionParticipants = activeSessions.get(sessionId);
            if (sessionParticipants != null) {
                sessionParticipants.remove(userId);
                if (sessionParticipants.isEmpty()) {
                    logger.info("Removing empty session - SessionId: {}", sessionId);
                    activeSessions.remove(sessionId);
                } else {
                    Map<String, Object> disconnectSignal = new HashMap<>();
                    disconnectSignal.put("type", "user-disconnected");
                    disconnectSignal.put("fromUserId", userId);
                    disconnectSignal.put("fromUserName", userName);

                    logger.info("Notifying remaining participants about disconnection - SessionId: {}", sessionId);
                    sessionParticipants.forEach((participantId, participantDetails) -> {
                        logger.info("Sending disconnect signal to participant - ParticipantId: {}", participantId);
                        messagingTemplate.convertAndSendToUser(participantId, "/topic/video-session/" + sessionId, disconnectSignal);
                    });

                    broadcastParticipantList(sessionId);
                }
            }
        }
    }

    private void broadcastParticipantList(String sessionId) {
        Map<String, Map<String, Object>> participantsInSession = activeSessions.get(sessionId);
        if (participantsInSession == null) {
            logger.warn("No active session found for sessionId: {}", sessionId);
            return;
        }

        // Create a thread-safe copy of the participant list
        List<Map<String, Object>> participantList = new ArrayList<>(participantsInSession.values());
        logger.info("Broadcasting participant list - SessionId: {}, ParticipantCount: {}", 
            sessionId, participantList.size());
        
        try {
            messagingTemplate.convertAndSend(
                "/topic/video-session/participants/" + sessionId,
                participantList
            );
            logger.info("Successfully broadcasted participant list to all participants");
        } catch (Exception e) {
            logger.error("Error broadcasting participant list: {}", e.getMessage());
        }
    }

    private void broadcastParticipantState(String sessionId, String userId, Boolean micActive, Boolean videoActive) {
        Map<String, Object> stateUpdate = new HashMap<>();
        stateUpdate.put("userId", userId);
        stateUpdate.put("micActive", micActive);
        stateUpdate.put("videoActive", videoActive);
        messagingTemplate.convertAndSend("/topic/video-session/state/" + sessionId, stateUpdate);
    }

}
