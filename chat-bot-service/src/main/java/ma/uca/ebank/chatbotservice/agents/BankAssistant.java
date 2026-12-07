package ma.uca.ebank.chatbotservice.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

/** Assistant : le modele choisit les outils MCP a appeler, avec une memoire par conversation. */
@Service
public class BankAssistant {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant d'une banque. Tu reponds aux questions sur les beneficiaires et les virements.
            Utilise uniquement les donnees retournees par les outils et n'invente rien.
            Designe un beneficiaire par son nom et son prenom plutot que par son identifiant.
            Tu peux seulement consulter les donnees : tu ne peux ni creer ni modifier un virement.
            Reponds brievement, dans la langue de la question. Les montants sont en dirhams (DH).
            Ecris en texte simple, sans mise en forme Markdown.
            """;

    private final ChatClient chatClient;

    public BankAssistant(ChatClient.Builder builder, ToolCallbackProvider mcpTools, ChatMemory chatMemory) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(mcpTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
