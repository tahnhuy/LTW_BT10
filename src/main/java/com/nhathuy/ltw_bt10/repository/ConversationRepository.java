package com.nhathuy.ltw_bt10.repository;

import com.nhathuy.ltw_bt10.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Integer> {

    /**
     * Find conversations by customer ID and status list
     * @param customerId Customer ID
     * @param statuses List of statuses (e.g., ACTIVE, PENDING)
     * @return List of conversations matching criteria
     */
    @Query("SELECT c FROM Conversation c WHERE c.customerId = :customerId AND c.status IN :statuses ORDER BY c.updatedAt DESC")
    List<Conversation> findByCustomerIdAndStatusIn(
            @Param("customerId") String customerId,
            @Param("statuses") List<String> statuses
    );

    /**
     * Find the most recent conversation for a customer with specific statuses
     * @param customerId Customer ID
     * @param statuses List of statuses
     * @return Optional containing the most recent conversation
     */
    default Optional<Conversation> findMostRecentByCustomerIdAndStatusIn(String customerId, List<String> statuses) {
        List<Conversation> conversations = findByCustomerIdAndStatusIn(customerId, statuses);
        return conversations.isEmpty() ? Optional.empty() : Optional.of(conversations.get(0));
    }
}
