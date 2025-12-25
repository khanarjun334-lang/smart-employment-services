package com.niit.hht.modules.announcement.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.announcement.entity.AnnouncementSubscription;
import com.niit.hht.modules.announcement.mapper.AnnouncementSubscriptionMapper;
import com.niit.hht.modules.announcement.service.AnnouncementSubscriptionService;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementSubscriptionServiceImpl extends ServiceImpl<AnnouncementSubscriptionMapper, AnnouncementSubscription> implements AnnouncementSubscriptionService {
}
