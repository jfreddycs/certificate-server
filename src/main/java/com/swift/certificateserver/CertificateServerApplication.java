package com.swift.certificateserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.security.Security;
import java.time.LocalDateTime;

@SpringBootApplication
public class CertificateServerApplication {

    private static final Logger logger = LoggerFactory.getLogger(CertificateServerApplication.class);

    public static void main(String[] args) {
        // Set stronger security providers
        Security.setProperty("jdk.tls.disabledAlgorithms",
                "SSLv3, TLSv1, TLSv1.1, RC4, DES, MD5withRSA, DH keySize < 1024, EC keySize < 224, 3DES_EDE_CBC, anon, NULL");
        Security.setProperty("jdk.certpath.disabledAlgorithms", "MD2, MD5, SHA1 jdkCA & usage TLSServer");

        SpringApplication.run(CertificateServerApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("=========================================");
        logger.info("Certificate Server Application Started!");
        logger.info("Time: {}", LocalDateTime.now());
        logger.info("Server URL: https://localhost:8443/api");
        logger.info("Health Check: https://localhost:8443/api/manage/healthcheck");
        logger.info("Actuator: http://localhost:8444/manage");
        logger.info("=========================================");
    }
}
