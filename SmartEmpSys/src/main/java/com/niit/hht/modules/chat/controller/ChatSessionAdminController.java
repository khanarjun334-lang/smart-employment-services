package com.niit.hht.modules.chat.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hht.common.result.PageResult;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.chat.entity.ChatSession;
import com.niit.hht.modules.chat.service.ChatSessionService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.*;

@Api(tags = "聊天会话管理")
@RestController
@RequestMapping("/api/admin/chat-sessions")
public class ChatSessionAdminController {

    private final ChatSessionService chatSessionService;

    public ChatSessionAdminController(ChatSessionService chatSessionService) {
        this.chatSessionService = chatSessionService;
    }

    @GetMapping
    public Result<PageResult<ChatSession>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long userIdA,
                                                @RequestParam(required = false) Long userIdB) {
        Page<ChatSession> p = new Page<>(page, size);
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        if (userIdA != null) {
            wrapper.eq(ChatSession::getUserIdA, userIdA);
        }
        if (userIdB != null) {
            wrapper.eq(ChatSession::getUserIdB, userIdB);
        }
        Page<ChatSession> result = chatSessionService.page(p, wrapper);
        return Result.success(PageResult.from(result));
    }

    @GetMapping("/{id}")
    public Result<ChatSession> detail(@PathVariable Long id) {
        return Result.success(chatSessionService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody ChatSession session) {
        chatSessionService.save(session);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ChatSession session) {
        session.setId(id);
        chatSessionService.updateById(session);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        chatSessionService.removeById(id);
        return Result.success();
    }
}
