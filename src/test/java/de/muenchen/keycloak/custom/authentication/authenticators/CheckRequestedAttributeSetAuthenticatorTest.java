package de.muenchen.keycloak.custom.authentication.authenticators;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider;
import de.muenchen.keycloak.custom.config.domain.IDP;
import jakarta.ws.rs.core.Response;
import java.util.*;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.*;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.junit.jupiter.api.Test;

class CheckRequestedAttributeSetAuthenticatorTest {
    private AuthenticationFlowContext ctx(Map<String,String> cfg, String requestedAttrSet) {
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
        when(as.getAuthNote("REQUESTED_ATTRIBUTE_SET")).thenReturn(requestedAttrSet);
        when(c.getAuthenticationSession()).thenReturn(as);
        KeycloakSession session = mock(KeycloakSession.class);
        BayernIdConfigProvider cp = mock(BayernIdConfigProvider.class);
        when(session.getProvider(BayernIdConfigProvider.class)).thenReturn(cp);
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
        AuthenticationFlowContext c = mock(AuthenticationFlowContext.class);
        when(c.getAuthenticatorConfig()).thenReturn(null);
        RealmModel realm = mock(RealmModel.class);
        when(realm.getName()).thenReturn("public");
        when(c.getRealm()).thenReturn(realm);
        new CheckRequestedAttributeSetAuthenticator().authenticate(c);
        verify(c).failure(org.keycloak.authentication.AuthenticationFlowError.INTERNAL_ERROR);
    }

    @Test
    void missingAttributeName() {
        AuthenticationFlowContext c = ctx(new HashMap<>(), "any");
        new CheckRequestedAttributeSetAuthenticator().authenticate(c);
        verify(c).forceChallenge(any());
    }

    @Test
    void noRequestedAttrSetSuccess() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(CheckRequestedAttributeSetAuthenticatorFactory.ATTRIBUTE, "attr");
        AuthenticationFlowContext c = ctx(cfg, null);
        new CheckRequestedAttributeSetAuthenticator().authenticate(c);
        verify(c).success();
    }

    @Test
    void successPath() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(CheckRequestedAttributeSetAuthenticatorFactory.ATTRIBUTE, "attr");
        AuthenticationFlowContext c = ctx(cfg, "any");
        UserModel user = c.getUser();
        when(user.getAttributeStream("attr")).thenAnswer(inv -> java.util.stream.Stream.of("BundID"));
        KeycloakSession session = c.getSession();
        BayernIdConfigProvider cp = session.getProvider(BayernIdConfigProvider.class);
        IDP idp = new IDP();
        idp.setRequestedAttributeSets(new String[]{"any"});
        when(cp.findIDPByName("BundID")).thenReturn(idp);
        new CheckRequestedAttributeSetAuthenticator().authenticate(c);
        verify(c).success();
    }

    @Test
    void failPath() {
        Map<String,String> cfg = new HashMap<>();
        cfg.put(CheckRequestedAttributeSetAuthenticatorFactory.ATTRIBUTE, "attr");
        AuthenticationFlowContext c = ctx(cfg, "any");
        UserModel user = c.getUser();
        when(user.getAttributeStream("attr")).thenAnswer(inv -> java.util.stream.Stream.of("BundID"));
        KeycloakSession session = c.getSession();
        BayernIdConfigProvider cp = session.getProvider(BayernIdConfigProvider.class);
        IDP idp = new IDP();
        idp.setRequestedAttributeSets(new String[]{"legalEntity"});
        when(cp.findIDPByName("BundID")).thenReturn(idp);
        when(c.getAuthenticationSession().getClient()).thenReturn(null);
        new CheckRequestedAttributeSetAuthenticator().authenticate(c);
        verify(c).forceChallenge(any());
    }
}
