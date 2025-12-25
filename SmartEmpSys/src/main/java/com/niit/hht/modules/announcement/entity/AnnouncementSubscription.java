package com.niit.hht.modules.announcement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("announcement_subscription")
public class AnnouncementSubscription {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String subscribeTypes;

    private String subscribeKeywords;

    private Integer notifyMethod;

    private Integer status;

    private LocalDateTime createTime;
}
