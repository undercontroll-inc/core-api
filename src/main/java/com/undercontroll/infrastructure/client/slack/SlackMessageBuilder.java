package com.undercontroll.infrastructure.client.slack;

import java.util.List;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class SlackMessageBuilder {
    private String text;
    private List<SlackBlock> blocks;

    SlackMessageBuilder() {}

    public SlackMessage build() {
        return new SlackMessage(
                text,
                blocks);
    }
}
