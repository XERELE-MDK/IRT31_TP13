package com.test.aopdemo.aspect;

import com.test.aopdemo.Account;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Aspect
@Component
@Order(2)
public class MyDemoLoggingAspect {

    public enum FortuneMode { DEGRADE, RETHROW, SHORT_CIRCUIT }

    @Value("${aop.fortune.mode:DEGRADE}")
    private FortuneMode fortuneMode;

    @Before("com.test.aopdemo.aspect.TestAopExpressions.forDaoPackageNoGetterSetter()")
    public void beforeAddAccountAdvice(JoinPoint theJoinPoint) {
        System.out.println("\n=====>>> Executing @Before advice on method");

        MethodSignature methodSignature = (MethodSignature) theJoinPoint.getSignature();
        System.out.println("Method: " + methodSignature);

        Object[] args = theJoinPoint.getArgs();
        for (Object tempArg : args) {
            System.out.println(tempArg);
            if (tempArg instanceof Account theAccount) {
                System.out.println("account name: " + theAccount.getName());
                System.out.println("account level: " + theAccount.getLevel());
            }
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.test.aopdemo.dao.AccountDAO.findAccounts(..))",
            returning = "result")
    public void afterReturningFindAccountsAdvice(JoinPoint theJoinPoint, List<Account> result) {
        String method = theJoinPoint.getSignature().toShortString();
        System.out.println("\n=====>>> @AfterReturning on method: " + method);
        System.out.println("=====>>> result is: " + result);

        convertAccountNamesToUpperCase(result);
        System.out.println("=====>>> result (muté) : " + result);
    }

    private void convertAccountNamesToUpperCase(List<Account> result) {
        for (Account tempAccount : result) {
            tempAccount.setName(tempAccount.getName().toUpperCase());
        }
    }

    @AfterThrowing(
            pointcut = "execution(* com.test.aopdemo.dao.AccountDAO.findAccounts(..))",
            throwing = "theExc")
    public void afterThrowingFindAccountsAdvice(JoinPoint theJoinPoint, Throwable theExc) {
        System.out.println("\n=====>>> @AfterThrowing on: " + theJoinPoint.getSignature().toShortString());
        System.out.println("=====>>> The exception is: " + theExc);
    }

    @After("execution(* com.test.aopdemo.dao.AccountDAO.findAccounts(..))")
    public void afterFinallyFindAccountsAdvice(JoinPoint theJoinPoint) {
        System.out.println("\n=====>>> @After (finally) on: " + theJoinPoint.getSignature().toShortString());
    }

    @Around("execution(* com.test.aopdemo.service.*.getFortune(..))")
    public Object aroundGetFortune(ProceedingJoinPoint theProceedingJoinPoint) throws Throwable {
        String method = theProceedingJoinPoint.getSignature().toShortString();
        System.out.println("\n=====>>> @Around on method: " + method + " (mode " + fortuneMode + ")");

        long begin = System.nanoTime();

        Object result;
        if (fortuneMode == FortuneMode.SHORT_CIRCUIT) {
            result = "Short-circuit: the real getFortune() was never called";
        } else {
            try {
                result = theProceedingJoinPoint.proceed();
            } catch (Exception exc) {
                System.out.println("=====>>> caught: " + exc.getMessage());
                if (fortuneMode == FortuneMode.RETHROW) {
                    throw exc;
                }
                result = "Major accident! But no worries, your private AOP helicopter is on the way!";
            } finally {
                long duration = System.nanoTime() - begin;
                System.out.println("=====> Duration: " + duration / 1_000_000_000.0 + " seconds");
            }
        }
        return result;
    }

    @Before("execution(* com.test.aopdemo.service.InternalCallService.methodA())")
    public void beforeMethodA(JoinPoint theJoinPoint) {
        System.out.println("=====>>> @Before on " + theJoinPoint.getSignature().toShortString());
    }
}
