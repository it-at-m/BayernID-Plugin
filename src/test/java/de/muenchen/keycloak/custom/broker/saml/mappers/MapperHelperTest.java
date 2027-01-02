package de.muenchen.keycloak.custom.broker.saml.mappers;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class MapperHelperTest {
    @Test
    void nullReturnsEmpty() {
        assertEquals("", MapperHelper.extractIdFromBPK(null));
    }

    @Test
    void validBpk() {
        String raw = "a::b::id123";
        String b64 = Base64.getEncoder().encodeToString(raw.getBytes());
        assertEquals("id123", MapperHelper.extractIdFromBPK(b64));
    }

    @Test
    void tooFewPartsReturnsEmpty() {
        String raw = "a::b";
        String b64 = Base64.getEncoder().encodeToString(raw.getBytes());
        assertEquals("", MapperHelper.extractIdFromBPK(b64));
    }
}
