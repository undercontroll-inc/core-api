package com.undercontroll.domain.model;

import com.undercontroll.domain.model.order.Order;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Demand {

    private Integer id;

    private Long quantity;

    private ComponentPart component;

    private Order order;

}
