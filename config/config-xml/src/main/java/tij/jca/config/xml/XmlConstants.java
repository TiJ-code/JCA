package tij.jca.config.xml;

final class XmlConstants {
    public static final String FORMAT_NAME = "xml";
    public static final String VALUE_TRUE = "true";
    public static final String VALUE_FALSE = "false";

    public static final String FEATURE__DISALLOW_DOCTYPE_DECL = "http://apache.org/xml/features/disallow-doctype-decl";
    public static final String FEATURE__EXTERNAL_GENERAL_ENTITIES = "http://xml.org/sax/features/external-general-entities";
    public static final String FEATURE__EXTERNAL_PARAMETER_ENTITIES = "http://xml.org/sax/features/external-parameter-entities";

    public static final String TAG_CONFIGURATION = "configuration";
    public static final String TAG_APPLICATION = "application";
    public static final String TAG_NAME = "name";
    public static final String TAG_NODE_ID = "node-id";
    public static final String TAG_DATA_DIRECTORY = "data-directory";
    public static final String TAG_LOGGING = "logging";
    public static final String TAG_ENABLED = "enabled";
    public static final String TAG_LEVEL = "level";
    public static final String TAG_OUTPUT = "output";
    public static final String TAG_DATABASES = "databases";
    public static final String TAG_DATABASE = "database";
    public static final String TAG_IMPLEMENTATION = "implementation";
    public static final String TAG_CONNECTION = "connection";
    public static final String TAG_URL = "url";
    public static final String TAG_USERNAME = "username";
    public static final String TAG_PASSWORD = "password";
    public static final String TAG_POOL = "pool";
    public static final String TAG_SIZE = "size";
    public static final String TAG_CONNECTION_TIMEOUT = "connection-timeout";
    public static final String TAG_MIGRATION = "migration";
    public static final String TAG_LOCATION = "location";
    public static final String TAG_STORAGE = "storage";
    public static final String TAG_BINDINGS = "bindings";
    public static final String TAG_BINDING = "binding";
    public static final String TAG_NETWORK = "network";
    public static final String TAG_BIND_ADDRESS = "bind-address";
    public static final String TAG_PORT = "port";
    public static final String TAG_TLS = "tls";
    public static final String TAG_CERTIFICATE = "certificate";
    public static final String TAG_PRIVATE_KEY = "private-key";
    public static final String TAG_OPTIONS = "options";
    public static final String TAG_OPTION = "option";

    public static final String ATTRIBUTE_ID = "id";
    public static final String ATTRIBUTE_VERSION = "version";
    public static final String ATTRIBUTE_ENVIRONMENT = "environment";
    public static final String ATTRIBUTE_KEY = "key";
    public static final String ATTRIBUTE_TYPE = "type";
    public static final String ATTRIBUTE_PROVIDER = "provider";
    public static final String ATTRIBUTE_CLASS = "class";
    public static final String ATTRIBUTE_ENV = "env";
    public static final String ATTRIBUTE_ENABLED = "enabled";
    public static final String ATTRIBUTE_NAME = "name";
    public static final String ATTRIBUTE_REQUIRED = "required";
    public static final String ATTRIBUTE_REF = "ref";

    /**
     * Prevent instantiation of this utility class.
     */
    private XmlConstants() {
    }
}
