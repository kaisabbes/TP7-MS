package com.exemple.assistant.controller;

import com.exemple.assistant.agent.CalculatriceAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/assistant")
public class AssistantController {

    private final CalculatriceAgent agent;

    public AssistantController(CalculatriceAgent agent) {
        this.agent = agent;
    }

    /** Liste des outils MCP decouverts (verification D.5). */
    @GetMapping("/outils")
    public List<String> outils() {
        return agent.nomsOutils();
    }

    /** Question en langage naturel : GET /assistant/chat?question=...&conversationId=... */
    @GetMapping("/chat")
    public Map<String, String> chat(@RequestParam String question,
                                    @RequestParam(defaultValue = "default") String conversationId) {
        return Map.of("conversationId", conversationId,
                "question", question,
                "reponse", agent.demander(conversationId, question));
    }

    /** Variante POST : corps JSON {"question": "...", "conversationId": "..."}. */
    @PostMapping("/chat")
    public Map<String, String> chatPost(@RequestBody Map<String, String> corps) {
        String id = corps.getOrDefault("conversationId", "default");
        String question = corps.get("question");
        return Map.of("conversationId", id, "question", question,
                "reponse", agent.demander(id, question));
    }
}
