package com.niit.hht.modules.chat.dto;

import lombok.Data;

/**
 * WebSocket消息格式
 */
@Data
public class WebSocketMessage {

    /**
     * 消息类型：CHAT-聊天消息 READ-已读回执 ONLINE-上线通知
     */
    private String type;

    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * 接收者ID
     */
    private Long receiverId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型：1-文本 2-图片 3-文件
     */
    private Integer msgType;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 消息ID（用于已读回执）
     */
    private Long messageId;
}
