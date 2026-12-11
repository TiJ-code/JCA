package tij.jca.config.xml;

import org.w3c.dom.Document;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.InputStream;
import java.io.ByteArrayInputStream;

/**
 * @author TiJ
 * @since 0.1.0
 */
final class XmlDocuments {
    /**
     * Schema language identifier required to create the XML Schema 1.1 validator
     */
    private static final String XSD_11_SCHEMA_LANGUAGE = "http://www.w3.org/XML/XMLSchema/v1.1";

    /**
     * Prevent instantiation of this utility class.
     */
    private XmlDocuments() {
    }

    /**
     * Parses an XML document using the configured secure parser.
     *
     * @param input XML input stream
     * @return parsed document
     * @throws Exception if the input cannot be parsed
     */
    static Document parse(InputStream input) throws Exception {
        return documentBuilderFactory().newDocumentBuilder().parse(input);
    }

    /**
     * Validates XML against the bundled configuration schema, then parses it.
     *
     * @param input XML input stream
     * @return validated and parsed document
     * @throws Exception if validation or parsing fails
     */
    static Document parseAndValidate(InputStream input) throws Exception {
        byte[] xml = input.readAllBytes();
        schema().newValidator().validate(new StreamSource(new ByteArrayInputStream(xml)));
        return parse(new ByteArrayInputStream(xml));
    }

    /**
     * Loads the bundled configuration schema.
     *
     * @return the XML Schema 1.1 schema
     * @throws Exception if the schema resource is missing or cannot be loaded
     */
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

    /**
     * Creates a document-builder factory with secure XML-processing settings.
     *
     * @return configured document-builder factory
     * @throws Exception if a required security setting cannot be applied
     */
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
