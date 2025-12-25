package com.niit.hht.modules.seeker.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("resume")
public class Resume {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String resumeName;

    private Long templateId;

    private Integer isDefault;

    private Integer isPublic;

    private Integer viewCount;

    private Integer downloadCount;

    private Integer completeness;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
