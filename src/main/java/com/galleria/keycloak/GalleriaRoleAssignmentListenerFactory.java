package com.galleria.keycloak;

import org.keycloak.Config;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventListenerProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

/**
 * Factory for creating instances of {@link GalleriaRoleAssignmentListener}.
 */
public class GalleriaRoleAssignmentListenerFactory implements EventListenerProviderFactory {
    
    private static final String PROVIDER_ID = "galleria-role-assignment";
    
    @Override
    public EventListenerProvider create(KeycloakSession session) {
        return new GalleriaRoleAssignmentListener(session);
    }
    
    @Override
    public void init(Config.Scope config) {
        // No initialization needed
    }
    
    @Override
    public void postInit(KeycloakSessionFactory factory) {
        // No post-initialization needed
    }
    
    @Override
    public void close() {
        // No resources to close
    }
    
    @Override
    public String getId() {
        return PROVIDER_ID;
    }
}
