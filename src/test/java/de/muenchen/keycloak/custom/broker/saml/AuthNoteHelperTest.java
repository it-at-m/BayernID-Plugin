package de.muenchen.keycloak.custom.broker.saml;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Set;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.w3c.dom.Element;
import org.junit.jupiter.api.Test;

class AuthNoteHelperTest {
    @Test
    void requestedScopes() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("REQUESTED_SCOPES")).thenReturn("a##b");
        AuthNoteHelper.setRequestedScopes("x", s);
        verify(s).setAuthNote("REQUESTED_SCOPES", "x");
        assertEquals("a##b", AuthNoteHelper.getRequestedScopes(s));
        assertEquals(List.of("a##b".split("##")), AuthNoteHelper.getRequestedScopesAsList(s));
    }

    @Test
    void requestedScopesAsListNull() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("REQUESTED_SCOPES")).thenReturn(null);
        assertNull(AuthNoteHelper.getRequestedScopesAsList(s));
    }

    @Test
    void effectiveScopesSet() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("EFFECTIVE_SCOPES")).thenReturn("a##b");
        AuthNoteHelper.setEffectiveScopes(Set.of("a","b"), s);
        verify(s).setAuthNote("EFFECTIVE_SCOPES", "a##b");
        assertEquals(Set.of("a","b"), AuthNoteHelper.getEffectiveScopesAsSet(s));
    }

    @Test
    void effectiveScopesSetNull() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("EFFECTIVE_SCOPES")).thenReturn(null);
        assertNull(AuthNoteHelper.getEffectiveScopesAsSet(s));
    }

    @Test
    void effectiveScopesString() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setEffectiveScopes("x", s);
        verify(s).setAuthNote("EFFECTIVE_SCOPES", "x");
        when(s.getAuthNote("EFFECTIVE_SCOPES")).thenReturn("x");
        assertEquals("x", AuthNoteHelper.getEffectiveScopes(s));
    }

    @Test
    void enhancedEffectiveScopes() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setEnhancedEffectiveScopes(Set.of("a"), s);
        verify(s).setAuthNote("ENHANCED_EFFECTIVE_SCOPES", "a");
        when(s.getAuthNote("ENHANCED_EFFECTIVE_SCOPES")).thenReturn("a");
        assertEquals("a", AuthNoteHelper.getEnhancedEffectiveScopes(s));
        assertEquals(Set.of("a"), AuthNoteHelper.getEnhancedEffectiveScopesAsSet(s));
    }

    @Test
    void enhancedEffectiveScopesNull() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("ENHANCED_EFFECTIVE_SCOPES")).thenReturn(null);
        assertNull(AuthNoteHelper.getEnhancedEffectiveScopesAsSet(s));
    }

    @Test
    void authMethods() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setAuthMethods("m", s);
        verify(s).setAuthNote("AUTH_METHODS", "m");
        when(s.getAuthNote("AUTH_METHODS")).thenReturn("m");
        assertEquals("m", AuthNoteHelper.getAuthMethods(s));
        when(s.getAuthNote("AUTH_METHODS")).thenReturn("a##b");
        assertEquals(Set.of("a","b"), AuthNoteHelper.getAuthMethodsAsSet(s));
    }

    @Test
    void authMethodsNull() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("AUTH_METHODS")).thenReturn(null);
        assertNull(AuthNoteHelper.getAuthMethodsAsSet(s));
    }

    @Test
    void allowedMethods() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setAllowedMethods("m", s);
        verify(s).setAuthNote("ALLOWED_METHODS", "m");
        when(s.getAuthNote("ALLOWED_METHODS")).thenReturn("m");
        assertEquals("m", AuthNoteHelper.getAllowedMethods(s));
        when(s.getAuthNote("ALLOWED_METHODS")).thenReturn("a##b");
        assertEquals(Set.of("a","b"), AuthNoteHelper.getAllowedMethodsAsSet(s));
    }

    @Test
    void allowedMethodsNull() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        when(s.getAuthNote("ALLOWED_METHODS")).thenReturn(null);
        assertNull(AuthNoteHelper.getAllowedMethodsAsSet(s));
    }

    @Test
    void idpHint() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setIdpHint("h", s);
        verify(s).setAuthNote("IDP_HINT", "h");
        when(s.getAuthNote("IDP_HINT")).thenReturn("h");
        assertEquals("h", AuthNoteHelper.getIdpHint(s));
    }

    @Test
    void requestedAttributes() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setRequestedAttributes("r", s);
        verify(s).setAuthNote("REQUESTED_ATTRIBUTES", "r");
        when(s.getAuthNote("REQUESTED_ATTRIBUTES")).thenReturn("r");
        assertEquals("r", AuthNoteHelper.getRequestedAttributes(s));
    }

    @Test
    void authContext() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setAuthContext("c", s);
        verify(s).setAuthNote("AUTH_CONTEXT", "c");
        when(s.getAuthNote("AUTH_CONTEXT")).thenReturn("c");
        assertEquals("c", AuthNoteHelper.getAuthContext(s));
    }

    @Test
    void requestedAttributeSet() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setRequestedAttributeSet("x", s);
        verify(s).setAuthNote("REQUESTED_ATTRIBUTE_SET", "x");
        when(s.getAuthNote("REQUESTED_ATTRIBUTE_SET")).thenReturn("x");
        assertEquals("x", AuthNoteHelper.getRequestedAttributeSet(s));
    }

    @Test
    void otherOptions() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        AuthNoteHelper.setOtherOptions("o", s);
        verify(s).setAuthNote("OTHER_OPTIONS", "o");
        when(s.getAuthNote("OTHER_OPTIONS")).thenReturn("o");
        assertEquals("o", AuthNoteHelper.getOtherOptions(s));
    }

    @Test
    void setAuthNoteElement() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        Element el = mock(Element.class);
        when(el.getLocalName()).thenReturn("foo");
        when(el.getAttribute("Name")).thenReturn("bar");
        AuthNoteHelper.setAuthNote(el, "note", s);
        verify(s).setAuthNote("SAML_EXTENSION_FOO_BAR", "note");
    }

    @Test
    void setAuthNoteElementEmpty() {
        AuthenticationSessionModel s = mock(AuthenticationSessionModel.class);
        Element el = mock(Element.class);
        when(el.getLocalName()).thenReturn("");
        when(el.getAttribute("Name")).thenReturn("");
        AuthNoteHelper.setAuthNote(el, "note", s);
        verify(s).setAuthNote("SAML_EXTENSION", "note");
    }
}
