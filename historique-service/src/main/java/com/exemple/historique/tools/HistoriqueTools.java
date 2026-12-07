package com.exemple.historique.tools;

import com.exemple.historique.model.Operation;
import com.exemple.historique.service.OperationService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** TP7 : outils MCP de historique-service (journal des operations en memoire). */
@Component
public class HistoriqueTools {

    private final OperationService operationService;

    public HistoriqueTools(OperationService operationService) {
        this.operationService = operationService;
    }

    @McpTool(name = "enregistrerOperation",
            description = "Enregistre dans l'historique une operation deja calculee et retourne l'operation creee avec son id")
    public Operation enregistrerOperation(
            @McpToolParam(description = "Operateur : somme, soustraction, produit ou division", required = true) String operateur,
            @McpToolParam(description = "Premier operande a", required = true) int a,
            @McpToolParam(description = "Second operande b", required = true) int b,
            @McpToolParam(description = "Resultat du calcul", required = true) double resultat) {
        System.out.println("[historique-service] MCP enregistrerOperation " + operateur + " " + a + " " + b + " = " + resultat);
        return operationService.ajouter(new Operation(null, operateur, a, b, resultat));
    }

    @McpTool(name = "listerOperations",
            description = "Retourne toutes les operations enregistrees dans l'historique, triees par id")
    public List<Operation> listerOperations() {
        System.out.println("[historique-service] MCP listerOperations");
        return operationService.lister();
    }

    @McpTool(name = "lireOperation",
            description = "Retourne l'operation de l'historique correspondant a un id donne")
    public Operation lireOperation(
            @McpToolParam(description = "Identifiant de l'operation", required = true) int id) {
        System.out.println("[historique-service] MCP lireOperation " + id);
        Operation op = operationService.lire(id);
        if (op == null) {
            throw new IllegalArgumentException("Erreur : operation " + id + " introuvable");
        }
        return op;
    }
}
