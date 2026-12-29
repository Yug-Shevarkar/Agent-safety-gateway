package com.example.Agent_safety_gateway.agent;

import com.example.Agent_safety_gateway.gateway.GatewayService;
import com.example.Agent_safety_gateway.shop.ShopService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ChatController {

    private static final String INSTRUCTIONS = """
            You are a customer support agent for an online shop.
            Use the tools to look up orders and give refunds. Never invent order details.
            Report each tool result honestly. If a result says "Not done", tell the customer it was not done.
            """;

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chat;
    private final GatewayService gateway;
    private final ShopService shop;

    public ChatController(ChatClient.Builder builder, GatewayService gateway, ShopService shop) {
        this.chat = builder.build();
        this.gateway = gateway;
        this.shop = shop;
    }

    public record ChatRequest(@NotNull Long customerId,
            @NotBlank @Size(max = 1000) String message) {
    }

    public record ChatReply(String reply, List<ToolCall> toolCalls) {
    }

    @PostMapping("/api/chat")
    public ChatReply chat(@Valid @RequestBody ChatRequest request) {
        SupportTools tools = new SupportTools(gateway, shop, request.customerId());
        String reply;
        try {
            // Once a tool has run, never retry: it could repeat a refund
            reply = ModelRetry.call(() -> chat.prompt()
                    .system(INSTRUCTIONS)
                    .user(request.message())
                    .tools(tools)
                    .call()
                    .content(), () -> tools.calls().isEmpty(), 2000);
        } catch (RuntimeException e) {
            if (!tools.calls().isEmpty()) {
                log.warn("Model failed after a tool call", e);
                reply = "The reply could not be completed. Check toolCalls before asking again.";
            } else if (ModelRetry.isRateLimit(e)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "The AI model is busy. Try again in a minute");
            } else {
                throw e;
            }
        }
        return new ChatReply(reply, tools.calls());
    }
}
