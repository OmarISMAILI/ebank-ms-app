package net.ismaili.ebankbot.agents;

import jakarta.servlet.http.HttpSession;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class EbankAIAgent {
    private ChatClient chatClient;

    public EbankAIAgent(ChatClient.Builder chatClient, ChatMemory chatMemory, ToolCallbackProvider tools) {
        this.chatClient = chatClient
                .defaultSystem("""
                            Vous un assistant qui se charge de répondre aux question
                            de l'utilisateur a propos des clients et des comptes bancaires en fonction du contexte fourni.
                            Si aucun contexte n'est fourni, répond avec JE NE SAIS PAS.
                            Réponds de manière très concise.
                            Pour les listes, utilise un tableau compact.
                            Évite les explications inutiles.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(tools)
                .build();
    }

    public String chat(String query, String conversationId){
        return chatClient.prompt(query)
                .advisors(a->a.param(MemoryAdvisor.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
    public Flux<String> chatStream(String query, String conversationId){
        return chatClient.prompt(query)
                .advisors(a->a.param(MemoryAdvisor.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }
}
