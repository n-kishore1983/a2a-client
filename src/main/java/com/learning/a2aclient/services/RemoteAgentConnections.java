package com.learning.a2aclient.services;

import com.learning.a2aclient.configs.RemoteAgentsProperties;
import io.a2a.A2A;
import io.a2a.client.Client;
import io.a2a.client.ClientEvent;
import io.a2a.client.TaskEvent;
import io.a2a.client.config.ClientConfig;
import io.a2a.client.transport.jsonrpc.JSONRPCTransport;
import io.a2a.client.transport.jsonrpc.JSONRPCTransportConfig;
import io.a2a.spec.*;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

@Service
public class RemoteAgentConnections {
    private final Map<String, AgentCard> agentCards = new HashMap<>();

    public RemoteAgentConnections(RemoteAgentsProperties properties) throws URISyntaxException {
        // Discover remote agents at startup (see Agent Discovery section above)
        for (String url : properties.urls()) {
            String path = new URI(url).getPath();
            AgentCard card = A2A.getAgentCard(url, path + ".well-known/agent-card.json", null);
            this.agentCards.put(card.name(), card);
        }
    }

    @Tool(description = "Sends a task to a remote agent. Use this to delegate work to specialized agents.")
    public String sendMessage(
            @ToolParam(description = "The name of the agent") String agentName,
            @ToolParam(description = "The task description to send") String task) throws ExecutionException, InterruptedException, TimeoutException {

        AgentCard agentCard = this.agentCards.get(agentName);

        // Create A2A message
        Message message = new Message.Builder()
                .role(Message.Role.USER)
                .parts(List.of(new TextPart(task, null)))
                .build();

        // Use A2A Java SDK Client
        CompletableFuture<String> responseFuture = new CompletableFuture<>();

        BiConsumer<ClientEvent, AgentCard> responseConsumer = (event, card) -> {
            TaskEvent taskEvent = (TaskEvent) event;
            responseFuture.complete(taskEvent.getTask()
                    .getArtifacts()
                    .stream()
                    .map(Artifact::parts)
                    .map(this::extractText)
                    .collect(Collectors.joining("\n")));
        };
        Client client = Client.builder(agentCard)
                .clientConfig(new ClientConfig.Builder()
                        .setAcceptedOutputModes(List.of("text"))
                        .build())
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .addConsumers(List.of(responseConsumer))
                .streamingErrorHandler(responseFuture::completeExceptionally)
                .build();

        client.sendMessage(message);
        return responseFuture.get(60, TimeUnit.SECONDS);
    }

    public String getAgentDescriptions() {
        return agentCards.values().stream()
                .map(card -> card.name() + ": " + card.description())
                .collect(Collectors.joining("\n"));
    }

    private String extractText(List<Part<?>> parts) {
        return parts
                .stream()
                .filter(TextPart.class::isInstance)
                .map(TextPart.class::cast)
                .map(TextPart::getText)
                .collect(Collectors.joining("\n"));
    }



}
