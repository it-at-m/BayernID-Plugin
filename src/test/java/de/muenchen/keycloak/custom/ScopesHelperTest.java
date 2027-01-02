package de.muenchen.keycloak.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import org.keycloak.models.ClientModel;
import org.keycloak.models.ClientScopeModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakContext;
import org.junit.jupiter.api.Test;

class ScopesHelperTest {

    @Test
    void stripScopesRemovesSuffixes() {
        List<String> result = ScopesHelper.stripScopes(List.of("foo_oidc", "bar_saml", "baz"));
        assertEquals(List.of("foo", "bar", "baz"), result);
    }

    @Test
    void stripScopesNullReturnsNull() {
        assertNull(ScopesHelper.stripScopes(null));
    }

    @Test
    void getClientScopesAggregates() {
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        ClientModel client = mock(ClientModel.class);
        when(session.getContext()).thenReturn(ctx);
        when(ctx.getClient()).thenReturn(client);
        ClientScopeModel s1 = mock(ClientScopeModel.class);
        ClientScopeModel s2 = mock(ClientScopeModel.class);
        when(client.getClientScopes(true)).thenReturn(Map.of("a_oidc", s1));
        when(client.getClientScopes(false)).thenReturn(Map.of("b_saml", s2));
        List<String> scopes = ScopesHelper.getClientScopes(session);
        assertEquals(2, scopes.size());
    }

    @Test
    void getClientScopesNullClientReturnsNull() {
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        when(session.getContext()).thenReturn(ctx);
        when(ctx.getClient()).thenReturn(null);
        assertNull(ScopesHelper.getClientScopes(session));
    }
}
