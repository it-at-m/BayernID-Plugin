package de.muenchen.keycloak.custom.broker.saml.mappers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.muenchen.keycloak.custom.broker.saml.mappers.MapperHelper;
import java.util.*;
import javax.xml.datatype.DatatypeFactory;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.broker.saml.SAMLEndpoint;
import org.keycloak.dom.saml.v2.assertion.*;
import org.keycloak.models.IdentityProviderMapperModel;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.junit.jupiter.api.Test;

class TemplateMappersTest {

    private AssertionType buildAssertion() throws Exception {
        AssertionType assertion = new AssertionType("id", DatatypeFactory.newInstance().newXMLGregorianCalendar());
        SubjectType subject = new SubjectType();
        SubjectType.STSubType sub = new SubjectType.STSubType();
        NameIDType nameId = new NameIDType();
        nameId.setValue("nameid-value");
        sub.addBaseID(nameId);
        subject.setSubType(sub);
        assertion.setSubject(subject);

        AttributeStatementType stmt = new AttributeStatementType();
        AttributeType attr = new AttributeType("bPK");
        attr.addAttributeValue(Base64.getEncoder().encodeToString("a::b::extracted".getBytes()));
        AttributeStatementType.ASTChoiceType choice = new AttributeStatementType.ASTChoiceType(attr);
        stmt.addAttribute(choice);
        assertion.addStatement(stmt);
        return assertion;
    }

    private BrokeredIdentityContext contextWith(String template, AssertionType assertion) {
        BrokeredIdentityContext ctx = mock(BrokeredIdentityContext.class);
        Map<String,Object> data = new HashMap<>();
        data.put(SAMLEndpoint.SAML_ASSERTION, assertion);
        when(ctx.getContextData()).thenReturn(data);
        IdentityProviderModel idp = mock(IdentityProviderModel.class);
        when(idp.getAlias()).thenReturn("alias");
        when(ctx.getIdpConfig()).thenReturn(idp);
        return ctx;
    }

    @Test
    void usernameTemplateBasic() throws Exception {
        AssertionType assertion = buildAssertion();
        BrokeredIdentityContext ctx = contextWith(null, assertion);
        IdentityProviderMapperModel mapper = mock(IdentityProviderMapperModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put(CustomUsernameTemplateMapper.TEMPLATE, "${ALIAS}-${NAMEID}-${ATTRIBUTE.bpk}-${UUID}");
        // UsernameTemplateMapper.TEMPLATE field? use literal "template"
        cfg.put("template", "${ALIAS}-${NAMEID}-${ATTRIBUTE.bpk}-${UUID}");
        when(mapper.getConfig()).thenReturn(cfg);
        CustomUsernameTemplateMapper m = new CustomUsernameTemplateMapper();
        m.preprocessFederatedIdentity(mock(KeycloakSession.class), mock(RealmModel.class), mapper, ctx);
        verify(ctx).setModelUsername(anyString());
    }

    @Test
    void idTemplateBasic() throws Exception {
        AssertionType assertion = buildAssertion();
        BrokeredIdentityContext ctx = contextWith(null, assertion);
        IdentityProviderMapperModel mapper = mock(IdentityProviderMapperModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put("template", "${ALIAS}-${NAMEID}-${ATTRIBUTE.bpk}");
        when(mapper.getConfig()).thenReturn(cfg);
        CustomIdTemplateMapper m = new CustomIdTemplateMapper();
        m.preprocessFederatedIdentity(mock(KeycloakSession.class), mock(RealmModel.class), mapper, ctx);
        verify(ctx).setId(anyString());
    }

    @Test
    void emptyTemplateResultsMissingId() throws Exception {
        AssertionType assertion = buildAssertion();
        // assertion with no attributes? use same but template empty
        BrokeredIdentityContext ctx = contextWith(null, assertion);
        IdentityProviderMapperModel mapper = mock(IdentityProviderMapperModel.class);
        Map<String,String> cfg = new HashMap<>();
        cfg.put("template", "");
        when(mapper.getConfig()).thenReturn(cfg);
        CustomIdTemplateMapper m = new CustomIdTemplateMapper();
        m.preprocessFederatedIdentity(mock(KeycloakSession.class), mock(RealmModel.class), mapper, ctx);
        verify(ctx).setId("ID_MISSING_DO_NOT_USE");
    }
}
