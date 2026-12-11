package tij.jca.config.xml;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import tij.jca.config.api.exceptions.ConfigurationException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Provides XML element and value validation helpers used by the loader.
 *
 * @author TiJ
 * @since 0.1.0
 */
final class XmlConfigurationElements {
    /**
     * Prevent instantiation of this utility class.
     */
    private XmlConfigurationElements() {
    }

    /**
     * Finds the single direct child element with the given tag name.
     *
     * @param parent parent element to search
     * @param name child tag name
     * @return the matching child
     * @throws ConfigurationException if no matching child or multiple matching children exist
     */
    static Element requiredChild(Element parent, String name) throws ConfigurationException {
        List<Element> matches = children(parent, name);
        if (matches.size() != 1) {
            throw new ConfigurationException(
                    "Expected exactly one <" + name + "> under <" + parent.getTagName() + ">."
            );
        }
        return matches.getFirst();
    }

    /**
     * Finds an optional direct child element with the given tag name.
     *
     * @param parent parent element to search
     * @param name child tag name
     * @return the matching child, or {@code null} if no matching child exists
     * @throws ConfigurationException if multiple matching children exist
     */
    static Element optionalChild(Element parent, String name) throws ConfigurationException {
        List<Element> matches = children(parent, name);
        if (matches.size() > 1) {
            throw new ConfigurationException(
                    "Expected at most one <" + name + "> under <" + parent.getTagName() + ">."
            );
        }
        return matches.isEmpty() ? null : matches.getFirst();
    }

    /**
     * Returns the direct child elements with the given tag name.
     *
     * @param parent parent element to search
     * @param name child tag name
     * @return matching direct child elements
     */
    static List<Element> children(Element parent, String name) {
        List<Element> matches = new ArrayList<>();
        NodeList nodes = parent.getChildNodes();

        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node instanceof Element element && name.equals(element.getTagName())) {
                matches.add(element);
            }
        }
        return matches;
    }

    /**
     * Reads option elements into a map and rejects duplicate keys.
     *
     * @param element options element
     * @return option key-value pairs
     * @throws ConfigurationException if an option key is missing or duplicated
     */
    static Map<String, String> options(Element element) throws ConfigurationException {
        Map<String, String> values = new LinkedHashMap<>();
        for (Element option : children(element, XmlConstants.TAG_OPTION)) {
            String key = requiredAttribute(option, XmlConstants.ATTRIBUTE_KEY);
            if (values.containsKey(key)) {
                throw new ConfigurationException("Duplicate option key '" + key + "'.");
            }
            values.put(key, option.getTextContent().trim());
        }
        return values;
    }

    /**
     * Reads a required, non-empty, text-only child element.
     *
     * @param parent parent element
     * @param name child tag name
     * @return trimmed child text
     * @throws ConfigurationException if the child is missing, empty, or contains elements
     */
    static String text(Element parent, String name) throws ConfigurationException {
        Element child = requiredChild(parent, name);
        if (hasElementChildren(child)) {
            throw new ConfigurationException("<" + name + "> must contain text only.");
        }

        String value = child.getTextContent().trim();
        if (value.isEmpty()) {
            throw new ConfigurationException("<" + name + "> must not be empty.");
        }
        return value;
    }

    /**
     * Checks that an element has the expected tag name.
     *
     * @param element element to check
     * @param expected expected tag name
     * @throws ConfigurationException if the element is null or has a different name
     */
    static void requireName(Element element, String expected) throws ConfigurationException {
        if (element == null || !expected.equals(element.getTagName())) {
            throw new ConfigurationException("XML root must be <" + expected + ">.");
        }
    }

    /**
     * Reads a required, non-blank attribute.
     *
     * @param element element containing the attribute
     * @param name attribute name
     * @return attribute value
     * @throws ConfigurationException if the attribute is missing or blank
     */
    static String requiredAttribute(Element element, String name) throws ConfigurationException {
        String value = element.getAttribute(name);
        if (value.isBlank()) {
            throw new ConfigurationException(
                    "Missing required attribute '" + name + "' on <" + element.getTagName() + ">."
            );
        }
        return value;
    }

    /**
     * Reads an optional attribute, treating a missing or blank value as absent.
     *
     * @param element element containing the attribute
     * @param name attribute name
     * @return attribute value, or {@link Optional#empty()} if absent or blank
     */
    static Optional<String> optionalAttribute(Element element, String name) {
        if (!element.hasAttribute(name)) {
            return Optional.empty();
        }
        String value = element.getAttribute(name);
        return value.isBlank() ? Optional.empty() : Optional.of(value);
    }

    /**
     * Parses a positive integer.
     *
     * @param value text to parse
     * @param name value name used in the error message
     * @return parsed integer
     * @throws ConfigurationException if the value is not a positive integer
     */
    static int positiveInt(String value, String name) throws ConfigurationException {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 1) {
                throw new NumberFormatException("must be positive");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new ConfigurationException(name + " must be a positive integer.", e);
        }
    }

    /**
     * Parses a positive long integer.
     *
     * @param value text to parse
     * @param name value name used in the error message
     * @return parsed long
     * @throws ConfigurationException if the value is not a positive integer
     */
    static long positiveLong(String value, String name) throws ConfigurationException {
        try {
            long parsed = Long.parseLong(value);
            if (parsed < 1) {
                throw new NumberFormatException("must be positive");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new ConfigurationException(name + " must be a positive integer.", e);
        }
    }

    /**
     * Parses a boolean value, accepting {@code true} or {@code false} without regard to case.
     *
     * @param value text to parse
     * @param name value name used in the error message
     * @return parsed boolean
     * @throws ConfigurationException if the value is neither {@code true} nor {@code false}
     */
    static boolean booleanValue(String value, String name) throws ConfigurationException {
        if (XmlConstants.VALUE_TRUE.equalsIgnoreCase(value)) {
            return true;
        }
        if (XmlConstants.VALUE_FALSE.equalsIgnoreCase(value)) {
            return false;
        }
        throw new ConfigurationException(name + " must be 'true' or 'false'.");
    }

    /**
     * Checks whether an element has any child elements.
     *
     * @param element element to inspect
     * @return {@code true} if it contains a child element
     */
    private static boolean hasElementChildren(Element element) {
        NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element) {
                return true;
            }
        }
        return false;
    }
}
