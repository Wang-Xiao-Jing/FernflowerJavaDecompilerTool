package com.xiaojin.fernflowerjavadecompilertool.exception;

/**
 * 应用程序异常基类
 */
public class AppException extends Exception {
    
    private final ErrorCode errorCode;
    
    public AppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
    
    public AppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public AppException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }
    
    public AppException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public ErrorCode getErrorCode() {
        return errorCode;
    }
    
    /**
     * 错误码枚举
     */
    public enum ErrorCode {
        FILE_NOT_FOUND("文件未找到"),
        INVALID_FILE_FORMAT("文件格式无效"),
        PERMISSION_DENIED("权限被拒绝"),
        CONFIG_LOAD_FAILED("配置加载失败"),
        DECOMPILE_FAILED("反编译失败"),
        OUTPUT_DIR_ERROR("输出目录错误"),
        SYSTEM_ERROR("系统错误");
        
        private final String message;
        
        ErrorCode(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
    }
}