package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByReceiverTypeAndReceiverIdAndDeletedByReceiverFalseOrderByTimestampDesc(String receiverType, Long receiverId);


    List<Message> findBySenderTypeAndSenderIdAndDeletedBySenderFalseOrderByTimestampDesc(String senderType, Long senderId);


    @Query("SELECT m FROM Message m WHERE m.receiverType = :receiverType AND m.receiverId = :receiverId AND m.deletedByReceiver = false AND (LOWER(m.subject) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(m.content) LIKE LOWER(CONCAT('%', :query, '%'))) ORDER BY m.timestamp DESC")
    List<Message> searchInbox(@Param("receiverType") String receiverType, @Param("receiverId") Long receiverId, @Param("query") String query);


    @Query("SELECT m FROM Message m WHERE m.senderType = :senderType AND m.senderId = :senderId AND m.deletedBySender = false AND (LOWER(m.subject) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(m.content) LIKE LOWER(CONCAT('%', :query, '%'))) ORDER BY m.timestamp DESC")
    List<Message> searchSent(@Param("senderType") String senderType, @Param("senderId") Long senderId, @Param("query") String query);
} 