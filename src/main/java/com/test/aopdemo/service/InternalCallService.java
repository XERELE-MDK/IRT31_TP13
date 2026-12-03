package com.test.aopdemo.service;

import org.springframework.stereotype.Service;

@Service
public class InternalCallService {

    public void methodA() {
        System.out.println(getClass().getSimpleName() + ": in methodA()");
    }

    public void methodB() {
        System.out.println(getClass().getSimpleName() + ": in methodB(), calling this.methodA()");
        this.methodA();
    }
}
