package com.undercontroll.infrastructure.client.slack;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlackBlock {

    private String type;
    private String block_id;

    private SlackText text;

    private List<SlackText> fields;

    private List<SlackElement> elements;

    private List<SlackElement> accessory;

    public static SlackBlockBuilder builder() {
        return new SlackBlockBuilder();
    }
}
