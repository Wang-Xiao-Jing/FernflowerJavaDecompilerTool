package com.xiaojin.fernflowerjavadecompilertool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 日志工具类 - 提供便捷的日志记录方法
 */
public class LogUtil {
    
    /**
     * 记录方法进入日志
     */
    public static void enterMethod(Logger logger, String methodName) {
        if (logger.isDebugEnabled()) {
            logger.debug("Entering method: {}", methodName);
        }
    }
    
    /**
     * 记录方法退出日志
     */
    public static void exitMethod(Logger logger, String methodName) {
        if (logger.isDebugEnabled()) {
            logger.debug("Exiting method: {}", methodName);
        }
    }
    
    /**
     * 记录方法执行时间
     */
    public static void methodExecutionTime(Logger logger, String methodName, long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        if (duration > 1000) { // 超过1秒的操作记录警告
            logger.warn("Method {} executed in {} ms", methodName, duration);
        } else {
            logger.debug("Method {} executed in {} ms", methodName, duration);
        }
        // 同时记录到性能日志
        DecompilerLogger.performance(methodName, duration);
    }
    
    /**
     * 记录异常信息
     */
    public static void logException(Logger logger, String message, Exception e) {
        logger.error("{}: {}", message, e.getMessage(), e);
    }
    
    /**
     * 记录业务操作日志
     */
    public static void businessOperation(String operation, String details) {
        Logger logger = LoggerFactory.getLogger("business");
        logger.info("Operation: {}, Details: {}", operation, details);
    }
    
    /**
     * 记录安全相关日志
     */
    public static void securityLog(String action, String user, String ip) {
        Logger logger = LoggerFactory.getLogger("security");
        logger.info("Security Action: {}, User: {}, IP: {}", action, user, ip);
    }
}