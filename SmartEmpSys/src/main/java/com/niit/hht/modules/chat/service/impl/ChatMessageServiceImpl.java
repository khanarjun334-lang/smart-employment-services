package com.niit.hht.modules.chat.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.chat.entity.ChatMessage;
import com.niit.hht.modules.chat.mapper.ChatMessageMapper;
import com.niit.hht.modules.chat.service.ChatMessageService;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {
}
