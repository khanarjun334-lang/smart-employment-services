package com.niit.hht.modules.notification.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.notification.entity.SysNotification;
import com.niit.hht.modules.notification.mapper.SysNotificationMapper;
import com.niit.hht.modules.notification.service.SysNotificationService;
import org.springframework.stereotype.Service;

@Service
public class SysNotificationServiceImpl extends ServiceImpl<SysNotificationMapper, SysNotification> implements SysNotificationService {
}
