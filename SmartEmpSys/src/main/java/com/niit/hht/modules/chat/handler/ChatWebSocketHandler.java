package com.niit.hht.modules.chat.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.hht.modules.chat.dto.ChatMessageDTO;
import com.niit.hht.modules.chat.dto.WebSocketMessage;
import com.niit.hht.modules.chat.entity.ChatMessage;
import com.niit.hht.modules.chat.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket消息处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatMessageService chatMessageService;
    private final ObjectMapper objectMapper;

    /**
     * 在线用户会话映射：userId -> WebSocketSession
     */
    private static final Map<Long, WebSocketSession> onlineSessions = new ConcurrentHashMap<>();

    /**
     * 连接建立
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = getUserId(session);
        if (userId != null) {
            onlineSessions.put(userId, session);
            log.info("用户上线：userId={}, 当前在线人数：{}", userId, onlineSessions.size());
            
            // 推送未读消息
            pushUnreadMessages(userId, session);
        }
    }

    /**
     * 接收消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long senderId = getUserId(session);
        if (senderId == null) {
            return;
        }

        try {
            WebSocketMessage wsMessage = objectMapper.readValue(message.getPayload(), WebSocketMessage.class);
            
            switch (wsMessage.getType()) {
                case "CHAT":
                    handleChatMessage(senderId, wsMessage);
                    break;
                case "READ":
                    handleReadReceipt(senderId, wsMessage);
                    break;
                default:
                    log.warn("未知消息类型：{}", wsMessage.getType());
            }
        } catch (Exception e) {
            log.error("处理消息失败", e);
        }
    }

    /**
     * 连接关闭
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = getUserId(session);
        if (userId != null) {
            onlineSessions.remove(userId);
            log.info("用户下线：userId={}, 当前在线人数：{}", userId, onlineSessions.size());
        }
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(Long senderId, WebSocketMessage wsMessage) {
        // 保存消息到数据库
        ChatMessageDTO savedMessage = chatMessageService.sendMessage(
                wsMessage.getSessionId(),
                senderId,
                wsMessage.getReceiverId(),
                wsMessage.getContent(),
                wsMessage.getMsgType(),
                wsMessage.getFileUrl()
        );

        // 推送给接收者
        WebSocketSession receiverSession = onlineSessions.get(wsMessage.getReceiverId());
        if (receiverSession != null && receiverSession.isOpen()) {
            try {
                String messageJson = objectMapper.writeValueAsString(savedMessage);
                receiverSession.sendMessage(new TextMessage(messageJson));
                log.info("消息已推送给用户：{}", wsMessage.getReceiverId());
            } catch (IOException e) {
                log.error("推送消息失败", e);
            }
        } else {
            log.info("用户不在线，消息已保存：receiverId={}", wsMessage.getReceiverId());
        }
    }

    /**
     * 处理已读回执
     */
    private void handleReadReceipt(Long userId, WebSocketMessage wsMessage) {
        if (wsMessage.getMessageId() != null) {
            chatMessageService.markAsRead(wsMessage.getMessageId(), userId);
        } else if (wsMessage.getSessionId() != null) {
            chatMessageService.markSessionAsRead(wsMessage.getSessionId(), userId);
        }
    }

    /**
     * 推送未读消息
     */
    private void pushUnreadMessages(Long userId, WebSocketSession session) {
        List<ChatMessageDTO> unreadMessages = chatMessageService.getUnreadMessages(userId);
        if (!unreadMessages.isEmpty()) {
            try {
                for (ChatMessageDTO message : unreadMessages) {
                    String messageJson = objectMapper.writeValueAsString(message);
                    session.sendMessage(new TextMessage(messageJson));
                }
                log.info("已推送{}条未读消息给用户：{}", unreadMessages.size(), userId);
            } catch (IOException e) {
                log.error("推送未读消息失败", e);
            }
        }
    }

    /**
     * 从session中获取用户ID
     */
    private Long getUserId(WebSocketSession session) {
        return (Long) session.getAttributes().get("userId");
    }

    /**
     * 判断用户是否在线
     */
    public boolean isUserOnline(Long userId) {
        WebSocketSession session = onlineSessions.get(userId);
        return session != null && session.isOpen();
    }

    /**
     * 向指定用户发送消息
     */
    public void sendToUser(Long userId, Object message) {
        WebSocketSession session = onlineSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String messageJson = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(messageJson));
            } catch (IOException e) {
                log.error("发送消息失败", e);
            }
        }
    }
}
