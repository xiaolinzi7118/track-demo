package com.track.adapter.web.advice;

import com.track.adapter.web.response.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
/**
 * GlobalExceptionHandler 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@ControllerAdvice
public class GlobalExceptionHandler {
    /**
     * handleRuntimeException 方法。
     *
     * @param e 参数。
     * @return 返回结果。
     */

    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public Result<Void> handleRuntimeException(RuntimeException e) {
        String message = e.getMessage();
        if (message != null && message.toLowerCase().contains("no permission")) {
            return Result.error(403, message);
        }
        return Result.error(message == null ? "Runtime error" : message);
    }
    /**
     * handleException 方法。
     *
     * @param e 参数。
     * @return 返回结果。
     */

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<Void> handleException(Exception e) {
        return Result.error("Internal server error: " + e.getMessage());
    }
    /**
     * handleMaxUploadSizeExceeded 方法。
     *
     * @param e 参数。
     * @return 返回结果。
     */

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseBody
    public Result<Void> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e) {
        return Result.error("上传文件大小不能超过2MB");
    }
}

