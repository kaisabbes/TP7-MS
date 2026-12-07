package com.exemple.assistant.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * TP7 : l'agent. Un ChatClient relie au LLM (Groq), qui peut appeler les outils
 * MCP de calcul-service et historique-service, avec une memoire par conversation.
 */
@Component
public class CalculatriceAgent {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant d'une calculatrice distribuee.
            Pour TOUT calcul (somme, soustraction, produit, division) tu DOIS utiliser les outils
            de calcul : ne calcule jamais toi-meme, meme pour une operation simple.
            Apres chaque calcul reussi, enregistre l'operation dans l'historique avec l'outil
            enregistrerOperation. Si un outil renvoie une erreur, explique-la a l'utilisateur
            sans enregistrer l'operation.
            Pour consulter l'historique, utilise listerOperations ou lireOperation.
            Reponds en francais, de facon courte.
            """;

    private final ChatClient chatClient;
    private final ToolCallbackProvider tools;

    public CalculatriceAgent(ChatModel chatModel, ToolCallbackProvider tools) {
        this.tools = tools;
        ChatMemory memoire = MessageWindowChatMemory.builder().maxMessages(20).build();
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(tools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memoire).build())
                .build();
    }

    /** Pose une question a l'agent ; conversationId isole la memoire de chaque conversation. */
    public String demander(String conversationId, String question) {
        return chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    /** Noms des outils decouverts via MCP. */
    public java.util.List<String> nomsOutils() {
        return Arrays.stream(tools.getToolCallbacks())
                .map(t -> t.getToolDefinition().name())
                .sorted()
                .toList();
    }
}
