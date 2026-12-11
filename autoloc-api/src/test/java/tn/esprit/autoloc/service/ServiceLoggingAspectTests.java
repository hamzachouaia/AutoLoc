package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.esprit.autoloc.config.AopConfig;
import tn.esprit.autoloc.config.ServiceLoggingAspect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceLoggingAspectTests {

    @Test
    void appliesAdviceToServiceMethodsAndPreservesResultsAndExceptions() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
                AopConfig.class, ServiceLoggingAspect.class, TestServiceConfiguration.class)) {
            TestServiceImpl service = context.getBean(TestServiceImpl.class);

            assertTrue(AopUtils.isAopProxy(service));
            assertEquals("ok", service.succeed());
            assertThrows(IllegalStateException.class, service::fail);
        }
    }

    @Configuration
    static class TestServiceConfiguration {
        @Bean
        TestServiceImpl testService() {
            return new TestServiceImpl();
        }
    }

    static class TestServiceImpl {
        public String succeed() {
            return "ok";
        }

        public void fail() {
            throw new IllegalStateException("expected test exception");
        }
    }
}
