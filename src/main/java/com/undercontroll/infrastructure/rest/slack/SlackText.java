package com.undercontroll.infrastructure.rest.slack;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlackText {

    private String type;
    private String text;
    private Boolean emoji;
    private String verbatim;
}

