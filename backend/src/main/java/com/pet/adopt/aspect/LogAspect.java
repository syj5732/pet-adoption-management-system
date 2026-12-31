package com.pet.adopt.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.adopt.annotation.Log;
import com.pet.adopt.entity.SysLog;
import com.pet.adopt.entity.User;
import com.pet.adopt.service.SysLogService;
import com.pet.adopt.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 操作日志AOP切面
 * 自动拦截带有@Log注解的方法，记录操作日志
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    @Autowired
    private SysLogService sysLogService;

    @Autowired
    private UserService userService;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 定义切点：拦截所有带有@Log注解的方法
     */
    @Pointcut("@annotation(com.pet.adopt.annotation.Log)")
    public void logPointcut() {
    }

    /**
     * 后置通知：方法正常执行完成后记录日志
     */
    @AfterReturning(pointcut = "logPointcut()", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        saveLog(joinPoint, null, 0);
    }

    /**
     * 异常通知：方法抛出异常时记录日志
     */
    @AfterThrowing(pointcut = "logPointcut()", throwing = "exception")
    public void doAfterThrowing(JoinPoint joinPoint, Exception exception) {
        saveLog(joinPoint, exception, 1);
    }

    /**
     * 保存日志的核心方法
     */
    private void saveLog(JoinPoint joinPoint, Exception exception, int status) {
        try {
            // 1. 获取方法上的@Log注解
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Log logAnnotation = method.getAnnotation(Log.class);

            if (logAnnotation == null) {
                return;
            }

            // 2. 创建日志对象
            SysLog sysLog = new SysLog();
            sysLog.setTitle(logAnnotation.title());
            sysLog.setBusinessType(logAnnotation.businessType());
            sysLog.setMethod(signature.getDeclaringTypeName() + "." + method.getName());
            sysLog.setRequestMethod(getRequestMethod());
            sysLog.setOperUrl(getOperUrl());
            sysLog.setStatus(status);
            sysLog.setLogTime(LocalDateTime.now());

            // 3. 获取当前操作用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String username = authentication.getName();
                User currentUser = userService.getUserByUsername(username);
                if (currentUser != null) {
                    sysLog.setOperatorId(currentUser.getUserId());
                    sysLog.setOperatorName(currentUser.getNickname() != null ? currentUser.getNickname() : currentUser.getUsername());
                }
            }

            // 4. 获取客户端IP
            sysLog.setOperIp(getClientIp());

            // 5. 如果发生异常，记录错误信息
            if (exception != null) {
                sysLog.setErrorMsg(exception.getMessage());
            }

            // 6. 计算耗时（这里简化处理，实际应该记录开始时间）
            sysLog.setCostTime(0);

            // 7. 异步保存日志（避免影响主业务流程）
            sysLogService.save(sysLog);

            log.info("操作日志记录成功: {} - {}", sysLog.getTitle(), sysLog.getOperatorName());

        } catch (Exception e) {
            log.error("记录操作日志失败", e);
        }
    }

    /**
     * 获取HTTP请求方法
     */
    private String getRequestMethod() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            return request.getMethod();
        }
        return "UNKNOWN";
    }

    /**
     * 获取操作URL
     */
    private String getOperUrl() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            return request.getRequestURI();
        }
        return "UNKNOWN";
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            // 如果是多级代理，取第一个IP
            if (ip != null && ip.length() > 15 && ip.indexOf(",") > 0) {
                ip = ip.substring(0, ip.indexOf(","));
            }
            return ip;
        }
        return "UNKNOWN";
    }
}
