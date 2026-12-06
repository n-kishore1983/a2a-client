package com.learning.a2aclient.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class A2AController {

    private final ChatClient routingChatClient;

    public A2AController(ChatClient routingChatClient) {
        this.routingChatClient = routingChatClient;
    }

    @PostMapping("/ask")
    public String ask(@RequestBody String question) {
        return routingChatClient.prompt().user(question).call().content();
    }
}
