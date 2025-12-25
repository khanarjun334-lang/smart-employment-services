package com.niit.hht.modules.seeker.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("resume_template")
public class ResumeTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String templateName;

    private String templateImage;

    private String templateContent;

    private String category;

    private Integer isFree;

    private Integer useCount;

    private Integer status;

    private LocalDateTime createTime;
}
