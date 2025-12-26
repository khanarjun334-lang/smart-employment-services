package com.niit.hht.modules.chat.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天会话DTO
 */
@Data
public class ChatSessionDTO {

    private Long id;

    /**
     * 会话类型：1-求职者与企业 2-其他
     */
    private Integer sessionType;

    /**
     * 对方用户ID
     */
    private Long otherUserId;

    /**
     * 对方用户名
     */
    private String otherUserName;

    /**
     * 对方头像
     */
    private String otherUserAvatar;

    /**
     * 关联职位ID
     */
    private Long jobId;

    /**
     * 关联职位名称
     */
    private String jobTitle;

    /**
     * 最后一条消息
     */
    private String lastMessage;

    /**
     * 最后消息时间
     */
    private LocalDateTime lastMessageTime;

    /**
     * 未读消息数
     */
    private Integer unreadCount;

    /**
     * 状态：0-正常 1-已删除
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
