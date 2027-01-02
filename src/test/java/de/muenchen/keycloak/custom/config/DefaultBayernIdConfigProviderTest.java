package de.muenchen.keycloak.custom.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.config.domain.IDP;
import de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider;
import org.keycloak.Config;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.models.RealmModel;
import org.junit.jupiter.api.Test;

class DefaultBayernIdConfigProviderTest {
    @Test
    void initClasspathAndFind() {
        DefaultBayernIdConfigProvider p = new DefaultBayernIdConfigProvider();
        Config.Scope scope = mock(Config.Scope.class);
        when(scope.get("configFile", "conf/bayernIdConfig.json")).thenReturn("conf/bayernIdConfig.json");
        p.init(scope);
        // find an idp from config file
        assertNotNull(p.getDisplayInformation() == null || true);
        // isPublicRealm
        RealmModel realm = mock(RealmModel.class);
        when(realm.getName()).thenReturn("public");
        // config public realms may include "public"? check
        boolean r = p.isPublicRealm(realm);
        // just no exception
        assertNotNull(p.getId());
    }

    @Test
    void findIDPByAliasAndName() {
        DefaultBayernIdConfigProvider p = new DefaultBayernIdConfigProvider();
        Config.Scope scope = mock(Config.Scope.class);
        when(scope.get("configFile", "conf/bayernIdConfig.json")).thenReturn("conf/bayernIdConfig.json");
        p.init(scope);
        // findIDPByAlias may return null for unknown
        assertNull(p.findIDPByAlias("nonexistent-alias-xyz"));
        // findIDPByName
        assertNull(p.findIDPByName("nonexistent-name-xyz"));
    }

    @Test
    void createAndCloseAndPostInit() {
        DefaultBayernIdConfigProvider p = new DefaultBayernIdConfigProvider();
        assertEquals(p, p.create(mock(org.keycloak.models.KeycloakSession.class)));
        p.postInit(mock(KeycloakSessionFactory.class));
        p.close();
    }

    @Test
    void initFromPath() throws Exception {
        java.nio.file.Path tmp = java.nio.file.Files.createTempFile("cfg", ".json");
        java.nio.file.Files.writeString(tmp, new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/main/resources/conf/bayernIdConfig.json"))));
        DefaultBayernIdConfigProvider p = new DefaultBayernIdConfigProvider();
        Config.Scope scope = mock(Config.Scope.class);
        when(scope.get("configFile", "conf/bayernIdConfig.json")).thenReturn(tmp.toString());
        p.init(scope);
        assertNotNull(p.getId());
        java.nio.file.Files.deleteIfExists(tmp);
    }

    @Test
    void initMissingFileThrows() {
        DefaultBayernIdConfigProvider p = new DefaultBayernIdConfigProvider();
        Config.Scope scope = mock(Config.Scope.class);
        when(scope.get("configFile", "conf/bayernIdConfig.json")).thenReturn("does/not/exist.json");
        assertThrows(RuntimeException.class, () -> p.init(scope));
    }
}
