package com.undercontroll.infrastructure.ai;

import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.AssistantMessage.ToolCall;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.definition.ToolDefinition;

final class BudgetedToolCallingManagerTestRecordingManager implements ToolCallingManager {

    final List<List<String>> executed = new ArrayList<>();

    @Override
    public List<ToolDefinition> resolveToolDefinitions(ToolCallingChatOptions chatOptions) {
        return List.of();
    }

    @Override
    public ToolExecutionResult executeToolCalls(Prompt prompt, ChatResponse chatResponse) {
        AssistantMessage assistant = chatResponse.getResult().getOutput();
        executed.add(assistant.getToolCalls().stream().map(ToolCall::name).toList());
        List<Message> history = new ArrayList<>(prompt.getInstructions());
        history.add(assistant);
        history.add(ToolResponseMessage.builder().responses(assistant.getToolCalls().stream()
                .map(call -> new ToolResponse(call.id(), call.name(), "ran:" + call.name()))
                .toList()).build());
        return ToolExecutionResult.builder().conversationHistory(history).build();
    }
}
