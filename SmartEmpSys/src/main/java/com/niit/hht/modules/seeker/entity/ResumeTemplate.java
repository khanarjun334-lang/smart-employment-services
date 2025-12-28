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

    /** 模板名称 */
    private String templateName;

    /** 模板预览图 */
    private String templateImage;

    /** 模板内容(HTML/JSON) */
    private String templateContent;

    /** 模板分类 */
    private String category;

    /** 是否免费 */
    private Integer isFree;

    /** 使用次数 */
    private Integer useCount;

    /** 状态(0禁用 1启用) */
    private Integer status;

    private LocalDateTime createTime;
}
