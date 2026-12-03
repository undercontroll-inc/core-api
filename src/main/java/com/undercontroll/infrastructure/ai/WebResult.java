package com.undercontroll.infrastructure.ai;

import java.util.List;

public record WebResult(String heading, String summary, List<String> related, String source) {
}
