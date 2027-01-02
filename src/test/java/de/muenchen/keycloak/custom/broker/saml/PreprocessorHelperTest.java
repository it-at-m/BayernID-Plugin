package de.muenchen.keycloak.custom.broker.saml;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.ScopesHelper;
import de.muenchen.keycloak.custom.broker.saml.domain.RequestedAttribute;
import java.util.*;
import org.keycloak.models.*;
import org.keycloak.dom.saml.v2.protocol.AuthnRequestType;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.junit.jupiter.api.Test;

class PreprocessorHelperTest {

    @Test
    void enhanceEffectiveScopes() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("REQUESTED_ATTRIBUTES")).thenReturn(null);
        Set<String> res = PreprocessorHelper.enhanceEffectiveScopes(Set.of("a"), s);
        assertEquals(Set.of("a"), res);
    }

    @Test
    void deriveRequestedAttributes() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("REQUESTED_ATTRIBUTES")).thenReturn(null);
        AuthNoteHelper.setRequestedAttributes("name|true##email", s);
        when(s.getAuthNote("REQUESTED_ATTRIBUTES")).thenReturn("name|true##email");
        Map<String, RequestedAttribute> map = PreprocessorHelper.deriveRequestedAttributesFromSamlRequest(s);
        assertEquals(2, map.size());
        assertEquals("name", map.get("name").getName());
    }

    @Test
    void deriveRequestedAttributesNull() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("REQUESTED_ATTRIBUTES")).thenReturn(null);
        assertNull(PreprocessorHelper.deriveRequestedAttributesFromSamlRequest(s));
    }

    @Test
    void findScopeParams() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn("openid level1");
        assertEquals(List.of("openid","level1"), PreprocessorHelper.findScopeParams(s));
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn(null);
        assertNull(PreprocessorHelper.findScopeParams(s));
    }

    @Test
    void isOidcSaml() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("openid-connect");
        assertTrue(PreprocessorHelper.isOidcRequest(s));
        assertFalse(PreprocessorHelper.isSamlRequest(s));
        when(s.getProtocol()).thenReturn("saml");
        assertTrue(PreprocessorHelper.isSamlRequest(s));
        assertFalse(PreprocessorHelper.isOidcRequest(s));
        when(s.getProtocol()).thenReturn(null);
        assertFalse(PreprocessorHelper.isOidcRequest(s));
        assertFalse(PreprocessorHelper.isSamlRequest(s));
    }

    @Test
    void isPublicRealm() {
        assertTrue(PreprocessorHelper.isPublicRealm("public"));
        assertTrue(PreprocessorHelper.isPublicRealm("demo"));
        assertTrue(PreprocessorHelper.isPublicRealm("A61"));
        assertFalse(PreprocessorHelper.isPublicRealm("other"));
        assertThrows(NullPointerException.class, () -> PreprocessorHelper.isPublicRealm(null));
    }

    @Test
    void hasDebugScopeOidc() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("openid-connect");
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn("openid debug");
        assertTrue(PreprocessorHelper.hasDebugScope(s));
    }

    @Test
    void hasDebugScopeSaml() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("saml");
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn(null);
        AuthNoteHelper.setRequestedScopes("debug", s);
        when(s.getAuthNote("REQUESTED_SCOPES")).thenReturn("debug");
        assertTrue(PreprocessorHelper.hasDebugScope(s));
    }

    @Test
    void hasDebugScopeFalse() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("saml");
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn(null);
        when(s.getAuthNote("REQUESTED_SCOPES")).thenReturn(null);
        assertFalse(PreprocessorHelper.hasDebugScope(s));
    }

    @Test
    void collectEffectiveScopesOidc() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("openid-connect");
        ClientModel client = mock(ClientModel.class);
        when(s.getClient()).thenReturn(client);
        when(client.getClientScopes(true)).thenReturn(Map.of("scope_oidc", mock(ClientScopeModel.class)));
        when(client.getClientScopes(false)).thenReturn(Map.of());
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn("openid");
        Set<String> res = PreprocessorHelper.collectEffectiveScopes(s);
        assertTrue(res.contains("scope"));
    }

    @Test
    void collectEffectiveScopesNullClient() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("openid-connect");
        when(s.getClient()).thenReturn(null);
        Set<String> res = PreprocessorHelper.collectEffectiveScopes(s);
        assertTrue(res.isEmpty());
    }

    @Test
    void collectEffectiveScopesSaml() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getProtocol()).thenReturn("saml");
        ClientModel client = mock(ClientModel.class);
        when(s.getClient()).thenReturn(client);
        when(client.getClientScopes(true)).thenReturn(Map.of("scope_saml", mock(ClientScopeModel.class)));
        when(client.getClientScopes(false)).thenReturn(Map.of());
        when(s.getClientNote(org.keycloak.OAuth2Constants.SCOPE)).thenReturn(null);
        AuthNoteHelper.setRequestedScopes("extra", s);
        when(s.getAuthNote("REQUESTED_SCOPES")).thenReturn("extra");
        Set<String> res = PreprocessorHelper.collectEffectiveScopes(s);
        assertTrue(res.contains("scope"));
        assertTrue(res.contains("extra"));
    }

    @Test
    void deductScopesFromRequestedAttributesEmpty() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("REQUESTED_ATTRIBUTES")).thenReturn(null);
        assertNull(PreprocessorHelper.deductScopesFromRequestedAttributes(s));
    }

    @Test
    void printDocument() throws Exception {
        // build a simple document
        javax.xml.parsers.DocumentBuilder db = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder();
        org.w3c.dom.Document doc = db.newDocument();
        doc.appendChild(doc.createElement("root"));
        String out = PreprocessorHelper.printDocument(doc);
        assertTrue(out.contains("root"));
    }
}
