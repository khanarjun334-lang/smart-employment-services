package com.niit.hht.modules.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.chat.dto.ChatMessageDTO;
import com.niit.hht.modules.chat.entity.ChatMessage;
import com.niit.hht.modules.chat.entity.ChatSession;
import com.niit.hht.modules.chat.mapper.ChatMessageMapper;
import com.niit.hht.modules.chat.mapper.ChatSessionMapper;
import com.niit.hht.modules.chat.service.ChatMessageService;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    private final ChatSessionMapper sessionMapper;
    private final SysUserMapper userMapper;

    /**
     * 发送消息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageDTO sendMessage(Long sessionId, Long senderId, Long receiverId,
                                      String content, Integer msgType, String fileUrl) {
        // 1. 保存消息
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setMsgType(msgType != null ? msgType : 1);
        message.setFileUrl(fileUrl);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        
        this.save(message);

        // 2. 更新会话信息
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session != null) {
            session.setLastMessage(content);
            session.setLastMessageTime(LocalDateTime.now());
            
            // 更新未读数
            if (session.getUserIdA().equals(receiverId)) {
                session.setUnreadCountA(session.getUnreadCountA() + 1);
            } else if (session.getUserIdB().equals(receiverId)) {
                session.setUnreadCountB(session.getUnreadCountB() + 1);
            }
            
            session.setUpdateTime(LocalDateTime.now());
            sessionMapper.updateById(session);
        }

        return convertToDTO(message);
    }

    /**
     * 获取未读消息
     */
    @Override
    public List<ChatMessageDTO> getUnreadMessages(Long userId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0)
                .orderByAsc(ChatMessage::getCreateTime);
        
        List<ChatMessage> messages = this.list(wrapper);
        return messages.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 标记消息为已读
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long messageId, Long userId) {
        ChatMessage message = this.getById(messageId);
        if (message != null && message.getReceiverId().equals(userId) && message.getIsRead() == 0) {
            message.setIsRead(1);
            message.setReadTime(LocalDateTime.now());
            this.updateById(message);
            
            // 更新会话未读数
            updateSessionUnreadCount(message.getSessionId(), userId);
        }
    }

    /**
     * 标记会话所有消息为已读
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markSessionAsRead(Long sessionId, Long userId) {
        LambdaUpdateWrapper<ChatMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0)
                .set(ChatMessage::getIsRead, 1)
                .set(ChatMessage::getReadTime, LocalDateTime.now());
        
        this.update(wrapper);
        
        // 更新会话未读数
        updateSessionUnreadCount(sessionId, userId);
    }

    /**
     * 获取会话消息历史
     */
    @Override
    public IPage<ChatMessageDTO> getMessageHistory(Long sessionId, Long userId, Integer page, Integer size) {
        Page<ChatMessage> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .orderByDesc(ChatMessage::getCreateTime);
        
        IPage<ChatMessage> messagePage = this.page(pageParam, wrapper);
        
        Page<ChatMessageDTO> resultPage = new Page<>(messagePage.getCurrent(), messagePage.getSize(), messagePage.getTotal());
        List<ChatMessageDTO> dtoList = messagePage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return resultPage;
    }

    /**
     * 获取新消息（用于轮询）
     */
    @Override
    public List<ChatMessageDTO> getNewMessages(Long sessionId, Long lastMessageId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .gt(ChatMessage::getId, lastMessageId)
                .orderByAsc(ChatMessage::getCreateTime);
        
        List<ChatMessage> messages = this.list(wrapper);
        return messages.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 更新会话未读数
     */
    private void updateSessionUnreadCount(Long sessionId, Long userId) {
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session != null) {
            if (session.getUserIdA().equals(userId)) {
                session.setUnreadCountA(0);
            } else if (session.getUserIdB().equals(userId)) {
                session.setUnreadCountB(0);
            }
            sessionMapper.updateById(session);
        }
    }

    /**
     * 转换为DTO
     */
    private ChatMessageDTO convertToDTO(ChatMessage message) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(message.getId());
        dto.setSessionId(message.getSessionId());
        dto.setSenderId(message.getSenderId());
        dto.setReceiverId(message.getReceiverId());
        dto.setContent(message.getContent());
        dto.setMsgType(message.getMsgType());
        dto.setFileUrl(message.getFileUrl());
        dto.setIsRead(message.getIsRead());
        dto.setReadTime(message.getReadTime());
        dto.setCreateTime(message.getCreateTime());
        
        // 填充发送者信息
        SysUser sender = userMapper.selectById(message.getSenderId());
        if (sender != null) {
            dto.setSenderName(sender.getUsername());
            dto.setSenderAvatar(sender.getAvatar());
        }
        
        return dto;
    }
}
