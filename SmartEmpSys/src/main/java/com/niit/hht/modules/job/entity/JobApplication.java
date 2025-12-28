package com.niit.hht.modules.job.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_application")
public class JobApplication {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long jobId;

    private Long userId;

    private Long resumeId;

    private Long companyId;

    private Integer status;

    private LocalDateTime applyTime;

    private LocalDateTime viewTime;

    private String feedback;

    private LocalDateTime interviewTime;

    private String interviewAddress;

    private String interviewRemark;

    /**
     * 面试状态: 0-无面试, 1-待确认, 2-已接受, 3-已拒绝, 4-已完成, 5-已取消
     */
    private Integer interviewStatus;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
