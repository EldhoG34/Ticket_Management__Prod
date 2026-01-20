package com.Project.Service_Management.Aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    // Pointcut for all methods in Controller.User package
    @Pointcut("execution(* com.Project.Service_Management.Controller.User.*.*(..))")
    public void controllerUserMethods() {}

    // Pointcut for all methods in Service package
    @Pointcut("execution(* com.Project.Service_Management.Service.*.*(..))")
    public void serviceLayerMethods() {}

    // Exclude toString, equals, hashCode to avoid recursion
    @Pointcut("execution(* toString()) || execution(* equals(..)) || execution(* hashCode())")
    public void excludedMethods() {}

    // Exclude Spring framework methods
    @Pointcut("within(org.springframework..*) || within(org.aspectj..*)")
    public void springFrameworkMethods() {}

    // Combined pointcut: include our methods but exclude problematic ones
    @Pointcut("(controllerUserMethods() || serviceLayerMethods()) && !excludedMethods() && !springFrameworkMethods()")
    public void loggableMethods() {}

    // Log before method execution
    @Before("loggableMethods()")
    public void logUserMethods(JoinPoint joinPoint) {
        try {
            String className = joinPoint.getSignature().getDeclaringTypeName();
            String methodName = joinPoint.getSignature().getName();
            Object[] args = joinPoint.getArgs();
            
            // Safely format arguments without calling toString() on complex objects
            String argsString = formatArguments(args);
            
            log.info("==> Entering: {}.{}() with arguments: {}", 
                    className, methodName, argsString);
        } catch (Exception e) {
            // Don't let logging errors break the application
            // Just log a simple message without processing arguments
            log.debug("Error in logging aspect: {}", e.getMessage());
        }
    }

    /**
     * Safely format arguments to avoid infinite recursion
     * Only shows simple types and object class names, not full toString()
     */
    private String formatArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            
            Object arg = args[i];
            if (arg == null) {
                sb.append("null");
            } else if (arg instanceof String || arg instanceof Number || arg instanceof Boolean) {
                // Safe to call toString() on primitives and wrappers
                sb.append(arg.toString());
            } else {
                // For complex objects, just show the class name and hash
                sb.append(arg.getClass().getSimpleName())
                  .append("@")
                  .append(Integer.toHexString(arg.hashCode()));
            }
        }
        sb.append("]");
        return sb.toString();
    }
}