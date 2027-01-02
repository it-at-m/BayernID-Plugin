package de.muenchen.keycloak.custom;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import de.muenchen.keycloak.custom.config.domain.*;
import de.muenchen.keycloak.custom.broker.saml.domain.RequestedAttribute;
import org.junit.jupiter.api.Test;

class DomainTests {
    @Test
    void idp() {
        IDP idp = new IDP();
        idp.setName("name");
        idp.setScope("scope");
        idp.setAlias(new String[]{"a"});
        idp.setAuthlevels(new String[]{"level1"});
        idp.setRequestedAttributeSets(new String[]{"any"});
        assertEquals("name", idp.getName());
        assertEquals("scope", idp.getScope());
        assertArrayEquals(new String[]{"a"}, idp.getAlias());
        assertArrayEquals(new String[]{"level1"}, idp.getAuthlevels());
        assertArrayEquals(new String[]{"any"}, idp.getRequestedAttributeSets());
        assertNotNull(idp.toString());
    }

    @Test
    void bayernIdConfig() {
        BayernIdConfig c = new BayernIdConfig();
        c.setIdp(new ArrayList<>());
        c.setPublicRealms(List.of("public"));
        c.setDisplayInformation(new DisplayInformation());
        assertNotNull(c.getIdp());
        assertEquals(List.of("public"), c.getPublicRealms());
        assertNotNull(c.getDisplayInformation());
        assertNotNull(c.toString());
    }

    @Test
    void displayInformation() {
        DisplayInformation d = new DisplayInformation();
        d.setOrganizationDisplayName("org");
        assertEquals("org", d.getOrganizationDisplayName());
        assertNotNull(d.toString());
    }

    @Test
    void requestedAttribute() {
        RequestedAttribute r = new RequestedAttribute();
        r.setName("n");
        r.setRequiredAttribute("req");
        assertEquals("n", r.getName());
        assertEquals("req", r.getRequiredAttribute());
    }

    @Test
    void bayernIdConfigSpi() {
        de.muenchen.keycloak.custom.config.spi.BayernIdConfigSpi spi = new de.muenchen.keycloak.custom.config.spi.BayernIdConfigSpi();
        assertEquals("idp", spi.getName());
        assertFalse(spi.isInternal());
        assertEquals(de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider.class, spi.getProviderClass());
        assertEquals(de.muenchen.keycloak.custom.config.spi.BayernIdConfigProvider.class, spi.getProviderFactoryClass());
    }
}
