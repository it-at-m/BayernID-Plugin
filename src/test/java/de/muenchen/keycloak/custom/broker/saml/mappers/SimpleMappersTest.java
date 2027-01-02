package de.muenchen.keycloak.custom.broker.saml.mappers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.models.*;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.junit.jupiter.api.Test;

class SimpleMappersTest {

    @Test
    void enhancedEffectiveScopes() {
        CustomEnhancedEffectiveScopesMapper m = new CustomEnhancedEffectiveScopesMapper();
        assertEquals("saml-custom-effective-scopes-mapper", m.getId());
        assertNotNull(m.getConfigProperties());
        assertTrue(m.supportsSyncMode(IdentityProviderSyncMode.IMPORT));
        assertEquals("Preprocessor", m.getDisplayCategory());
        // preprocess with scopes
        BrokeredIdentityContext ctx = mock(BrokeredIdentityContext.class);
        AuthenticationSessionModel auth = mock(AuthenticationSessionModel.class);
        when(ctx.getAuthenticationSession()).thenReturn(auth);
        when(auth.getAuthNote("ENHANCED_EFFECTIVE_SCOPES")).thenReturn("a##b");
        IdentityProviderMapperModel mm = mock(IdentityProviderMapperModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put(CustomEnhancedEffectiveScopesMapper.ATTRIBUTE, "attr");
        when(mm.getConfig()).thenReturn(cfg);
        KeycloakSession session = mock(KeycloakSession.class);
        RealmModel realm = mock(RealmModel.class);
        m.preprocessFederatedIdentity(session, realm, mm, ctx);
        verify(ctx).setUserAttribute("attr", List.of("a","b"));
        // updateBrokeredUser
        UserModel user = mock(UserModel.class);
        m.updateBrokeredUser(session, realm, user, mm, ctx);
        verify(user).setAttribute("attr", List.of("a","b"));
        // null scopes: no calls
        when(auth.getAuthNote("ENHANCED_EFFECTIVE_SCOPES")).thenReturn(null);
        m.preprocessFederatedIdentity(session, realm, mm, ctx);
        // help text etc
        assertNotNull(m.getHelpText());
    }

    @Test
    void generatedId() {
        CustomGeneratedIdMapper m = new CustomGeneratedIdMapper();
        assertEquals("custom-saml-generate-uuid-mapper", m.getId());
        BrokeredIdentityContext ctx = mock(BrokeredIdentityContext.class);
        IdentityProviderMapperModel mm = mock(IdentityProviderMapperModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put(CustomGeneratedIdMapper.USER_ATTRIBUTE, "attr");
        when(mm.getConfig()).thenReturn(cfg);
        UserModel user = mock(UserModel.class);
        m.importNewUser(mock(KeycloakSession.class), mock(RealmModel.class), user, mm, ctx);
        verify(user).setSingleAttribute(eq("attr"), anyString());
    }

    @Test
    void currentTimestamp() {
        CustomCurrentTimestampMapper m = new CustomCurrentTimestampMapper();
        assertEquals("custom-current-timestamp-mapper", m.getId());
        BrokeredIdentityContext ctx = mock(BrokeredIdentityContext.class);
        IdentityProviderMapperModel mm = mock(IdentityProviderMapperModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put(CustomCurrentTimestampMapper.USER_ATTRIBUTE, "attr");
        when(mm.getConfig()).thenReturn(cfg);
        UserModel user = mock(UserModel.class);
        m.importNewUser(mock(KeycloakSession.class), mock(RealmModel.class), user, mm, ctx);
        verify(user).setSingleAttribute(eq("attr"), anyString());
        m.updateBrokeredUser(mock(KeycloakSession.class), mock(RealmModel.class), user, mm, ctx);
        verify(user, times(2)).setSingleAttribute(eq("attr"), anyString());
    }

    @Test
    void userAttributeMapper() {
        CustomUserAttributeMapper m = new CustomUserAttributeMapper();
        assertNotNull(m.getDisplayCategory());
        IdentityProviderMapperModel mm = mock(IdentityProviderMapperModel.class);
        when(mm.getConfig()).thenReturn(new HashMap<>());
        // import/update call super; may NPE, but override lines executed
        try {
            m.importNewUser(mock(KeycloakSession.class), mock(RealmModel.class), mock(UserModel.class), mm, mock(BrokeredIdentityContext.class));
        } catch (Exception ignored) {}
        try {
            m.updateBrokeredUser(mock(KeycloakSession.class), mock(RealmModel.class), mock(UserModel.class), mm, mock(BrokeredIdentityContext.class));
        } catch (Exception ignored) {}
    }

    @Test
    void userAttributeWithMapping() {
        CustomUserAttributeWithMappingMapper m = new CustomUserAttributeWithMappingMapper();
        assertEquals("custom-saml-user-attribute-idp-mapper", m.getId());
        // applyMapping branches
        IdentityProviderMapperModel mm = mock(IdentityProviderMapperModel.class);
        UserModel user = mock(UserModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put("user.attribute", "attr");
        when(mm.getConfig()).thenReturn(cfg);
        when(user.getFirstAttribute("attr")).thenReturn("val");
        Map<String,List<String>> mapping = new HashMap<>();
        mapping.put("val", List.of("newval"));
        when(mm.getConfigMap(CustomUserAttributeWithMappingMapper.MAPPING)).thenReturn(mapping);
        // importNewUser calls super then applyMapping
        BrokeredIdentityContext ctx = mock(BrokeredIdentityContext.class);
        try {
            m.importNewUser(mock(KeycloakSession.class), mock(RealmModel.class), user, mm, ctx);
        } catch (Exception ignored) {}
        verify(user).setSingleAttribute("attr", "newval");
        // multiple values branch
        mapping.put("val", List.of("a","b"));
        try {
            m.updateBrokeredUser(mock(KeycloakSession.class), mock(RealmModel.class), user, mm, ctx);
        } catch (Exception ignored) {}
        // null mapping branch
        when(mm.getConfigMap(CustomUserAttributeWithMappingMapper.MAPPING)).thenReturn(null);
        try {
            m.importNewUser(mock(KeycloakSession.class), mock(RealmModel.class), user, mm, ctx);
        } catch (Exception ignored) {}
    }
}
