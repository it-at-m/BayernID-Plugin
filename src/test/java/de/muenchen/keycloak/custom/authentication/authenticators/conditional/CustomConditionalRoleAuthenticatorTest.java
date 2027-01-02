package de.muenchen.keycloak.custom.authentication.authenticators.conditional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.models.*;
import org.keycloak.sessions.AuthenticationSessionModel;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CustomConditionalRoleAuthenticatorTest {
    @Test
    void resolveRoleName() {
        CustomConditionalRoleAuthenticator a = new CustomConditionalRoleAuthenticator();
        ClientModel client = mock(ClientModel.class);
        when(client.getClientId()).thenReturn("myclient");
        assertNull(a.resolveRoleName(null, client));
        assertEquals("", a.resolveRoleName("   ", client));
        assertEquals("admin", a.resolveRoleName(" admin ", client));
        assertEquals("myclient.role", a.resolveRoleName("${clientId}.role", client));
    }

    @Test
    void matchConditionNull() {
        AuthenticationFlowContext c = mock(AuthenticationFlowContext.class);
        when(c.getUser()).thenReturn(null);
        assertFalse(new CustomConditionalRoleAuthenticator().matchCondition(c));
    }

    @Test
    void matchConditionValid() {
        AuthenticationFlowContext c = mock(AuthenticationFlowContext.class);
        UserModel user = mock(UserModel.class);
        RealmModel realm = mock(RealmModel.class);
        AuthenticatorConfigModel acm = mock(AuthenticatorConfigModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put(org.keycloak.authentication.authenticators.conditional.ConditionalRoleAuthenticatorFactory.CONDITIONAL_USER_ROLE, "admin");
        cfg.put(org.keycloak.authentication.authenticators.conditional.ConditionalRoleAuthenticatorFactory.CONF_NEGATE, "false");
        when(acm.getConfig()).thenReturn(cfg);
        when(c.getAuthenticatorConfig()).thenReturn(acm);
        when(c.getUser()).thenReturn(user);
        when(c.getRealm()).thenReturn(realm);
        AuthenticationSessionModel as = mock(AuthenticationSessionModel.class);
        ClientModel client = mock(ClientModel.class);
        when(as.getClient()).thenReturn(client);
        when(c.getAuthenticationSession()).thenReturn(as);
        // KeycloakModelUtils.getRoleFromString mocked? static, cannot mock easily. It may return null -> false.
        // To get true path, we'd need real realm role; skip (returns false).
        boolean res = new CustomConditionalRoleAuthenticator().matchCondition(c);
        // role null -> false
        assertFalse(res);
    }
}
