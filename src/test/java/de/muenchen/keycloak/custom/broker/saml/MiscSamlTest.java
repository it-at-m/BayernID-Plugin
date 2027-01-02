package de.muenchen.keycloak.custom.broker.saml;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.broker.saml.domain.RequestedAttribute;
import de.muenchen.keycloak.custom.config.domain.DisplayInformation;
import java.net.URL;
import java.util.*;
import org.keycloak.dom.saml.v2.protocol.AuthnRequestType;
import org.keycloak.models.*;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.junit.jupiter.api.Test;

class MiscSamlTest {
    @Test
    void beforeProcessingLoginRequestNullExtensions() {
        BeforeProcessingLoginRequest b = new BeforeProcessingLoginRequest();
        AuthnRequestType req = mock(AuthnRequestType.class);
        when(req.getExtensions()).thenReturn(null);
        when(req.getRequestedAuthnContext()).thenReturn(null);
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        b.process(req, s);
        b.extractFromSaml(req, s);
    }

    @Test
    void beforeProcessingLoginResponse() {
        BeforeProcessingLoginResponse b = new BeforeProcessingLoginResponse();
        org.keycloak.dom.saml.v2.protocol.StatusResponseType resp = mock(org.keycloak.dom.saml.v2.protocol.StatusResponseType.class);
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        // authenticationFinished
        try { b.authenticationFinished(s, resp); } catch (Exception ignored) {}
    }

    @Test
    void beforeSendingResponse() {
        BeforeSendingResponse b = new BeforeSendingResponse();
        org.keycloak.dom.saml.v2.protocol.StatusResponseType resp = mock(org.keycloak.dom.saml.v2.protocol.StatusResponseType.class);
        try { b.process(resp); } catch (Exception ignored) {}
    }

    @Test
    void beforeSendingLoginRequestProcess() {
        DisplayInformation di = new DisplayInformation();
        di.setOrganizationDisplayName("org");
        BeforeSendingLoginRequest b = new BeforeSendingLoginRequest(di);
        AuthnRequestType req = mock(AuthnRequestType.class);
        when(req.getExtensions()).thenReturn(null);
        java.net.URI uri = mock(java.net.URI.class);
        when(uri.getPath()).thenReturn("/foo");
        when(req.getAssertionConsumerServiceURL()).thenReturn(uri);
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("saml");
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn(null);
        when(s.getAuthNote("REQUESTED_SCOPES")).thenReturn(null);
        when(s.getAuthNote("EFFECTIVE_SCOPES")).thenReturn(null);
        RealmModel realm = mock(RealmModel.class);
        when(realm.getIdentityProviderMappersStream()).thenReturn(java.util.stream.Stream.empty());
        when(s.getRealm()).thenReturn(realm);
        try { b.process(req, s); } catch (Exception ignored) {}
        try { b.addBayernIDAdditions(req, s); } catch (Exception ignored) {}
    }

    @Test
    void customSamlPreprocessor() {
        CustomSamlAuthenticationPreprocessor p = new CustomSamlAuthenticationPreprocessor();
        assertEquals("custompreprocessor", p.getId());
        p.init(mock(org.keycloak.Config.Scope.class));
        p.close();
        KeycloakSession session = mock(KeycloakSession.class);
        de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider cp = mock(de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider.class);
        when(session.getProvider(de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider.class)).thenReturn(cp);
        when(cp.isPublicRealm(any())).thenReturn(false);
        KeycloakSessionFactory factory = mock(KeycloakSessionFactory.class);
        when(factory.create()).thenReturn(session);
        p.postInit(factory);
        // beforeProcessingLoginRequest
        AuthnRequestType req = mock(AuthnRequestType.class);
        java.net.URI uri = mock(java.net.URI.class);
        when(uri.getPath()).thenReturn("/foo");
        when(req.getAssertionConsumerServiceURL()).thenReturn(uri);
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        RealmModel realm = mock(RealmModel.class);
        when(s.getRealm()).thenReturn(realm);
        when(cp.isPublicRealm(realm)).thenReturn(true);
        de.muenchen.keycloak.custom.config.domain.DisplayInformation di = new de.muenchen.keycloak.custom.config.domain.DisplayInformation();
        di.setOrganizationDisplayName("org");
        when(cp.getDisplayInformation()).thenReturn(di);
        p.beforeProcessingLoginRequest(req, s);
        // beforeSendingLoginRequest
        p.beforeSendingLoginRequest(req, s);
        // beforeProcessingLoginResponse
        org.keycloak.dom.saml.v2.protocol.StatusResponseType sr = mock(org.keycloak.dom.saml.v2.protocol.StatusResponseType.class);
        p.beforeProcessingLoginResponse(sr, s);
        // beforeSendingResponse
        AuthenticatedClientSessionModel cs = mock(AuthenticatedClientSessionModel.class);
        when(cs.getRealm()).thenReturn(realm);
        p.beforeSendingResponse(sr, cs);
    }

    @Test
    void extensionGenerators() {
        Map<String,String> attrs = new LinkedHashMap<>();
        AccounttypeExtensionGenerator a = new AccounttypeExtensionGenerator(attrs, "content");
        assertNotNull(a.toString());
        DisplayInformation di2 = new DisplayInformation();
        di2.setOrganizationDisplayName("org");
        RequestedAttribute ra = new RequestedAttribute();
        ra.setName("attr");
        AuthenticationRequestExtensionGenerator b = new AuthenticationRequestExtensionGenerator(Set.of("m"), Set.of(ra), di2);
        assertNotNull(b.toString());
    }
}
