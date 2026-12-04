package com.undercontroll.infrastructure.client.slack;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlackElement {

    private String type;
    private String text;

    public static SlackElementBuilder builder() {
        return new SlackElementBuilder();
    }
}
