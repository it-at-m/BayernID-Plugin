# Integration tests (separate suite)

The unit tests in `src/test` intentionally use Mockito and **no** running Keycloak.
They give fast feedback and high line/branch coverage, but they cannot validate
real Keycloak behaviour (SPI registration, theme resolution, SAML parsing against
real messages, broker flow). For that, keep a small, separate integration suite.

## Recommended setup

- Separate Maven module `integration-tests/` (or a profile `integration`) so the
  plugin jar is built first and the heavy Keycloak container is not started for
  every unit-test run.
- Use **Testcontainers** with the official Keycloak image
  (`quay.io/keycloak/keycloak:26.4.7` or the project's own image).
- Import the realm from `stack/realm-export.json` and the plugin jar from the
  build output.
- Use REST/HTTP clients (or Selenium/Playwright) to drive the broker login flow
  end-to-end.

## Minimal smoke scenarios

1. **OIDC login** – start login for a public client with scope `level2`,
   verify redirect to BayernID and successful token issuance.
2. **SAML login** – SP-initiated SAML request with `RequestedAttributeSet`,
   verify the auth-level is propagated back to the application.
3. **Client switch (SSO)** – login with BayernID, switch to a second client
   requiring additional scopes, verify `RequireEffectiveScopesAuthenticator`
   blocks or allows as configured.
4. **CheckRequestedAttributeSet** – verify the authenticator rejects a mismatched
   `requestedAttributeSet`.

## Example (Testcontainers + JUnit 5)

```java
@Testcontainers
class BayernIdBrokerSmokeTest {
    @Container
    static KeycloakContainer keycloak = new KeycloakContainer("quay.io/keycloak/keycloak:26.4.7")
            .withRealmImportFile("realm-export.json")
            .withProviderClassesFrom("target/bayernid-plugin.jar");

    @Test
    void oidcLoginSmoke() {
        // drive the OIDC authorization endpoint and assert redirect chain
    }
}
```

## Running

```bash
mvn -pl integration-tests verify
```

The integration suite is deliberately small (smoke only). Keep the 100% coverage
gate on the fast unit tests in the main module.
