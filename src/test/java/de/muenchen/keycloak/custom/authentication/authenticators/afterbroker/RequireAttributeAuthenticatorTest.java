package de.muenchen.keycloak.custom.authentication.authenticators.afterbroker;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.ws.rs.core.Response;
import java.util.*;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.*;
import org.keycloak.models.KeycloakContext;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.junit.jupiter.api.Test;

class RequireAttributeAuthenticatorTest {
    private AuthenticationFlowContext ctx(Map<String,String> cfg) {
        AuthenticationFlowContext c = mock(AuthenticationFlowContext.class);
        AuthenticatorConfigModel acm = mock(AuthenticatorConfigModel.class);
        when(acm.getConfig()).thenReturn(cfg);
        when(c.getAuthenticatorConfig()).thenReturn(acm);
        RealmModel realm = mock(RealmModel.class);
        when(realm.getName()).thenReturn("public");
        when(c.getRealm()).thenReturn(realm);
        UserModel user = mock(UserModel.class);
        when(user.getUsername()).thenReturn("user");
        when(user.getAttributeStream(anyString())).thenReturn(java.util.stream.Stream.empty());
        when(c.getUser()).thenReturn(user);
        AuthenticationSessionModel as = mock(AuthenticationSessionModel.class);
        ClientModel client = mock(ClientModel.class);
        when(client.getName()).thenReturn("client");
        when(as.getClient()).thenReturn(client);
        when(c.getAuthenticationSession()).thenReturn(as);
        KeycloakSession session = mock(KeycloakSession.class);
        UserSessionProvider usp = mock(UserSessionProvider.class);
        when(session.sessions()).thenReturn(usp);
        when(usp.getUserSessionsStream(any(org.keycloak.models.RealmModel.class), any(org.keycloak.models.UserModel.class))).thenReturn(java.util.stream.Stream.empty());
        KeycloakContext sctx = mock(KeycloakContext.class);
        when(sctx.getClient()).thenReturn(client);
        when(session.getContext()).thenReturn(sctx);
        when(c.getSession()).thenReturn(session);
        LoginFormsProvider form = mock(LoginFormsProvider.class);
        when(form.setStatus(any())).thenReturn(form);
        when(form.setError(anyString())).thenReturn(form);
        when(form.createLoginUsernamePassword()).thenReturn(mock(Response.class));
        when(c.form()).thenReturn(form);
        return c;
    }

    @Test
    void missingConfig() {
        AuthenticationFlowContext c = ctx(new HashMap<>());
        new RequireAttributeAuthenticator().authenticate(c);
        verify(c).forceChallenge(any());
    }

    @Test
    void successPath() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE, "attr");
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE_VALUES, "val1##val2");
        AuthenticationFlowContext c = ctx(cfg);
        UserModel user = c.getUser();
        when(user.getAttributeStream("attr")).thenReturn(java.util.stream.Stream.of("val1"));
        new RequireAttributeAuthenticator().authenticate(c);
        verify(c).success();
    }

    @Test
    void regExpPath() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE, "attr");
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE_VALUES, "val.*");
        cfg.put(RequireAttributeAuthenticatorFactory.REG_EXP, "true");
        AuthenticationFlowContext c = ctx(cfg);
        UserModel user = c.getUser();
        when(user.getAttributeStream("attr")).thenReturn(java.util.stream.Stream.of("value123"));
        new RequireAttributeAuthenticator().authenticate(c);
        verify(c).success();
    }

    @Test
    void dependOnScopesPath() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE, "attr");
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE_VALUES, "val1");
        cfg.put(RequireAttributeAuthenticatorFactory.CONDITIONAL_SCOPE, "true");
        AuthenticationFlowContext c = ctx(cfg);
        // client scopes contains val1
        KeycloakSession session = c.getSession();
        AuthenticationSessionModel as = c.getAuthenticationSession();
        ClientModel client = as.getClient();
        when(client.getClientScopes(true)).thenReturn(Map.of("val1_oidc", mock(ClientScopeModel.class)));
        when(client.getClientScopes(false)).thenReturn(Map.of());
        UserModel user = c.getUser();
        when(user.getAttributeStream("attr")).thenReturn(java.util.stream.Stream.of("val1"));
        new RequireAttributeAuthenticator().authenticate(c);
        verify(c).success();
    }

    @Test
    void noAttributeValuesFail() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE, "attr");
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE_VALUES, "val1");
        cfg.put(RequireAttributeAuthenticatorFactory.CONDITIONAL_SCOPE, "true");
        AuthenticationFlowContext c = ctx(cfg);
        // no client scopes -> filtered empty -> fail
        KeycloakSession session = c.getSession();
        AuthenticationSessionModel as = c.getAuthenticationSession();
        ClientModel client = as.getClient();
        when(client.getClientScopes(true)).thenReturn(new HashMap<>());
        when(client.getClientScopes(false)).thenReturn(new HashMap<>());
        UserModel user = c.getUser();
        when(user.getAttributeStream("attr")).thenReturn(java.util.stream.Stream.of("val1"));
        new RequireAttributeAuthenticator().authenticate(c);
        verify(c).forceChallenge(any());
    }

    @Test
    void userNoAttributeFail() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE, "attr");
        cfg.put(RequireAttributeAuthenticatorFactory.ATTRIBUTE_VALUES, "val1");
        AuthenticationFlowContext c = ctx(cfg);
        UserModel user = c.getUser();
        when(user.getAttributeStream("attr")).thenReturn(java.util.stream.Stream.empty());
        new RequireAttributeAuthenticator().authenticate(c);
        verify(c).forceChallenge(any());
    }
}
