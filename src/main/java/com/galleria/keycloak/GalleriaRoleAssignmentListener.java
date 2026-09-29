package com.galleria.keycloak;

import org.jboss.logging.Logger;
import org.keycloak.events.Event;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.RoleModel;
import org.keycloak.models.UserModel;

/**
 * Galleria-specific event listener that assigns the 'consulta' role
 * to users after email verification during registration.
 * 
 * <p>This listener activates only on VERIFY_EMAIL events and ensures
 * new users receive minimal read-only permissions.</p>
 */
public class GalleriaRoleAssignmentListener implements EventListenerProvider {
    
    private static final Logger log = Logger.getLogger(GalleriaRoleAssignmentListener.class);
    private static final String CONSULTA_ROLE = "consulta";
    
    private final KeycloakSession session;
    
    public GalleriaRoleAssignmentListener(KeycloakSession session) {
        this.session = session;
    }
    
    @Override
    public void onEvent(Event event) {
        // Only process VERIFY_EMAIL events
        if (event.getType() != EventType.VERIFY_EMAIL) {
            return;
        }
        
        try {
            RealmModel realm = session.realms().getRealm(event.getRealmId());
            if (realm == null) {
                log.warnf("Realm not found: %s", event.getRealmId());
                return;
            }
            
            UserModel user = session.users().getUserById(realm, event.getUserId());
            if (user == null) {
                log.warnf("User not found: %s", event.getUserId());
                return;
            }
            
            // Check if user already has the role
            RoleModel consultaRole = realm.getRole(CONSULTA_ROLE);
            if (consultaRole == null) {
                log.warnf("Role '%s' not found in realm '%s'", CONSULTA_ROLE, realm.getName());
                return;
            }
            
            if (user.hasRole(consultaRole)) {
                log.debugf("User %s already has role %s", user.getUsername(), CONSULTA_ROLE);
                return;
            }
            
            // Assign consulta role
            user.grantRole(consultaRole);
            log.infof("Assigned role '%s' to user %s after email verification", 
                     CONSULTA_ROLE, user.getUsername());
                     
        } catch (Exception e) {
            log.errorf(e, "Failed to assign role after email verification for user %s", 
                      event.getUserId());
        }
    }
    
    @Override
    public void onEvent(AdminEvent adminEvent, boolean includeRepresentation) {
        // No admin event processing needed
    }
    
    @Override
    public void close() {
        // No resources to close
    }
}
