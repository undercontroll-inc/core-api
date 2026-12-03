package com.undercontroll.infrastructure.rest.slack;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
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
}

