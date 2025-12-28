package com.niit.hht.modules.announcement.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hht.common.result.Result;
import com.niit.hht.modules.announcement.entity.Announcement;
import com.niit.hht.modules.announcement.service.AnnouncementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "公共-公告资讯")
@RestController
@RequestMapping("/api/public/announcements")
public class AnnouncementPublicController {

    private final AnnouncementService announcementService;

    public AnnouncementPublicController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @ApiOperation("获取轮播公告（置顶+最新发布）")
    @GetMapping("/carousel")
    public Result<List<Announcement>> carousel(
            @RequestParam(defaultValue = "5") int limit) {
        
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已发布的公告 (status = 1)
        wrapper.eq(Announcement::getStatus, 1);
        
        // 置顶优先，然后按发布时间倒序
        wrapper.orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getPublishTime);
        
        // 限制数量
        wrapper.last("LIMIT " + limit);
        
        List<Announcement> list = announcementService.list(wrapper);
        return Result.success(list);
    }

    @ApiOperation("获取置顶公告")
    @GetMapping("/top")
    public Result<List<Announcement>> top(
            @RequestParam(defaultValue = "5") int limit) {
        
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已发布且置顶的公告
        wrapper.eq(Announcement::getStatus, 1)
               .eq(Announcement::getIsTop, 1);
        
        // 按发布时间倒序
        wrapper.orderByDesc(Announcement::getPublishTime);
        
        // 限制数量
        wrapper.last("LIMIT " + limit);
        
        List<Announcement> list = announcementService.list(wrapper);
        return Result.success(list);
    }
}
