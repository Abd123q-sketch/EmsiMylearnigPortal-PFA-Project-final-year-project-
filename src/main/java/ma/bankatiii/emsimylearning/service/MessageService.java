package ma.bankatiii.emsimylearning.service;

import ma.bankatiii.emsimylearning.model.Message;
import java.util.List;
import java.util.Optional;

public interface MessageService {
    Message sendMessage(Message message);
    List<Message> getInbox(String userType, Long userId);
    List<Message> getSent(String userType, Long userId);
    Optional<Message> readMessage(Long messageId, String userType, Long userId);
    void deleteMessage(Long messageId, String deletedBy, String userType, Long userId);
    List<Message> searchMessages(String userType, Long userId, String query, String boxType); // boxType: inbox/sent
    Message sendMessageWithAttachment(Message message, String attachmentPath);
} 