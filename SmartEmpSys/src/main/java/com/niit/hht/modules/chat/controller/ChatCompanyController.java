package com.niit.hht.modules.chat.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.chat.dto.ChatMessageDTO;
import com.niit.hht.modules.chat.dto.ChatSessionDTO;
import com.niit.hht.modules.chat.entity.ChatSession;
import com.niit.hht.modules.chat.service.ChatMessageService;
import com.niit.hht.modules.chat.service.ChatSessionService;
import com.niit.hht.modules.company.entity.Company;
import com.niit.hht.modules.company.mapper.CompanyMapper;
import com.niit.hht.modules.job.entity.JobPosition;
import com.niit.hht.modules.job.mapper.JobPositionMapper;
import com.niit.hht.modules.seeker.entity.JobSeeker;
import com.niit.hht.modules.seeker.mapper.JobSeekerMapper;
import com.niit.hht.modules.system.entity.SysUser;
import com.niit.hht.modules.system.mapper.SysUserMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 企业端聊天控制器
 */
@Api(tags = "企业端聊天管理")
@RestController
@RequestMapping("/api/company/chat")
@RequiredArgsConstructor
public class ChatCompanyController {

    private final ChatSessionService sessionService;
    private final ChatMessageService messageService;
    private final SysUserMapper userMapper;
    private final JobPositionMapper jobPositionMapper;
    private final JobSeekerMapper jobSeekerMapper;
    private final CompanyMapper companyMapper;

    /**
     * 获取企业的会话列表
     */
    @ApiOperation("获取会话列表")
    @GetMapping("/sessions")
    public Result<IPage<ChatSessionDTO>> getMySessions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        Page<ChatSession> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(ChatSession::getUserIdA, userId)
                         .or()
                         .eq(ChatSession::getUserIdB, userId))
                .eq(ChatSession::getStatus, 0)
                .orderByDesc(ChatSession::getLastMessageTime);
        
        IPage<ChatSession> sessionPage = sessionService.page(pageParam, wrapper);
        
        Page<ChatSessionDTO> resultPage = new Page<>(sessionPage.getCurrent(), sessionPage.getSize(), sessionPage.getTotal());
        List<ChatSessionDTO> dtoList = sessionPage.getRecords().stream()
                .map(session -> convertSessionToDTO(session, userId))
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return Result.success(resultPage);
    }

    /**
     * 创建或获取与求职者的会话
     */
    @ApiOperation("创建或获取会话")
    @PostMapping("/sessions")
    public Result<ChatSessionDTO> createOrGetSession(
            @RequestParam Long targetUserId,
            @RequestParam(required = false) Long jobId) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 查找是否已存在会话
        ChatSession existingSession = sessionService.lambdaQuery()
                .and(w -> w.and(inner -> inner.eq(ChatSession::getUserIdA, userId)
                                              .eq(ChatSession::getUserIdB, targetUserId))
                          .or(inner -> inner.eq(ChatSession::getUserIdA, targetUserId)
                                            .eq(ChatSession::getUserIdB, userId)))
                .eq(ChatSession::getStatus, 0)
                .one();
        
        if (existingSession != null) {
            return Result.success(convertSessionToDTO(existingSession, userId));
        }
        
        // 创建新会话 - 企业是B，求职者是A
        ChatSession session = new ChatSession();
        session.setSessionType(1);
        session.setUserIdA(targetUserId);  // 求职者
        session.setUserIdB(userId);         // 企业
        session.setJobId(jobId);
        session.setUnreadCountA(0);
        session.setUnreadCountB(0);
        session.setStatus(0);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        
        sessionService.save(session);
        
        return Result.success(convertSessionToDTO(session, userId));
    }

    /**
     * 获取会话消息历史
     */
    @ApiOperation("获取消息历史")
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<IPage<ChatMessageDTO>> getMessageHistory(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer size) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        ChatSession session = sessionService.getById(sessionId);
        if (session == null) {
            return Result.failure("会话不存在");
        }
        if (!session.getUserIdA().equals(userId) && !session.getUserIdB().equals(userId)) {
            return Result.failure("无权限访问该会话");
        }
        
        IPage<ChatMessageDTO> messages = messageService.getMessageHistory(sessionId, userId, page, size);
        return Result.success(messages);
    }

    /**
     * 发送消息
     */
    @ApiOperation("发送消息")
    @PostMapping("/sessions/{sessionId}/messages")
    public Result<ChatMessageDTO> sendMessage(
            @PathVariable Long sessionId,
            @RequestBody Map<String, Object> body) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        ChatSession session = sessionService.getById(sessionId);
        if (session == null) {
            return Result.failure("会话不存在");
        }
        if (!session.getUserIdA().equals(userId) && !session.getUserIdB().equals(userId)) {
            return Result.failure("无权限访问该会话");
        }
        
        String content = (String) body.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.failure("消息内容不能为空");
        }
        
        Integer msgType = body.get("msgType") != null ? (Integer) body.get("msgType") : 1;
        String fileUrl = (String) body.get("fileUrl");
        
        Long receiverId = session.getUserIdA().equals(userId) 
                ? session.getUserIdB() 
                : session.getUserIdA();
        
        ChatMessageDTO message = messageService.sendMessage(
                sessionId, userId, receiverId, content.trim(), msgType, fileUrl);
        
        return Result.success(message);
    }

    /**
     * 轮询获取新消息
     */
    @ApiOperation("轮询获取新消息")
    @GetMapping("/sessions/{sessionId}/new")
    public Result<List<ChatMessageDTO>> getNewMessages(
            @PathVariable Long sessionId,
            @RequestParam(required = false, defaultValue = "0") Long lastMessageId) {
        
        Long userId = SecurityUtils.getCurrentUserId();
        
        ChatSession session = sessionService.getById(sessionId);
        if (session == null) {
            return Result.failure("会话不存在");
        }
        if (!session.getUserIdA().equals(userId) && !session.getUserIdB().equals(userId)) {
            return Result.failure("无权限访问该会话");
        }
        
        List<ChatMessageDTO> newMessages = messageService.getNewMessages(sessionId, lastMessageId);
        return Result.success(newMessages);
    }

    /**
     * 标记会话消息为已读
     */
    @ApiOperation("标记消息已读")
    @PostMapping("/sessions/{sessionId}/read")
    public Result<String> markSessionAsRead(@PathVariable Long sessionId) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        ChatSession session = sessionService.getById(sessionId);
        if (session == null) {
            return Result.failure("会话不存在");
        }
        if (!session.getUserIdA().equals(userId) && !session.getUserIdB().equals(userId)) {
            return Result.failure("无权限访问该会话");
        }
        
        messageService.markSessionAsRead(sessionId, userId);
        return Result.success("已标记为已读");
    }

    /**
     * 获取未读消息数
     */
    @ApiOperation("获取未读消息数")
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ChatMessageDTO> unreadMessages = messageService.getUnreadMessages(userId);
        return Result.success(unreadMessages.size());
    }

    /**
     * 转换会话实体为DTO
     */
    private ChatSessionDTO convertSessionToDTO(ChatSession session, Long currentUserId) {
        ChatSessionDTO dto = new ChatSessionDTO();
        dto.setId(session.getId());
        dto.setSessionType(session.getSessionType());
        dto.setLastMessage(session.getLastMessage());
        dto.setLastMessageTime(session.getLastMessageTime());
        dto.setStatus(session.getStatus());
        dto.setCreateTime(session.getCreateTime());
        
        // 确定对方用户（求职者）
        Long otherUserId = session.getUserIdA().equals(currentUserId) 
                ? session.getUserIdB() 
                : session.getUserIdA();
        dto.setOtherUserId(otherUserId);
        
        // 获取对方用户信息
        SysUser otherUser = userMapper.selectById(otherUserId);
        if (otherUser != null) {
            dto.setOtherUserAvatar(otherUser.getAvatar());
            // 尝试获取求职者真实姓名
            JobSeeker seeker = jobSeekerMapper.selectOne(
                    new LambdaQueryWrapper<JobSeeker>().eq(JobSeeker::getUserId, otherUserId));
            if (seeker != null && seeker.getRealName() != null) {
                dto.setOtherUserName(seeker.getRealName());
            } else {
                dto.setOtherUserName(otherUser.getUsername());
            }
        }
        
        // 获取未读数
        if (session.getUserIdA().equals(currentUserId)) {
            dto.setUnreadCount(session.getUnreadCountA());
        } else {
            dto.setUnreadCount(session.getUnreadCountB());
        }
        
        // 获取关联职位信息
        if (session.getJobId() != null) {
            dto.setJobId(session.getJobId());
            JobPosition job = jobPositionMapper.selectById(session.getJobId());
            if (job != null) {
                dto.setJobTitle(job.getTitle());
            }
        }
        
        return dto;
    }
}
