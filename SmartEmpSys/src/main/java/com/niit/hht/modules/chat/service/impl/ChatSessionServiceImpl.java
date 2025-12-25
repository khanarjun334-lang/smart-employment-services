package com.niit.hht.modules.chat.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.chat.entity.ChatSession;
import com.niit.hht.modules.chat.mapper.ChatSessionMapper;
import com.niit.hht.modules.chat.service.ChatSessionService;
import org.springframework.stereotype.Service;

@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {
}
