package com.niit.hht.modules.chat.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hht.modules.chat.dto.ChatMessageDTO;
import com.niit.hht.modules.chat.entity.ChatMessage;

import java.util.List;

public interface ChatMessageService extends IService<ChatMessage> {

    /**
     * 发送消息
     */
    ChatMessageDTO sendMessage(Long sessionId, Long senderId, Long receiverId, 
                               String content, Integer msgType, String fileUrl);

    /**
     * 获取未读消息
     */
    List<ChatMessageDTO> getUnreadMessages(Long userId);

    /**
     * 标记消息为已读
     */
    void markAsRead(Long messageId, Long userId);

    /**
     * 标记会话所有消息为已读
     */
    void markSessionAsRead(Long sessionId, Long userId);

    /**
     * 获取会话消息历史
     */
    IPage<ChatMessageDTO> getMessageHistory(Long sessionId, Long userId, Integer page, Integer size);

    /**
     * 获取新消息（用于轮询）
     */
    List<ChatMessageDTO> getNewMessages(Long sessionId, Long lastMessageId);
}
