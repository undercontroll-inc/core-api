package com.undercontroll.infrastructure.client.slack;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlackText {

    private String type;
    private String text;
    private Boolean emoji;
    private String verbatim;

    public static SlackTextBuilder builder() {
        return new SlackTextBuilder();
    }
}
