package com.niit.hht.modules.announcement.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.announcement.entity.Announcement;
import com.niit.hht.modules.announcement.mapper.AnnouncementMapper;
import com.niit.hht.modules.announcement.service.AnnouncementService;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {
}
