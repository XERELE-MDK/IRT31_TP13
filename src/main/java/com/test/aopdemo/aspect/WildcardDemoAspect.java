package com.test.aopdemo.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Profile("wildcards")
public class WildcardDemoAspect {

    private void log(String expression, JoinPoint joinPoint) {
        System.out.println("=====>>> " + expression + " -> " + joinPoint.getSignature().toShortString());
    }

    @Before("execution(public void com.test.aopdemo.dao.AccountDAO.addAccount())")
    public void a(JoinPoint jp) { log("(a)", jp); }

    @Before("execution(public void add*())")
    public void b(JoinPoint jp) { log("(b)", jp); }

    @Before("execution(* add*())")
    public void c(JoinPoint jp) { log("(c)", jp); }

    @Before("execution(* add*(com.test.aopdemo.Account))")
    public void d(JoinPoint jp) { log("(d)", jp); }

    @Before("execution(* add*(com.test.aopdemo.Account, ..))")
    public void e(JoinPoint jp) { log("(e)", jp); }

    @Before("execution(* add*(..))")
    public void f(JoinPoint jp) { log("(f)", jp); }

    @Before("execution(* com.test.aopdemo.dao.*.*(..))")
    public void g(JoinPoint jp) { log("(g)", jp); }
}
