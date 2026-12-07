# TP7 : Spring AI, MCP et agent Groq (suite du TP6)

Matière : Architecture MicroServices, filière MPSRCC1, Faculté des Sciences de Sfax.
Auteur : **Abbes Kais**

`calcul-service` et `historique-service` exposent leurs fonctions comme **outils MCP** (`POST /mcp`).
Le nouveau `assistant-service` est un **agent** : il envoie la question au LLM (Groq, `qwen/qwen3.8-27b`),
qui appelle les outils MCP puis répond.

| Module | Port | Rôle |
|---|---|---|
| `eureka-service` | 8761 | Annuaire |
| `config-service` | 9999 | Configuration (dépôt Git) |
| `calcul-service` | 8081 (+ 8083) | REST + gRPC + serveur MCP (`CalculTools`) |
| `historique-service` | 8082 | REST + serveur MCP (`HistoriqueTools`) |
| `assistant-service` | 8084 | Agent (`CalculatriceAgent`) : Groq + client MCP |
| `gateway-service` | 8888 | Passerelle + Swagger des 3 services |

## Captures

### 1. Outils MCP découverts (`GET /assistant/outils`)


<img width="1917" height="967" alt="Capture d&#39;écran 2026-12-07 175034" src="https://github.com/user-attachments/assets/f269ecdc-a292-49b0-8b97-be0c869bf71a" />

### 2. Question en langage naturel (`GET /assistant/chat?question=Bonjour, que sais-tu faire ?` et `GET /assistant/chat?question=5 plus 3 ?`)

<img width="1917" height="963" alt="Capture d&#39;écran 2026-12-07 171957" src="https://github.com/user-attachments/assets/a23a3309-e03f-451a-906f-41742e705e72" />
<img width="1917" height="965" alt="Capture d&#39;écran 2026-12-07 171815" src="https://github.com/user-attachments/assets/1724df64-a6f7-4749-a018-3a31a8e155ff" />

### 3. Erreur gérée : division par zéro (`GET /assistant/chat?question=7 sur 0 = ?`)
L'assistant retourne une réponse `200` expliquant que la division par zéro est impossible et qu'aucune entrée n'est ajoutée à l'historique.

<img width="1917" height="967" alt="Capture d&#39;écran 2026-12-07 172618" src="https://github.com/user-attachments/assets/2a2c7be7-a328-45bd-b078-0863c38aedf7" />

### 4. Traces consoles : `calcul-service` (`MCP somme` / `MCP division`) et `historique-service` (`MCP enregistrerOperation`)
`calcul-service` exécute `somme` et `division 7/0`, tandis que `historique-service` n'enregistre que les opérations réussies (`somme 5 3 = 8.0` et `somme 7 0 = 7.0`), sans trace `enregistrerOperation` pour la division par zéro.

<img width="1891" height="437" alt="Capture d&#39;écran 2026-12-07 172652" src="https://github.com/user-attachments/assets/c6fe2605-1145-45e8-b0a9-63b82cb4ffa4" />
<img width="1917" height="437" alt="Capture d&#39;écran 2026-12-07 172659" src="https://github.com/user-attachments/assets/66b9bc65-399d-41c1-8e09-1a7d799783e7" />

