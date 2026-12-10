package tij.jca.config.api.node;

import tij.jca.config.api.value.ConfigValue;

public sealed interface IConfigNode permits ConfigArray, ConfigObject, ConfigValue {
    ConfigNodeType type();
}
