package com.niit.hht.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.niit.hht.common.entity.BatchOperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 批量操作日志Mapper
 */
@Mapper
public interface BatchOperationLogMapper extends BaseMapper<BatchOperationLog> {
}
