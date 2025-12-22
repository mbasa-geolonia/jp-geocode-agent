# jp-geocode-agent

Spring Boot + Spring AI agent that geocodes Japanese addresses by calling an MCP Server tool: `mapfan_search_address`.

## Prerequisites
- Java 17+
- Maven 3.9+
- Access from this app to:
  - OpenAI API (internet)
  - MCP server on your LAN: `http://marionomac-mini.local/mcpLocation/mcp`

## Configure
Set your OpenAI key:

```bash
export OPENAI_API_KEY="YOUR_KEY"
```

## Run
```bash
mvn spring-boot:run
```

## Test
```bash
curl -s http://localhost:8080/api/geocode \
  -H "Content-Type: application/json" \
  -d '{"address":"東京都千代田区丸の内1-9-1"}'
```

## Notes
- The MCP server does *not* need to be exposed to the internet. The tool call is executed by this backend, not by the model.
