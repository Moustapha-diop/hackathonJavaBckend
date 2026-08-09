package com.hackathon.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

/**
 * Enregistre automatiquement le "springSecurityFilterChain" (DelegatingFilterProxy)
 * devant le DispatcherServlet. Obligatoire car on est en Spring Core (pas de Boot
 * qui le ferait automatiquement).
 */
public class SecurityInitializer extends AbstractSecurityWebApplicationInitializer {
}
