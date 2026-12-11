package tij.jca.config.xml;

import org.w3c.dom.Document;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

final class XmlDocuments {
    private static final String XSD_11_SCHEMA_LANGUAGE = "http://www.w3.org/XML/XMLSchema/v1.1";

    private XmlDocuments() {
    }

    static Document parse(InputStream input) throws Exception {
        return documentBuilderFactory().newDocumentBuilder().parse(input);
    }

    static Document parseAndValidate(InputStream input) throws Exception {
        byte[] xml = input.readAllBytes();
        schema().newValidator().validate(new StreamSource(new ByteArrayInputStream(xml)));
        return parse(new ByteArrayInputStream(xml));
    }

    private static Schema schema() throws Exception {
        try (InputStream schemaInput = XmlDocuments.class.getResourceAsStream(
                "/tij.jca.config.xml/schema/configuration.xsd"
        )) {
            if (schemaInput == null) {
                throw new IllegalStateException("Missing configuration XSD resource.");
            }

            SchemaFactory factory = SchemaFactory.newInstance(
                    XSD_11_SCHEMA_LANGUAGE,
                    "org.apache.xerces.jaxp.validation.XMLSchema11Factory",
                    XmlDocuments.class.getClassLoader()
            );
            return factory.newSchema(new javax.xml.transform.stream.StreamSource(schemaInput));
        }
    }

    private static DocumentBuilderFactory documentBuilderFactory() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature(XmlConstants.FEATURE__DISALLOW_DOCTYPE_DECL, true);
        factory.setFeature(XmlConstants.FEATURE__EXTERNAL_GENERAL_ENTITIES, false);
        factory.setFeature(XmlConstants.FEATURE__EXTERNAL_PARAMETER_ENTITIES, false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        return factory;
    }
}
