package ma.uca.ebank.chatbotservice.controllers;

import ma.uca.ebank.chatbotservice.agents.BankAssistant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final BankAssistant assistant;

    public ChatController(BankAssistant assistant) {
        this.assistant = assistant;
    }

    @GetMapping
    public ChatResponse chat(@RequestParam String question,
            @RequestParam(defaultValue = "default") String conversationId) {
        return new ChatResponse(question, assistant.ask(question, conversationId));
    }
}
