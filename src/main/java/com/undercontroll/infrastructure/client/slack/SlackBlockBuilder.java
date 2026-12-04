package com.undercontroll.infrastructure.client.slack;

import java.util.List;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class SlackBlockBuilder {
    private String type;
    private String block_id;
    private SlackText text;
    private List<SlackText> fields;
    private List<SlackElement> elements;
    private List<SlackElement> accessory;

    SlackBlockBuilder() {}

    public SlackBlock build() {
        return new SlackBlock(
                type,
                block_id,
                text,
                fields,
                elements,
                accessory);
    }
}
