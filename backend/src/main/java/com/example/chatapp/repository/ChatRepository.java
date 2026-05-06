package com.example.chatapp.repository;

import com.example.chatapp.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    @Query("SELECT DISTINCT c FROM Chat c JOIN c.members m WHERE m.id = :userId ORDER BY c.createdAt DESC")
    List<Chat> findChatsByUserId(@Param("userId") Long userId);
}
