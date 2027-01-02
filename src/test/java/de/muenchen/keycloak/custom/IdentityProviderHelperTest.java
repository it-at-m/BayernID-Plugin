package de.muenchen.keycloak.custom;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.config.domain.IDP;
import de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider;
import java.util.List;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakContext;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.junit.jupiter.api.Test;

class IdentityProviderHelperTest {

    private BayernIdConfigProvider configProvider(KeycloakSession session, IDP idp) {
        BayernIdConfigProvider cp = mock(BayernIdConfigProvider.class);
        when(session.getProvider(BayernIdConfigProvider.class)).thenReturn(cp);
        when(cp.findIDPByAlias(anyString())).thenReturn(idp);
        return cp;
    }

    @Test
    void keepIdpNullIdpReturnsFalse() {
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        when(session.getContext()).thenReturn(ctx);
        when(ctx.getClient()).thenReturn(null);
        BayernIdConfigProvider cp = mock(BayernIdConfigProvider.class);
        when(session.getProvider(BayernIdConfigProvider.class)).thenReturn(cp);
        when(cp.findIDPByAlias("alias")).thenReturn(null);
        assertFalse(IdentityProviderHelper.keepIdp(session, "alias", null, null));
    }

    @Test
    void keepIdpScopeMismatchReturnsFalse() {
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        org.keycloak.models.ClientModel client = mock(org.keycloak.models.ClientModel.class);
        when(session.getContext()).thenReturn(ctx);
        when(ctx.getClient()).thenReturn(client);
        when(client.getClientScopes(true)).thenReturn(java.util.Map.of());
        when(client.getClientScopes(false)).thenReturn(java.util.Map.of());
        IDP idp = new IDP();
        idp.setScope("scopeX");
        idp.setAuthlevels(new String[]{"level1"});
        idp.setRequestedAttributeSets(new String[]{"any"});
        configProvider(session, idp);
        // active scopes empty -> not contains
        assertFalse(IdentityProviderHelper.keepIdp(session, "alias", "level1", "any"));
    }

    @Test
    void keepIdpAuthLevelMismatchReturnsFalse() {
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        org.keycloak.models.ClientModel client = mock(org.keycloak.models.ClientModel.class);
        when(session.getContext()).thenReturn(ctx);
        when(ctx.getClient()).thenReturn(client);
        when(client.getClientScopes(true)).thenReturn(java.util.Map.of("scopeX_oidc", mock(org.keycloak.models.ClientScopeModel.class)));
        when(client.getClientScopes(false)).thenReturn(java.util.Map.of());
        IDP idp = new IDP();
        idp.setScope("scopeX");
        idp.setAuthlevels(new String[]{"level2"});
        idp.setRequestedAttributeSets(new String[]{"any"});
        configProvider(session, idp);
        assertFalse(IdentityProviderHelper.keepIdp(session, "alias", "level1", "any"));
    }

    @Test
    void keepIdpRequestedAttributeSetMismatchReturnsFalse() {
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        org.keycloak.models.ClientModel client = mock(org.keycloak.models.ClientModel.class);
        when(session.getContext()).thenReturn(ctx);
        when(ctx.getClient()).thenReturn(client);
        when(client.getClientScopes(true)).thenReturn(java.util.Map.of("scopeX_oidc", mock(org.keycloak.models.ClientScopeModel.class)));
        when(client.getClientScopes(false)).thenReturn(java.util.Map.of());
        IDP idp = new IDP();
        idp.setScope("scopeX");
        idp.setAuthlevels(new String[]{"level1"});
        idp.setRequestedAttributeSets(new String[]{"legalEntity"});
        configProvider(session, idp);
        assertFalse(IdentityProviderHelper.keepIdp(session, "alias", "level1", "any"));
    }

    @Test
    void keepIdpSuccess() {
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        org.keycloak.models.ClientModel client = mock(org.keycloak.models.ClientModel.class);
        when(session.getContext()).thenReturn(ctx);
        when(ctx.getClient()).thenReturn(client);
        when(client.getClientScopes(true)).thenReturn(java.util.Map.of("scopeX_oidc", mock(org.keycloak.models.ClientScopeModel.class)));
        when(client.getClientScopes(false)).thenReturn(java.util.Map.of());
        IDP idp = new IDP();
        idp.setScope("scopeX");
        idp.setAuthlevels(new String[]{"level1"});
        idp.setRequestedAttributeSets(new String[]{"any"});
        configProvider(session, idp);
        assertTrue(IdentityProviderHelper.keepIdp(session, "alias", "level1", "any"));
    }

    @Test
    void findAuthLevelNullSessionReturnsNull() {
        assertNull(IdentityProviderHelper.findAuthLevel(null));
    }

    @Test
    void findAuthLevelOidcScope() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn("openid level2");
        when(s.getProtocol()).thenReturn("openid-connect");
        assertEquals("level2", IdentityProviderHelper.findAuthLevel(s));
    }

    @Test
    void findAuthLevelSamlAuthContext() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn(null);
        when(s.getAuthNote(IdentityProviderHelper.AUTH_CONTEXT)).thenReturn("STORK-QAA-Level-3");
        assertEquals("level3", IdentityProviderHelper.findAuthLevel(s));
    }

    @Test
    void findAuthLevelNoMatchReturnsNull() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn("openid");
        when(s.getProtocol()).thenReturn("openid-connect");
        assertNull(IdentityProviderHelper.findAuthLevel(s));
    }

    @Test
    void mapAuthLevelToEidas() {
        assertEquals("http://eidas.europa.eu/LoA/low", IdentityProviderHelper.mapAuthLevelToEidas("level1"));
        assertEquals("http://eidas.europa.eu/LoA/?", IdentityProviderHelper.mapAuthLevelToEidas("level2"));
        assertEquals("http://eidas.europa.eu/LoA/substantial", IdentityProviderHelper.mapAuthLevelToEidas("level3"));
        assertEquals("http://eidas.europa.eu/LoA/high", IdentityProviderHelper.mapAuthLevelToEidas("level4"));
        assertNull(IdentityProviderHelper.mapAuthLevelToEidas("nope"));
    }

    @Test
    void findScopeParamsNull() {
        assertNull(IdentityProviderHelper.findScopeParams(null));
    }

    @Test
    void findRequestedAttributeSetOidc() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn("openid any");
        when(s.getProtocol()).thenReturn("openid-connect");
        assertEquals("any", IdentityProviderHelper.findRequestedAttributeSet(s));
    }

    @Test
    void findRequestedAttributeSetSaml() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn(null);
        when(s.getProtocol()).thenReturn("saml");
        when(s.getAuthNote("REQUESTED_ATTRIBUTE_SET")).thenReturn("legalEntity");
        assertEquals("legalEntity", IdentityProviderHelper.findRequestedAttributeSet(s));
    }

    @Test
    void isOidcRequest() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("openid-connect");
        assertTrue(IdentityProviderHelper.isOidcRequest(s));
        when(s.getProtocol()).thenReturn("saml");
        assertFalse(IdentityProviderHelper.isOidcRequest(s));
        when(s.getProtocol()).thenReturn(null);
        assertFalse(IdentityProviderHelper.isOidcRequest(s));
    }
}
