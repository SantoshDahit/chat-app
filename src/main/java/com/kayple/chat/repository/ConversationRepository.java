package com.kayple.chat.repository;

import com.kayple.chat.entity.Conversation;
import com.kayple.chat.enums.ConversationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    
    @Query("SELECT c FROM Conversation c " +
           "JOIN c.participants p " +
           "WHERE p.user.id = :userId " +
           "ORDER BY c.lastMessageAt DESC")
    List<Conversation> findByUserIdOrderByLastMessageAtDesc(@Param("userId") Long userId);
    
    @Query("SELECT c FROM Conversation c " +
           "WHERE c.type = :type " +
           "AND SIZE(c.participants) = 2 " +
           "AND EXISTS (SELECT 1 FROM ConversationParticipant p1 WHERE p1.conversation = c AND p1.user.id = :user1Id) " +
           "AND EXISTS (SELECT 1 FROM ConversationParticipant p2 WHERE p2.conversation = c AND p2.user.id = :user2Id)")
    Optional<Conversation> findDirectConversation(
        @Param("type") ConversationType type,
        @Param("user1Id") Long user1Id,
        @Param("user2Id") Long user2Id
    );
}
