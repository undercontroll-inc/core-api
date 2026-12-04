package com.undercontroll.infrastructure.client.slack;

import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class SlackElementBuilder {
    private String type;
    private String text;

    SlackElementBuilder() {}

    public SlackElement build() {
        return new SlackElement(
                type,
                text);
    }
}
