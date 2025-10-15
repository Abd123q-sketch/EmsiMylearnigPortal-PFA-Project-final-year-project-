package ma.bankatiii.emsimylearning.service.impl;

import ma.bankatiii.emsimylearning.model.Message;
import ma.bankatiii.emsimylearning.repository.MessageRepository;
import ma.bankatiii.emsimylearning.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MessageServiceImpl implements MessageService {
    
    @Autowired
    private MessageRepository messageRepository;

    @Override
    public Message sendMessage(Message message) {
        // Validation pour empêcher l'envoi de messages à soi-même
        if (message.getSenderType().equals(message.getReceiverType()) && 
            message.getSenderId().equals(message.getReceiverId())) {
            throw new IllegalArgumentException("Vous ne pouvez pas vous envoyer un message à vous-même");
        }
        
        // Validation des champs obligatoires
        if (message.getSubject() == null || message.getSubject().trim().isEmpty()) {
            throw new IllegalArgumentException("Le sujet du message est obligatoire");
        }
        
        if (message.getContent() == null || message.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Le contenu du message est obligatoire");
        }
        
        // Validation des types d'utilisateurs
        if (!isValidUserType(message.getSenderType()) || !isValidUserType(message.getReceiverType())) {
            throw new IllegalArgumentException("Type d'utilisateur invalide");
        }
        
        message.setTimestamp(LocalDateTime.now());
        message.setIsRead(false);
        message.setDeletedBySender(false);
        message.setDeletedByReceiver(false);
        return messageRepository.save(message);
    }
    
    private boolean isValidUserType(String userType) {
        return "Etudiant".equals(userType) || "Enseignant".equals(userType) || "Admin".equals(userType);
    }

    @Override
    public List<Message> getInbox(String userType, Long userId) {
        return messageRepository.findByReceiverTypeAndReceiverIdAndDeletedByReceiverFalseOrderByTimestampDesc(userType, userId);
    }

    @Override
    public List<Message> getSent(String userType, Long userId) {
        return messageRepository.findBySenderTypeAndSenderIdAndDeletedBySenderFalseOrderByTimestampDesc(userType, userId);
    }

    @Override
    @Transactional
    public Optional<Message> readMessage(Long messageId, String userType, Long userId) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        messageOpt.ifPresent(message -> {
            if (message.getReceiverType().equals(userType) && message.getReceiverId().equals(userId) && !message.isRead()) {
                message.setIsRead(true);
                messageRepository.save(message);
            }
        });
        return messageOpt;
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId, String deletedBy, String userType, Long userId) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        messageOpt.ifPresent(message -> {
            boolean isSender = message.getSenderType().equals(userType) && message.getSenderId().equals(userId);
            boolean isReceiver = message.getReceiverType().equals(userType) && message.getReceiverId().equals(userId);
            if ("sender".equals(deletedBy) && isSender) {
                message.setDeletedBySender(true);
            } else if ("receiver".equals(deletedBy) && isReceiver) {
                message.setDeletedByReceiver(true);
            }
            // Suppression physique si supprimé des deux côtés
            if (message.isDeletedBySender() && message.isDeletedByReceiver()) {
                messageRepository.delete(message);
            } else {
                messageRepository.save(message);
            }
        });
    }

    @Override
    public List<Message> searchMessages(String userType, Long userId, String query, String boxType) {
        if ("inbox".equalsIgnoreCase(boxType)) {
            return messageRepository.searchInbox(userType, userId, query);
        } else if ("sent".equalsIgnoreCase(boxType)) {
            return messageRepository.searchSent(userType, userId, query);
        }
        return List.of();
    }

    @Override
    public Message sendMessageWithAttachment(Message message, String attachmentPath) {
        message.setAttachmentPath(attachmentPath);
        return sendMessage(message);
    }
} 