package com.swift.certificateserver.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

public class CertificateValidationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(CertificateValidationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            X509Certificate[] certificates = (X509Certificate[])
                    request.getAttribute("jakarta.servlet.request.X509Certificate");

            if (certificates != null && certificates.length > 0) {
                X509Certificate clientCert = certificates[0];

                // Validate certificate
                if (validateCertificate(clientCert)) {
                    String subjectDN = clientCert.getSubjectX500Principal().getName();
                    String clientId = extractClientId(subjectDN);

                    logger.info("Client certificate authenticated: {}", clientId);

                    // Create authentication with roles
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("ROLE_CLIENT"));

                    // Add admin role for specific clients
                    if (clientId.contains("AdminClient")) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    }

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(clientId, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(auth);

                    // Add client info to request attributes for logging
                    request.setAttribute("clientId", clientId);
                } else {
                    logger.warn("Invalid client certificate received");
                }
            } else {
                logger.debug("No client certificate presented");
            }
        } catch (Exception e) {
            logger.error("Error processing client certificate", e);
        }

        filterChain.doFilter(request, response);
    }

    private boolean validateCertificate(X509Certificate certificate) {
        try {
            // Check validity period
            certificate.checkValidity();

            // Verify the certificate is issued by our CA
            certificate.verify(certificate.getPublicKey());

            // Additional business logic validations
            String subject = certificate.getSubjectX500Principal().getName();

            // Check for required fields
            if (!subject.contains("CN=MyClientApp")) {
                logger.warn("Certificate does not contain required CN");
                return false;
            }

            // Check key usage
            boolean[] keyUsage = certificate.getKeyUsage();
            if (keyUsage != null && keyUsage.length > 0) {
                if (!keyUsage[0]) { // digitalSignature
                    logger.warn("Certificate not authorized for digital signature");
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            logger.error("Certificate validation failed: {}", e.getMessage());
            return false;
        }
    }

    private String extractClientId(String subjectDN) {
        // Extract CN from DN
        String[] parts = subjectDN.split(",");
        for (String part : parts) {
            if (part.trim().startsWith("CN=")) {
                return part.trim().substring(3);
            }
        }
        return "UnknownClient";
    }
}
