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

/** Journalise les appels aux methodes des services (classes *ServiceImpl). */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /** Toutes les methodes des classes du package service dont le nom finit par ServiceImpl. */
    @Pointcut("execution(* tn.esprit.autoloc.service.*ServiceImpl.*(..))")
    public void methodesDesServices() {
        // Le corps reste vide : la methode sert seulement a nommer le pointcut
    }

    @Before("methodesDesServices()")
    public void avant(JoinPoint jp) {
        log.info("[AOP] BEFORE          -> {}", jp.getSignature().toShortString());
    }

    /** Toujours execute, que la methode reussisse ou echoue. */
    @After("methodesDesServices()")
    public void apres(JoinPoint jp) {
        log.info("[AOP] AFTER           -> {}", jp.getSignature().toShortString());
    }

    /** Execute seulement si la methode se termine sans erreur. */
    @AfterReturning("methodesDesServices()")
    public void apresSucces(JoinPoint jp) {
        log.info("[AOP] AFTER RETURNING -> {}", jp.getSignature().toShortString());
    }

    /** Execute seulement si la methode leve une exception. */
    @AfterThrowing(pointcut = "methodesDesServices()", throwing = "ex")
    public void apresErreur(JoinPoint jp, Exception ex) {
        log.error("[AOP] AFTER THROWING  -> {} : {}", jp.getSignature().toShortString(), ex.getMessage());
    }

    /** Entoure la methode : mesure sa duree. L'exception eventuelle est relancee telle quelle. */
    @Around("methodesDesServices()")
    public Object autour(ProceedingJoinPoint pjp) throws Throwable {
        String methode = pjp.getSignature().toShortString();
        long debut = System.nanoTime();
        log.info("[AOP] AROUND (debut)  -> {}", methode);
        try {
            return pjp.proceed();
        } finally {
            log.info("[AOP] AROUND (fin)    -> {} en {} ms", methode, (System.nanoTime() - debut) / 1_000_000);
        }
    }
}
