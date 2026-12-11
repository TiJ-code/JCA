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

final class XmlConfigurationElements {
    private XmlConfigurationElements() {
    }

    static Element requiredChild(Element parent, String name) throws ConfigurationException {
        List<Element> matches = children(parent, name);
        if (matches.size() != 1) {
            throw new ConfigurationException(
                    "Expected exactly one <" + name + "> under <" + parent.getTagName() + ">."
            );
        }
        return matches.getFirst();
    }

    static Element optionalChild(Element parent, String name) throws ConfigurationException {
        List<Element> matches = children(parent, name);
        if (matches.size() > 1) {
            throw new ConfigurationException(
                    "Expected at most one <" + name + "> under <" + parent.getTagName() + ">."
            );
        }
        return matches.isEmpty() ? null : matches.getFirst();
    }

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

    static void requireName(Element element, String expected) throws ConfigurationException {
        if (element == null || !expected.equals(element.getTagName())) {
            throw new ConfigurationException("XML root must be <" + expected + ">.");
        }
    }

    static String requiredAttribute(Element element, String name) throws ConfigurationException {
        String value = element.getAttribute(name);
        if (value.isBlank()) {
            throw new ConfigurationException(
                    "Missing required attribute '" + name + "' on <" + element.getTagName() + ">."
            );
        }
        return value;
    }

    static Optional<String> optionalAttribute(Element element, String name) {
        if (!element.hasAttribute(name)) {
            return Optional.empty();
        }
        String value = element.getAttribute(name);
        return value.isBlank() ? Optional.empty() : Optional.of(value);
    }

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

    static boolean booleanValue(String value, String name) throws ConfigurationException {
        if (XmlConstants.VALUE_TRUE.equalsIgnoreCase(value)) {
            return true;
        }
        if (XmlConstants.VALUE_FALSE.equalsIgnoreCase(value)) {
            return false;
        }
        throw new ConfigurationException(name + " must be 'true' or 'false'.");
    }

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
