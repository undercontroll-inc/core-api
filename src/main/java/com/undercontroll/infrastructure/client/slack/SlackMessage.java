package com.undercontroll.infrastructure.client.slack;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlackMessage {

    private String text;

    private List<SlackBlock> blocks;

    public static SlackMessageBuilder builder() {
        return new SlackMessageBuilder();
    }
}
