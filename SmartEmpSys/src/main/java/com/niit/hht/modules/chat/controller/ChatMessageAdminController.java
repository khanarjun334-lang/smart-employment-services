package com.niit.hht.modules.chat.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.chat.entity.ChatMessage;
import com.niit.hht.modules.chat.service.ChatMessageService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "聊天消息管理")
@RestController
@RequestMapping("/api/admin/chat-messages")
public class ChatMessageAdminController {

    private final ChatMessageService chatMessageService;

    public ChatMessageAdminController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @GetMapping
    public Result<PageResult<ChatMessage>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long sessionId,
                                                @RequestParam(required = false) Long senderId) {
        Page<ChatMessage> p = new Page<>(page, size);
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        if (sessionId != null) {
            wrapper.eq(ChatMessage::getSessionId, sessionId);
        }
        if (senderId != null) {
            wrapper.eq(ChatMessage::getSenderId, senderId);
        }
        Page<ChatMessage> result = chatMessageService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ChatMessage> detail(@PathVariable Long id) {
        return Result.success(chatMessageService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ChatMessage message) {
        chatMessageService.save(message);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ChatMessage message) {
        message.setId(id);
        chatMessageService.updateById(message);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        chatMessageService.removeById(id);
        return Result.success();
    }
}
