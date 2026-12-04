package com.undercontroll.presentation.rest.request.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CloseTicketRequest(@NotBlank @Size(max = 2000) String resolution) {}
