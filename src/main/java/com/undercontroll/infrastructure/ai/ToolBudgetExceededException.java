package com.undercontroll.infrastructure.ai;

final class ToolBudgetExceededException extends RuntimeException {

    ToolBudgetExceededException(int rounds) {
        super("Ana kept calling tools after " + rounds + " rounds");
    }
}
