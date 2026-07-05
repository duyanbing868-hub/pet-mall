package com.example.petmall.mapper;

import com.example.petmall.model.ChatKnowledge;
import com.example.petmall.model.ChatMessage;
import com.example.petmall.model.ChatSession;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ChatMapper {
    int insertSession(ChatSession session);

    ChatSession findSession(@Param("id") Long id);

    ChatSession findLatestSession(@Param("userRole") String userRole, @Param("userId") Long userId);

    int updateSessionTitle(@Param("id") Long id, @Param("title") String title);

    int touchSession(@Param("id") Long id);

    int insertMessage(ChatMessage message);

    List<ChatMessage> listMessages(@Param("sessionId") Long sessionId, @Param("limit") Integer limit);

    List<ChatSession> listSessionsForAdmin(@Param("limit") Integer limit);

    Integer countSessions();

    Integer countMessages();

    List<ChatKnowledge> searchKnowledge(@Param("keyword") String keyword, @Param("limit") Integer limit);

    List<ChatKnowledge> listKnowledge();

    List<ChatKnowledge> listKnowledgeForAdmin();

    int insertKnowledge(ChatKnowledge knowledge);

    int updateKnowledge(ChatKnowledge knowledge);

    int disableKnowledge(@Param("id") Long id);
}
