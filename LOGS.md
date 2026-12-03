# LOGS.md — TP 13 : sorties console commentées

**Étudiant :** Mohamed Elhafed Kah — matricule ESP 251015

Sorties obtenues avec `mvn spring-boot:run` (mode console, profil par défaut).
Les lignes `=====>>>` viennent **uniquement des aspects** : aucune ligne de log n'est écrite dans les DAO ni dans les services.

Aspects actifs en mode console :

| Aspect | `@Order` | Rôle |
|---|---|---|
| `MyCloudLogAsyncAspect` | 1 | `@Before` « Logging to Cloud » |
| `MyDemoLoggingAspect` | 2 | `@Before` avec `JoinPoint`, `@AfterReturning`, `@AfterThrowing`, `@After`, `@Around` |
| `MyApiAnalyticsAspect` | 3 | `@Before` « API analytics » |

Les trois `@Before` utilisent le pointcut externalisé `TestAopExpressions.forDaoPackageNoGetterSetter()`.

---

## Ex. 5.1 — Premier `@Before`

Version intermédiaire de `MyDemoLoggingAspect` (remplacée ensuite par celle des Ex. 5.5–5.9), pointcut `execution(public void addAccount())` sans classe :

```
=====>>> Executing @Before advice on addAccount()
class com.test.aopdemo.dao.AccountDAO: Doing my DB work: adding an account

=====>>> Executing @Before advice on addAccount()
class com.test.aopdemo.dao.MembershipDAO: Doing stuff: adding a membership account
```

L'advice se déclenche **pour les deux DAO**, car le pointcut ne précise pas la classe. Même résultat que l'expression (b) ci-dessous.

---

## Ex. 5.2 — Wildcards (profil `wildcards`)

Commande : `mvn spring-boot:run -Dspring-boot.run.profiles=wildcards`. Chaque expression a son propre advice, qui affiche sa lettre :

```
=====>>> (a) -> AccountDAO.addAccount()
=====>>> (b) -> AccountDAO.addAccount()
=====>>> (c) -> AccountDAO.addAccount()
=====>>> (f) -> AccountDAO.addAccount()
=====>>> (g) -> AccountDAO.addAccount()
class com.test.aopdemo.dao.AccountDAO: Doing my DB work: adding an account
=====>>> (b) -> MembershipDAO.addAccount()
=====>>> (c) -> MembershipDAO.addAccount()
=====>>> (f) -> MembershipDAO.addAccount()
=====>>> (g) -> MembershipDAO.addAccount()
class com.test.aopdemo.dao.MembershipDAO: Doing stuff: adding a membership account
=====>>> (d) -> AccountDAO.addAccount(..)
=====>>> (e) -> AccountDAO.addAccount(..)
=====>>> (f) -> AccountDAO.addAccount(..)
=====>>> (g) -> AccountDAO.addAccount(..)
class com.test.aopdemo.dao.AccountDAO: Doing my DB work: adding an account Account{name='Ali', level='Platinum'}
=====>>> (g) -> AccountDAO.doWork()
class com.test.aopdemo.dao.AccountDAO: doWork()
=====>>> (c) -> MembershipDAO.addSillyMember()
=====>>> (f) -> MembershipDAO.addSillyMember()
=====>>> (g) -> MembershipDAO.addSillyMember()
class com.test.aopdemo.dao.MembershipDAO: Doing stuff: adding a silly member
=====>>> (g) -> AccountDAO.setName(..)
=====>>> (g) -> AccountDAO.getName()
=====>>> (g) -> AccountDAO.setServiceCode(..)
=====>>> (g) -> AccountDAO.getServiceCode()
=====>>> (e) -> AccountDAO.addAccount(..)          <- addAccount(Account, boolean)
=====>>> (f) -> AccountDAO.addAccount(..)
=====>>> (g) -> AccountDAO.addAccount(..)
=====>>> (g) -> AccountDAO.findAccounts(..)
```

Tableau de matching : voir RESPONSES.MD.

---

## Ex. 5.3 — Pointcut nommé

Version intermédiaire de `MyDemoLoggingAspect` : `@Pointcut forDaoPackage()` et deux `@Before("forDaoPackage()")` dans la même classe :

```
=====>>> Executing @Before advice on method

=====>>> Performing API analytics
class com.test.aopdemo.dao.AccountDAO: Doing my DB work: adding an account
```

**Deux advices** au même join point, pour une seule expression écrite une fois.

---

## Ex. 5.4 et 5.5 — Exclusion getters/setters et `@Order`

```
################ Ex. 5.1 a 5.5 : @Before, pointcuts, @Order ################

=====>>> Logging to Cloud in async fashion                 <- @Order(1)

=====>>> Executing @Before advice on method                <- @Order(2)
Method: void com.test.aopdemo.dao.AccountDAO.addAccount()

=====>>> Performing API analytics                          <- @Order(3)
class com.test.aopdemo.dao.AccountDAO: Doing my DB work: adding an account
...
=====>>> Logging to Cloud in async fashion

=====>>> Executing @Before advice on method
Method: boolean com.test.aopdemo.dao.AccountDAO.doWork()

=====>>> Performing API analytics
class com.test.aopdemo.dao.AccountDAO: doWork()
...
################ Ex. 5.4 : getters / setters exclus ################
class com.test.aopdemo.dao.AccountDAO: in setName()
class com.test.aopdemo.dao.AccountDAO: in getName()
class com.test.aopdemo.dao.AccountDAO: in setServiceCode()
class com.test.aopdemo.dao.AccountDAO: in getServiceCode()
```

- Ordre à l'entrée : **1 → 2 → 3** (Cloud, Logging, Analytics) pour chaque méthode.
- `addAccount(...)` et `doWork()` sont interceptés ; `getName()` / `setName()` **ne le sont pas** (aucune ligne `=====>>>`).

---

## Ex. 5.6 — Lecture du `JoinPoint`

Appel : `accountDAO.addAccount(new Account("Ali", "Platinum"), true)`

```
=====>>> Logging to Cloud in async fashion

=====>>> Executing @Before advice on method
Method: void com.test.aopdemo.dao.AccountDAO.addAccount(Account,boolean)
Account{name='Ali', level='Platinum'}
account name: Ali
account level: Platinum
true

=====>>> Performing API analytics
class com.test.aopdemo.dao.AccountDAO: Doing my DB work: adding an account Account{name='Ali', level='Platinum'}, vip=true
```

La signature, puis les deux arguments ; `instanceof Account theAccount` permet de lire le nom et le niveau.

---

## Ex. 5.7 / 5.8 — `@AfterReturning` + `@After` (`tripWire = false`)

```
=====>>> Logging to Cloud in async fashion

=====>>> Executing @Before advice on method
Method: List com.test.aopdemo.dao.AccountDAO.findAccounts(boolean)
false

=====>>> Performing API analytics

=====>>> @AfterReturning on method: AccountDAO.findAccounts(..)
=====>>> result is: [Account{name='John', ...}, Account{name='Madhu', ...}, Account{name='Luca', ...}]
=====>>> result (muté) : [Account{name='JOHN', ...}, Account{name='MADHU', ...}, Account{name='LUCA', ...}]

=====>>> @After (finally) on: AccountDAO.findAccounts(..)

Main program: [Account{name='JOHN', level='Silver'}, Account{name='MADHU', level='Platinum'}, Account{name='LUCA', level='Gold'}]
```

L'appelant reçoit les noms **en majuscules** : la liste a été mutée par l'advice. Ordre : `@Before` → `@AfterReturning` → `@After`.

## Ex. 5.8 — `@AfterThrowing` + `@After` (`tripWire = true`)

```
=====>>> Logging to Cloud in async fashion

=====>>> Executing @Before advice on method
Method: List com.test.aopdemo.dao.AccountDAO.findAccounts(boolean)
true

=====>>> Performing API analytics

=====>>> @AfterThrowing on: AccountDAO.findAccounts(..)
=====>>> The exception is: java.lang.RuntimeException: No soup for you!!!

=====>>> @After (finally) on: AccountDAO.findAccounts(..)

Main program: caught exception: java.lang.RuntimeException: No soup for you!!!
```

Ordre : `@Before` → `@AfterThrowing` → `@After`, puis l'exception **remonte** jusqu'à l'appelant (elle n'est pas avalée).

---

## Ex. 5.9 — `@Around`

La variante est choisie par la propriété `aop.fortune.mode` (`DEGRADE` par défaut, `RETHROW`, `SHORT_CIRCUIT`). La durée est mesurée avec `System.nanoTime()`.

**Mesure de durée (cas nominal) :**

```
=====>>> @Around on method: TrafficFortuneService.getFortune() (mode DEGRADE)
=====> Duration: 5.000542282 seconds

My fortune is: Expect heavy traffic this morning
```

**(A) Dégradation gracieuse** — `getFortune(true)` lève une exception :

```
=====>>> @Around on method: TrafficFortuneService.getFortune(..) (mode DEGRADE)
=====>>> caught: Major accident! Highway is closed!
=====> Duration: 4.48052E-4 seconds

My fortune is: Major accident! But no worries, your private AOP helicopter is on the way!
```

L'appelant reçoit la valeur de secours, **jamais l'exception**.

**(B) Re-lever après log** — `--aop.fortune.mode=RETHROW` :

```
=====>>> @Around on method: TrafficFortuneService.getFortune(..) (mode RETHROW)
=====>>> caught: Major accident! Highway is closed!
=====> Duration: 3.73422E-4 seconds

Main program: caught exception: java.lang.RuntimeException: Major accident! Highway is closed!
```

On journalise, puis l'appelant reçoit bien l'exception.

**Court-circuit** — `--aop.fortune.mode=SHORT_CIRCUIT` :

```
=====>>> @Around on method: TrafficFortuneService.getFortune() (mode SHORT_CIRCUIT)

My fortune is: Short-circuit: the real getFortune() was never called
```

Sans `proceed()`, la vraie méthode n'est **jamais exécutée** (pas d'attente de 5 s).

---

## Ex. 5.10 — Aspect traversant les 3 couches (profil `crud`)

Commande : `mvn spring-boot:run -Dspring-boot.run.profiles=crud`, puis `http://localhost:8080/employees/list`.

**GET `/employees/list` :**

```
=====>> in @Before: calling method: EmployeeController.listEmployees(..)
=====>> argument: {}
=====>> in @Before: calling method: EmployeeServiceImpl.findAll()
=====>> in @Before: calling method: EmployeeRepository.findAllByOrderByLastNameAsc()
=====>> in @AfterReturning: from method: EmployeeRepository.findAllByOrderByLastNameAsc()
=====>> result: [Employee{id=1, firstName='Leslie', lastName='Andrews', ...}, ..., Employee{id=5, firstName='Juan', lastName='Vega', ...}]
=====>> in @AfterReturning: from method: EmployeeServiceImpl.findAll()
=====>> result: [Employee{id=1, ...}, ..., Employee{id=5, ...}]
=====>> in @AfterReturning: from method: EmployeeController.listEmployees(..)
=====>> result: employees/list-employees
```

**POST `/employees/save` (ajout de « Mariem Sidi ») :**

```
=====>> in @Before: calling method: EmployeeController.saveEmployee(..)
=====>> argument: Employee{id=0, firstName='Mariem', lastName='Sidi', email='mariem@test.com'}
=====>> in @Before: calling method: EmployeeServiceImpl.save(..)
=====>> argument: Employee{id=0, firstName='Mariem', lastName='Sidi', email='mariem@test.com'}
=====>> in @Before: calling method: CrudRepository.save(..)
=====>> argument: Employee{id=0, firstName='Mariem', lastName='Sidi', email='mariem@test.com'}
=====>> in @AfterReturning: from method: CrudRepository.save(..)
=====>> result: Employee{id=6, firstName='Mariem', lastName='Sidi', email='mariem@test.com'}
=====>> in @AfterReturning: from method: EmployeeServiceImpl.save(..)
=====>> result: Employee{id=6, firstName='Mariem', lastName='Sidi', email='mariem@test.com'}
=====>> in @AfterReturning: from method: EmployeeController.saveEmployee(..)
=====>> result: redirect:/employees/list
```

La requête traverse **controller → service → dao** à l'aller, puis remonte dans l'ordre inverse, avec un seul aspect (`DemoLoggingAspect`) et **aucune ligne de log dans les classes métier**.
Pour tout désactiver, il suffit de retirer `@Component` de `DemoLoggingAspect`.

---

## Ex. 5.11 — Limite de l'appel interne

```
-- appel externe de methodA() :
=====>>> @Before on InternalCallService.methodA()
InternalCallService: in methodA()
-- appel externe de methodB() qui fait this.methodA() :
InternalCallService: in methodB(), calling this.methodA()
InternalCallService: in methodA()
```

Appelée de l'extérieur, `methodA()` déclenche l'advice. Appelée par `this.methodA()` depuis `methodB()`, **non** : l'appel ne passe pas par le proxy.
