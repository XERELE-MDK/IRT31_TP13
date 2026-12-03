package com.test.aopdemo;

import com.test.aopdemo.dao.AccountDAO;
import com.test.aopdemo.dao.MembershipDAO;
import com.test.aopdemo.service.InternalCallService;
import com.test.aopdemo.service.TrafficFortuneService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.util.List;

@SpringBootApplication
public class AopdemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopdemoApplication.class, args);
    }

    @Bean
    @Profile("!crud & !test")
    public CommandLineRunner commandLineRunner(AccountDAO accountDAO,
                                               MembershipDAO membershipDAO,
                                               TrafficFortuneService fortuneService,
                                               InternalCallService internalCallService) {
        return runner -> {
            demoBeforeAdvice(accountDAO, membershipDAO);
            demoGetterSetter(accountDAO);
            demoJoinPoint(accountDAO);
            demoAfterReturning(accountDAO);
            demoAfterThrowing(accountDAO);
            demoAround(fortuneService);
            demoInternalCall(internalCallService);
        };
    }

    private void title(String text) {
        System.out.println("\n################ " + text + " ################");
    }

    private void demoBeforeAdvice(AccountDAO accountDAO, MembershipDAO membershipDAO) {
        title("Ex. 5.1 a 5.5 : @Before, pointcuts, @Order");
        accountDAO.addAccount();
        membershipDAO.addAccount();
        accountDAO.addAccount(new Account("Ali", "Platinum"));
        accountDAO.doWork();
        membershipDAO.addSillyMember();
    }

    private void demoGetterSetter(AccountDAO accountDAO) {
        title("Ex. 5.4 : getters / setters exclus");
        accountDAO.setName("foo");
        accountDAO.getName();
        accountDAO.setServiceCode("silver");
        accountDAO.getServiceCode();
    }

    private void demoJoinPoint(AccountDAO accountDAO) {
        title("Ex. 5.6 : JoinPoint");
        accountDAO.addAccount(new Account("Ali", "Platinum"), true);
    }

    private void demoAfterReturning(AccountDAO accountDAO) {
        title("Ex. 5.7 / 5.8 : @AfterReturning + @After (tripWire = false)");
        List<Account> theAccounts = accountDAO.findAccounts(false);
        System.out.println("\nMain program: " + theAccounts);
    }

    private void demoAfterThrowing(AccountDAO accountDAO) {
        title("Ex. 5.8 : @AfterThrowing + @After (tripWire = true)");
        try {
            accountDAO.findAccounts(true);
        } catch (Exception exc) {
            System.out.println("\nMain program: caught exception: " + exc);
        }
    }

    private void demoAround(TrafficFortuneService fortuneService) {
        title("Ex. 5.9 : @Around, appel nominal");
        System.out.println("\nMy fortune is: " + fortuneService.getFortune());

        title("Ex. 5.9 : @Around, appel qui leve une exception");
        try {
            System.out.println("\nMy fortune is: " + fortuneService.getFortune(true));
        } catch (Exception exc) {
            System.out.println("\nMain program: caught exception: " + exc);
        }
    }

    private void demoInternalCall(InternalCallService internalCallService) {
        title("Ex. 5.11 : limite de l'appel interne");
        System.out.println("-- appel externe de methodA() :");
        internalCallService.methodA();
        System.out.println("-- appel externe de methodB() qui fait this.methodA() :");
        internalCallService.methodB();
    }
}
