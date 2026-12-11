package tn.esprit.autoloc.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class ServiceLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Pointcut("execution(public * tn.esprit.autoloc.service..*ServiceImpl.*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        log.info("[AOP][BEFORE] Début de {}", joinPoint.getSignature().toShortString());
    }

    @Around("serviceMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
            log.info("[AOP][AROUND] {} exécutée en {} ms",
                    joinPoint.getSignature().toShortString(), durationMs);
        }
    }

    @AfterReturning("serviceMethods()")
    public void logSuccessfulExecution(JoinPoint joinPoint) {
        log.info("[AOP][AFTER_RETURNING] Succès de {}",
                joinPoint.getSignature().toShortString());
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logExecutionFailure(JoinPoint joinPoint, Throwable exception) {
        log.error("[AOP][AFTER_THROWING] Échec de {}",
                joinPoint.getSignature().toShortString(), exception);
    }

    @After("serviceMethods()")
    public void logMethodExit(JoinPoint joinPoint) {
        log.info("[AOP][AFTER] Fin de {}", joinPoint.getSignature().toShortString());
    }
}
