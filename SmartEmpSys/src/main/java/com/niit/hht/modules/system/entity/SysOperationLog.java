package com.niit.hht.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private String module;

    private String operation;

    private String method;

    private String requestUrl;

    private String requestParams;

    private String responseData;

    private String ip;

    private String userAgent;

    private Long executeTime;

    private Integer status;

    private String errorMsg;

    private LocalDateTime createTime;
}
