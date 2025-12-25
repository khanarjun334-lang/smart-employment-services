package com.niit.hht.modules.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("chat_session")
public class ChatSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer sessionType;

    private Long userIdA;

    private Long userIdB;

    private Long jobId;

    private String lastMessage;

    private LocalDateTime lastMessageTime;

    private Integer unreadCountA;

    private Integer unreadCountB;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
