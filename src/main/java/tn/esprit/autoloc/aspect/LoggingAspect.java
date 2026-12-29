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
