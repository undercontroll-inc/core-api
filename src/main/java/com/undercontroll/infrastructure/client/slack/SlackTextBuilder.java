package com.undercontroll.infrastructure.client.slack;

import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class SlackTextBuilder {
    private String type;
    private String text;
    private Boolean emoji;
    private String verbatim;

    SlackTextBuilder() {}

    public SlackText build() {
        return new SlackText(
                type,
                text,
                emoji,
                verbatim);
    }
}
