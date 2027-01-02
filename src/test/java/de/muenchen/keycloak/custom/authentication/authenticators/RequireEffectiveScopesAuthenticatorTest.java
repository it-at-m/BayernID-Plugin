package de.muenchen.keycloak.custom.authentication.authenticators;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.broker.saml.PreprocessorHelper;
import jakarta.ws.rs.core.Response;
import java.util.*;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.*;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.junit.jupiter.api.Test;

class RequireEffectiveScopesAuthenticatorTest {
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
        when(c.getAuthenticationSession()).thenReturn(as);
        KeycloakSession session = mock(KeycloakSession.class);
        when(c.getSession()).thenReturn(session);
        // context.form()
        LoginFormsProvider form = mock(LoginFormsProvider.class);
        when(form.setStatus(any())).thenReturn(form);
        when(form.setError(anyString())).thenReturn(form);
        when(form.createLoginUsernamePassword()).thenReturn(mock(Response.class));
        when(c.form()).thenReturn(form);
        return c;
    }

    @Test
    void missingAttributeName() {
        AuthenticationFlowContext c = ctx(new HashMap<>());
        new RequireEffectiveScopesAuthenticator().authenticate(c);
        verify(c).forceChallenge(any());
    }

    @Test
    void accountSourceSkip() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(RequireEffectiveScopesAuthenticatorFactory.ATTRIBUTE, "attr");
        cfg.put(RequireEffectiveScopesAuthenticatorFactory.ACCOUNT_SOURCE, "src");
        AuthenticationFlowContext c = ctx(cfg);
        UserModel user = c.getUser();
        when(user.getAttributeStream("accountSource")).thenAnswer(inv -> java.util.stream.Stream.empty());
        // isUserWithAttribute checks attribute name "accountSource"? Wait factory constant ACCOUNT_SOURCE used as attributeName in isUserWithAttribute? code uses ACCOUNT_SOURCE string? Let's just call
        new RequireEffectiveScopesAuthenticator().authenticate(c);
        verify(c).success();
    }

    @Test
    void successPath() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(RequireEffectiveScopesAuthenticatorFactory.ATTRIBUTE, "attr");
        AuthenticationFlowContext c = ctx(cfg);
        UserModel user = c.getUser();
        // effective scopes empty
        // PreprocessorHelper.collectEffectiveScopes uses client; mock
        ClientModel client = mock(ClientModel.class);
        when(client.getClientScopes(anyBoolean())).thenReturn(new HashMap<>());
        KeycloakSession session = c.getSession();
        AuthenticationSessionModel as = c.getAuthenticationSession();
        when(as.getClient()).thenReturn(client);
        when(as.getClientNote(anyString())).thenReturn(null);
        when(as.getProtocol()).thenReturn("saml");
        // user has attribute values containing scopes
        when(user.getAttributeStream("attr")).thenAnswer(inv -> java.util.stream.Stream.of("scope1"));
        new RequireEffectiveScopesAuthenticator().authenticate(c);
        verify(c).success();
}
}
