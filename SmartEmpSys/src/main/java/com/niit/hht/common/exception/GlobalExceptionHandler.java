package com.niit.hht.common.exception;

import com.niit.hht.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import javax.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleBusinessException(BusinessException ex) {
        log.warn("业务异常: {}", ex.getMessage());
        return Result.failure(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, ConstraintViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidateException(Exception ex) {
        log.warn("参数校验失败: {}", ex.getMessage());
        return Result.failure(400, "参数校验失败");
    }

    /**
     * 处理数据库唯一约束冲突异常
     */
    @ExceptionHandler({DuplicateKeyException.class, SQLIntegrityConstraintViolationException.class})
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleDuplicateKeyException(Exception ex) {
        log.warn("数据重复: {}", ex.getMessage());
        return Result.failure(400, "数据已存在，请勿重复操作");
    }

    /**
     * 处理数据完整性约束异常
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.warn("数据完整性异常: {}", ex.getMessage());
        String message = ex.getMessage();
        if (message != null && message.contains("Duplicate entry")) {
            return Result.failure(400, "数据已存在，请勿重复操作");
        }
        return Result.failure(400, "数据操作失败，请检查数据是否正确");
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleRuntimeException(RuntimeException ex) {
        String message = ex.getMessage();
        // 过滤掉SQL技术信息，只返回友好提示
        if (message != null && (message.contains("###") || message.contains("SQL") || message.contains("Exception"))) {
            log.error("数据库异常: {}", message);
            if (message.contains("Duplicate entry")) {
                return Result.failure(400, "数据已存在，请勿重复操作");
            }
            return Result.failure(500, "数据操作失败，请稍后重试");
        }
        // 业务相关的错误信息直接返回给用户
        if (message != null && !message.isEmpty()) {
            log.warn("业务错误: {}", message);
            return Result.failure(400, message);
        }
        log.error("运行时异常: ", ex);
        return Result.failure(500, "系统异常，请稍后重试");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception ex) {
        log.error("系统异常: ", ex);
        return Result.failure(500, "系统异常，请稍后重试");
    }
}
