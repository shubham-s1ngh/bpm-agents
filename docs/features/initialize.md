# Camunda Spring Boot Agent

## Tech Stack
- Runtime: Java 21 (Spring Boot 4.2.x)
- AI Framework: Spring AI with profile-selectable OpenAI API, Microsoft Foundry, or local Ollama
- Network: Spring RestClient / OpenFeign to Camunda 8 REST API
- Camunda 8.9

## Architecture Decisions
- Use Spring AI's `@Tool` / `ChatClient` Function Calling API for LLM tools.
- Map all process key inputs explicitly to `Long` or `String` types to avoid overflow.
- Return structured Java records for errors instead of throwing raw runtime exceptions.

## Provider profiles

- `openai` is the default profile. Set the API key for the current PowerShell session: `$env:OPENAI_API_KEY = "your-openai-api-key"`
- Select OpenAI explicitly: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=openai"`
- Select Azure OpenAI: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=azure-openai"`; set `AZURE_OPENAI_ENDPOINT` to the Azure OpenAI v1 endpoint ending in `/openai/v1` and provide `AZURE_OPENAI_API_KEY`.
- Select local Ollama: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=ollama"`
- Override OpenAI models with `OPENAI_CHAT_MODEL` and `OPENAI_EMBEDDING_MODEL`; override local models with `OLLAMA_MODEL` and `OLLAMA_EMBEDDING_MODEL`.

## Commands
- Build & Package: `.\mvnw.cmd clean package`
- Run Application: `.\mvnw.cmd spring-boot:run`
- Run Tests: `.\mvnw.cmd test`

No key is committed to the repository. The OpenAI profile requires
`OPENAI_API_KEY`; the Ollama profile requires a running local Ollama instance.

## Token usage

For every request that calls an LLM, the application logs provider-reported
token usage for each execution/report call and a per-conversation total under
`[AI TOKEN USAGE TOTAL]`. This measures actual billed tokens from an OpenAI
response; a local Ollama server may not return usage metadata.
