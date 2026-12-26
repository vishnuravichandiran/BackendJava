# Llama 3.2 Local Voice Assistant

Full-stack local AI chatbot with a **React + Vite + CSS** frontend, **Java Spring Boot** backend, and your local **Ollama (`llama3.2:latest`)** model — complete with voice input (Speech-to-Text) and spoken replies (Text-to-Speech).

## Architecture

```
React + Vite Frontend (port 5173)
   └── /api/* (proxied) ──▶ Java Spring Boot Backend (port 8080)
                                 └── REST API ──▶ Local Ollama (http://127.0.0.1:11434)
                                                      └── llama3.2:latest
```

## Features

- **Chat with local `llama3.2:latest`** with full multi-turn conversation history saved in `localStorage`
- **Mic Button** for instant voice-to-text questions (Web Speech API)
- **Hands-Free Voice Mode** with an animated interactive orb (Listening → Thinking → Speaking)
- **Auto-speak toggle**, per-message **Listen / Stop / Copy**, voice picker, and speech speed slider
- **Markdown & code block rendering** with copy buttons
- **Live Ollama health indicator** and automatic model dropdown

## Prerequisites

- **Ollama** running locally with `llama3.2:latest` pulled (`ollama list`)
- **Java JDK 25** (already installed at `C:\Program Files\Java\jdk-25.0.4.1`)
- **Node.js & npm** (v24 / npm 11 installed)

> No global Maven install needed — the backend includes `mvnw.cmd` (Maven Wrapper).

## How to Run

### 1. Start the Java Spring Boot Backend

```powershell
cd e:\Backend\ollama-voice-chat\backend
.\mvnw.cmd spring-boot:run
```

Runs on: `http://localhost:8080`
- Health check: `GET http://localhost:8080/api/health`
- Models list: `GET http://localhost:8080/api/models`
- Chat endpoint: `POST http://localhost:8080/api/chat`

### 2. Start the React + Vite Frontend

In a second terminal:

```powershell
cd e:\Backend\ollama-voice-chat\frontend
npm run dev
```

Open: `http://localhost:5173` (use **Chrome** or **Edge** for best Web Speech API microphone support).

## Configuration

Edit `backend/src/main/resources/application.properties` to change the Ollama URL, default model, keep-alive duration, or server port:

```properties
server.port=8080
ollama.base-url=http://127.0.0.1:11434
ollama.default-model=llama3.2:latest
ollama.keep-alive=15m
ollama.timeout-seconds=180
```
