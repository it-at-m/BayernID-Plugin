package de.muenchen.keycloak.custom;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.authentication.authenticators.*;
import de.muenchen.keycloak.custom.authentication.authenticators.afterbroker.RequireAttributeAuthenticatorFactory;
import de.muenchen.keycloak.custom.authentication.authenticators.browser.CustomIdentityProviderAuthenticatorFactory;
import de.muenchen.keycloak.custom.authentication.authenticators.conditional.CustomConditionalRoleAuthenticatorFactory;
import de.muenchen.keycloak.custom.broker.saml.CustomSamlAuthenticationPreprocessorFactory;
import de.muenchen.keycloak.custom.forms.login.freemarker.CustomFreeMarkerLoginFormsProviderFactory;
import org.keycloak.Config;
import org.keycloak.models.KeycloakContext;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.models.RealmModel;
import java.util.List;
import org.junit.jupiter.api.Test;

class FactoriesTest {
    @Test
    void authenticatorFactories() {
        KeycloakSession session = mock(KeycloakSession.class);
        for (Object f : List.of(
                new CheckRequestedAttributeSetAuthenticatorFactory(),
                new RequireEffectiveScopesAuthenticatorFactory(),
                new RequireAttributeAuthenticatorFactory(),
                new CustomIdentityProviderAuthenticatorFactory(),
                new CustomConditionalRoleAuthenticatorFactory())) {
            // call common methods via reflection? just toString
            assertNotNull(f);
        }
        // explicit
        CheckRequestedAttributeSetAuthenticatorFactory f1 = new CheckRequestedAttributeSetAuthenticatorFactory();
        assertNotNull(f1.getId());
        assertNotNull(f1.create(session));
        f1.init(mock(Config.Scope.class));
        f1.postInit(mock(KeycloakSessionFactory.class));
        f1.close();

        RequireEffectiveScopesAuthenticatorFactory f2 = new RequireEffectiveScopesAuthenticatorFactory();
        assertNotNull(f2.getId());
        assertNotNull(f2.create(session));
        f2.init(mock(Config.Scope.class));
        f2.postInit(mock(KeycloakSessionFactory.class));
        f2.close();

        RequireAttributeAuthenticatorFactory f3 = new RequireAttributeAuthenticatorFactory();
        assertNotNull(f3.getId());
        assertNotNull(f3.create(session));
        f3.init(mock(Config.Scope.class));
        f3.postInit(mock(KeycloakSessionFactory.class));
        f3.close();

        CustomIdentityProviderAuthenticatorFactory f4 = new CustomIdentityProviderAuthenticatorFactory();
        assertNotNull(f4.getId());
        assertNotNull(f4.create(session));

        CustomConditionalRoleAuthenticatorFactory f5 = new CustomConditionalRoleAuthenticatorFactory();
        assertNotNull(f5.getId());
        assertNotNull(f5.create(session));
    }

    @Test
    void samlPreprocessorFactory() {
        CustomSamlAuthenticationPreprocessorFactory f = new CustomSamlAuthenticationPreprocessorFactory();
        assertEquals("custompreprocessor", f.getId());
        KeycloakSession session = mock(KeycloakSession.class);
        assertNotNull(f.create(session));
        f.init(mock(Config.Scope.class));
        KeycloakSessionFactory factory = mock(KeycloakSessionFactory.class);
        when(factory.create()).thenReturn(session);
        de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider cp = mock(de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider.class);
        when(session.getProvider(de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider.class)).thenReturn(cp);
        f.postInit(factory);
        f.close();
    }

    @Test
    void freeMarkerFactory() {
        CustomFreeMarkerLoginFormsProviderFactory f = new CustomFreeMarkerLoginFormsProviderFactory();
        assertNotNull(f.getId());
        KeycloakSession session = mock(KeycloakSession.class);
        KeycloakContext ctx = mock(KeycloakContext.class);
        RealmModel realm = mock(RealmModel.class);
        when(ctx.getRealm()).thenReturn(realm);
        when(session.getContext()).thenReturn(ctx);
        assertNotNull(f.create(session));
        f.init(mock(Config.Scope.class));
        f.postInit(mock(KeycloakSessionFactory.class));
        f.close();
        assertEquals("freemarker", f.getId());
    }
}
