# Atelier 10 — Programmation orientée aspect (Spring AOP)

## 1. Mise en place

- Dépendance ajoutée dans `pom.xml` : `spring-boot-starter-aop` (Spring AOP + AspectJ Weaver). Spring Boot active
  l'auto-proxy : pas besoin de `@EnableAspectJAutoProxy`.
- Classe ajoutée : `aspect/LoggingAspect.java` (`@Aspect` + `@Component`), qui journalise avec `@Slf4j`.
- Point de coupure unique : `execution(* tn.esprit.autoloc.service.*ServiceImpl.*(..))`, soit toutes les méthodes
  des 9 implémentations de service (`AgenceServiceImpl`, `ContratServiceImpl`, `VehiculeServiceImpl`...).
  Les services planifiés (`*SchedulerService`) ne sont pas concernés.

## 2. Advices appliqués

| Advice | Méthode | Moment d'exécution | Ce qui est journalisé |
|---|---|---|---|
| `@Before` | `avantMethode` | avant la méthode | nom de la méthode et arguments |
| `@AfterReturning` | `apresRetour` | après un retour normal | résultat (une liste est résumée par sa taille) |
| `@AfterThrowing` | `apresException` | après une exception | type et message de l'exception (niveau WARN) |
| `@After` | `apresMethode` | dans tous les cas, comme un `finally` | fin de la méthode |
| `@Around` | `mesurerDuree` | englobe l'appel (`proceed()`) | durée d'exécution en ms |

Ordre dans un même aspect : `@Around` (début) → `@Before` → méthode → `@AfterReturning` ou `@AfterThrowing` →
`@After` → `@Around` (fin). Dans le log, la ligne `@Around` arrive donc en dernier.

## 3. Code source de la classe ajoutée — `aspect/LoggingAspect.java`

```java
package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;

/**
 * Journalisation des méthodes de la couche service (classes {@code *ServiceImpl}).
 * <p>
 * Ordre d'exécution autour d'un appel : {@code @Around} (début) → {@code @Before} → méthode →
 * {@code @AfterReturning} ou {@code @AfterThrowing} → {@code @After} → {@code @Around} (fin).
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    /**
     * Point de coupure : toutes les méthodes des implémentations de service.
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*ServiceImpl.*(..))")
    public void methodesService() {
        // signature du point de coupure : pas de corps
    }

    @Before("methodesService()")
    public void avantMethode(JoinPoint joinPoint) {
        log.info("[@Before] Début de {} - arguments : {}", nomMethode(joinPoint), Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = "methodesService()", returning = "resultat")
    public void apresRetour(JoinPoint joinPoint, Object resultat) {
        log.info("[@AfterReturning] {} a retourné : {}", nomMethode(joinPoint), decrire(resultat));
    }

    @AfterThrowing(pointcut = "methodesService()", throwing = "exception")
    public void apresException(JoinPoint joinPoint, Exception exception) {
        log.warn("[@AfterThrowing] {} a levé {} : {}", nomMethode(joinPoint),
                exception.getClass().getSimpleName(), exception.getMessage());
    }

    /**
     * Exécuté dans tous les cas (succès ou exception), comme un bloc {@code finally}.
     */
    @After("methodesService()")
    public void apresMethode(JoinPoint joinPoint) {
        log.info("[@After] Fin de {}", nomMethode(joinPoint));
    }

    /**
     * Mesure la durée d'exécution ; l'exception éventuelle est relancée telle quelle.
     */
    @Around("methodesService()")
    public Object mesurerDuree(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            log.info("[@Around] {} exécutée en {} ms", nomMethode(joinPoint), System.currentTimeMillis() - debut);
        }
    }

    private static String nomMethode(JoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName() + "." + joinPoint.getSignature().getName();
    }

    /**
     * Une liste est résumée par sa taille, pour ne pas inonder le log.
     */
    private static String decrire(Object resultat) {
        if (resultat == null) {
            return "rien (void ou null)";
        }
        if (resultat instanceof Collection<?> collection) {
            return collection.size() + " élément(s)";
        }
        return resultat.toString();
    }
}
```

## 4. Affichage dans le log (exécution réelle sur MariaDB)

Appels : `GET /api/agences`, `GET /api/agences/999999` (404), `GET /api/contrats/echeance?heures=48`,
`GET /api/vehicules/1`.

```
00:38:13  INFO [@Before] Début de AgenceServiceImpl.findAll - arguments : []
00:38:13  INFO [@AfterReturning] AgenceServiceImpl.findAll a retourné : 12 élément(s)
00:38:13  INFO [@After] Fin de AgenceServiceImpl.findAll
00:38:13  INFO [@Around] AgenceServiceImpl.findAll exécutée en 69 ms
00:38:13  INFO [@Before] Début de AgenceServiceImpl.findById - arguments : [999999]
00:38:13  WARN [@AfterThrowing] AgenceServiceImpl.findById a levé ResourceNotFoundException : Agence introuvable avec l'identifiant 999999
00:38:13  INFO [@After] Fin de AgenceServiceImpl.findById
00:38:13  INFO [@Around] AgenceServiceImpl.findById exécutée en 9 ms
00:38:13  INFO [@Before] Début de ContratServiceImpl.findContratsArrivantAEcheance - arguments : [48]
00:38:13  INFO [@AfterReturning] ContratServiceImpl.findContratsArrivantAEcheance a retourné : 0 élément(s)
00:38:13  INFO [@After] Fin de ContratServiceImpl.findContratsArrivantAEcheance
00:38:13  INFO [@Around] ContratServiceImpl.findContratsArrivantAEcheance exécutée en 22 ms
00:38:13  INFO [@Before] Début de VehiculeServiceImpl.findById - arguments : [1]
00:38:13  INFO [@AfterReturning] VehiculeServiceImpl.findById a retourné : VehiculeDTO[idVehicule=1, immatriculation=TU407681885616, marque=Kia, modele=Picanto, ...]
00:38:13  INFO [@After] Fin de VehiculeServiceImpl.findById
00:38:13  INFO [@Around] VehiculeServiceImpl.findById exécutée en 9 ms
```

- Appel réussi : `@Before` → `@AfterReturning` → `@After` → `@Around`.
- Appel en échec (agence 999999) : `@Before` → `@AfterThrowing` (WARN) → `@After` → `@Around` ; pas de
  `@AfterReturning`. L'exception continue ensuite vers `GlobalExceptionHandler`, qui répond 404.

## 5. Test

`src/test/java/tn/esprit/autoloc/aspect/LoggingAspectTest.java` appelle `IAgenceService` (H2) et vérifie dans la
sortie capturée (`OutputCaptureExtension`) les lignes de chaque advice, pour un appel réussi et pour un appel en échec.

Captures d'écran à fournir : la console IntelliJ après quelques appels Postman/Swagger (succès + 404), et ce fichier
de classe.
