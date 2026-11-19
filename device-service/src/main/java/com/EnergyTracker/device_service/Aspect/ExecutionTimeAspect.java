package com.EnergyTracker.device_service.Aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@Slf4j
public class ExecutionTimeAspect {

    @Pointcut("execution(* com.EnergyTracker.device_service.Controller.*.*(..))")
    public void controllerMethod(){

    }

    @Around("controllerMethod()")
    public Object controllerMethodAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startTime = System.nanoTime();

        try{
            return proceedingJoinPoint.proceed();
        }
        finally {
            long endTime = System.nanoTime();
            long durationNs = endTime - startTime;
            long durationMs = TimeUnit.NANOSECONDS.toMillis(durationNs);
            String signature = proceedingJoinPoint.getSignature().toString();
            log.info("Controller method {} executed in {} ms",signature, durationMs);
        }
    }
}
