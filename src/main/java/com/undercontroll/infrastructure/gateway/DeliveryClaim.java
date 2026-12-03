package com.undercontroll.infrastructure.gateway;

import com.undercontroll.domain.model.Ticket;
import java.util.UUID;

public record DeliveryClaim(Ticket ticket, UUID lease) {}
