package com.test.aopdemo.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class DemoLoggingAspect {

    private final Logger myLogger = Logger.getLogger(getClass().getName());

    @Pointcut("execution(* com.test.aopdemo.crud.controller.*.*(..))")
    private void forControllerPackage() {}

    @Pointcut("execution(* com.test.aopdemo.crud.service.*.*(..))")
    private void forServicePackage() {}

    @Pointcut("execution(* com.test.aopdemo.crud.dao.*.*(..))")
    private void forDaoPackage() {}

    @Pointcut("forControllerPackage() || forServicePackage() || forDaoPackage()")
    private void forAppFlow() {}

    @Before("forAppFlow()")
    public void before(JoinPoint theJoinPoint) {
        String theMethod = theJoinPoint.getSignature().toShortString();
        myLogger.info("=====>> in @Before: calling method: " + theMethod);
        for (Object tempArg : theJoinPoint.getArgs()) {
            myLogger.info("=====>> argument: " + tempArg);
        }
    }

    @AfterReturning(pointcut = "forAppFlow()", returning = "theResult")
    public void afterReturning(JoinPoint theJoinPoint, Object theResult) {
        String theMethod = theJoinPoint.getSignature().toShortString();
        myLogger.info("=====>> in @AfterReturning: from method: " + theMethod);
        myLogger.info("=====>> result: " + theResult);
    }
}
