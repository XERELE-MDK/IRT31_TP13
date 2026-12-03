# REPONSES.md — TP 13 : AOP (Programmation Orientée Aspect)

**Étudiant :** Mohamed Elhafed Kah — matricule ESP 251015
**Module :** Spring Boot 4 — Spring AOP (JDK 25)

---

## Exercice 5.2 — Tableau de matching

Obtenu en lançant l'application avec le profil `wildcards` (aspect `WildcardDemoAspect`, un advice par expression). Détail dans LOGS.md.

| Méthode appelée | (a) | (b) | (c) | (d) | (e) | (f) | (g) |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `AccountDAO.addAccount()` | ✅ | ✅ | ✅ | | | ✅ | ✅ |
| `MembershipDAO.addAccount()` | | ✅ | ✅ | | | ✅ | ✅ |
| `AccountDAO.addAccount(Account)` | | | | ✅ | ✅ | ✅ | ✅ |
| `AccountDAO.addAccount(Account, boolean)` | | | | | ✅ | ✅ | ✅ |
| `MembershipDAO.addSillyMember()` (retourne `boolean`) | | | ✅ | | | ✅ | ✅ |
| `AccountDAO.doWork()` | | | | | | | ✅ |
| `AccountDAO.findAccounts(boolean)` | | | | | | | ✅ |
| getters / setters de `AccountDAO` | | | | | | | ✅ |

- (a) : seule la classe `AccountDAO` est visée.
- (b) : `public void` obligatoire → `addSillyMember()` (retourne `boolean`) ne matche pas.
- (c) : `*` en retour → `addSillyMember()` matche aussi.
- (d) : exactement un `Account`.
- (e) : un `Account` d'abord, puis 0 ou plusieurs paramètres.
- (f) : tout `add*`, peu importe les paramètres.
- (g) : toutes les méthodes du package `dao`, getters/setters compris.

---

## Exercice 5.11 — L'AOP est partout

| Annotation | Advice équivalent | Moment |
|---|---|---|
| `@Transactional` | `@Around` | `BEGIN` **avant** `proceed()` ; `COMMIT` **après** si succès, `ROLLBACK` si exception. |
| `@PreAuthorize("hasRole('ADMIN')")` | `@Before` (ou `@Around`) | Vérification **avant** `proceed()` ; si refus, exception et la méthode n'est pas appelée. |
| `@Cacheable("employees")` | `@Around` | **Avant** : si la valeur est en cache, on la renvoie **sans appeler** `proceed()`. Sinon on appelle `proceed()` et on stocke le résultat **après**. |

**Limite de l'appel interne (vérifiée) :** dans `InternalCallService`, `methodB()` appelle `this.methodA()`. L'advice sur `methodA()` se déclenche lors d'un appel externe, mais **pas** lors de l'appel interne (voir LOGS.md, Ex. 5.11).

---

## Questions de compréhension

### 1. Cross-cutting concern

C'est un traitement **technique** qu'on retrouve dans beaucoup de méthodes, sans lien avec le métier.
Exemples : **logging**, **sécurité**, **transactions** (aussi : cache, mesure de durée).
L'AOP l'écrit **une seule fois** dans un aspect au lieu de le copier dans chaque méthode → respect du DRY.

### 2. `@Aspect` + `@Component`

- `@Aspect` dit que la classe contient des advices.
- `@Component` en fait un **bean Spring** ; Spring n'applique que les aspects qu'il gère.

Sans `@Component`, l'aspect n'est jamais détecté : **aucun advice ne s'exécute** (et aucune erreur).

### 3. `..` dans les paramètres vs dans un package

- Paramètres `(..)` : **0 ou plusieurs arguments** de n'importe quel type.
- Package `com.test..` : le package **et tous ses sous-packages**.

### 4. Ordre des advices

- **Succès :** `@Around` (avant) → `@Before` → méthode → `@AfterReturning` → `@After` → `@Around` (après).
- **Échec :** `@Around` (avant) → `@Before` → méthode → `@AfterThrowing` → `@After` → l'exception remonte à `@Around` puis à l'appelant.

### 5. `@AfterReturning` peut-il remplacer le résultat ?

- **Remplacer : non.** L'advice ne renvoie rien, l'appelant reçoit toujours l'objet d'origine.
- **Muter : oui.** On reçoit une référence vers l'objet, on peut le modifier (ex. noms en majuscules, Ex. 5.7).

Pour vraiment **remplacer** la valeur : **`@Around`** (on renvoie ce qu'on veut).

### 6. `JoinPoint` vs `ProceedingJoinPoint`

- `JoinPoint` : donne des **infos** sur l'appel (signature, arguments, cible).
- `ProceedingJoinPoint` : pareil **plus `proceed()`**, utilisé seulement dans `@Around`.

`proceed()` **exécute la vraie méthode** et renvoie son résultat. Si on ne l'appelle pas, la méthode n'est pas exécutée.

### 7. Pourquoi `@Transactional` est de l'AOP ?

Spring met un **proxy** autour du bean : il ouvre la transaction avant l'appel, puis fait commit ou rollback après. C'est un **`@Around`** fourni par Spring.

### 8. Appel interne `this.methode()`

**Non**, l'advice ne se déclenche pas.
L'AOP passe par le **proxy** ; `this` désigne l'objet réel, donc l'appel ne passe pas par le proxy.
Contournements : mettre la méthode dans **un autre bean** et l'injecter (le plus simple), ou s'injecter soi-même (`@Lazy`), ou passer à AspectJ (tissage du bytecode).
