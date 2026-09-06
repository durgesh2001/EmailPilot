# ✈️ EmailPilot — AI-Powered Support Communication Assistant

> An enterprise-grade, context-aware AI communication platform that automatically ingests, categorizes, prioritizes, and drafts professional support email responses using Retrieval-Augmented Generation (RAG) and Google Gemini AI.

---

## 🌟 Key Features

* 📩 **Automated Inbound Ingestion**: Periodically polls Gmail/IMAP mailboxes for support-related queries (`Support`, `Query`, `Request`, `Help`).
* 🤖 **Cognitive AI Classification**: Leverages **Google Gemini 1.5 Flash** for dynamic sentiment analysis (`POSITIVE`, `NEGATIVE`, `NEUTRAL`) and priority determination (`URGENT`, `NORMAL`).
* 🧠 **RAG-Grounded Auto-Drafting**: Uses an internal knowledge base context engine to generate empathetic, accurate, and concise reply drafts.
* ⚡ **Dynamic Priority Queue**: Automatically prioritizes unresolved urgent tickets (e.g., system downtime, checkout crashes) at the top of the queue.
* 📊 **Executive Analytics Dashboard**: Single-pane dashboard displaying trailing 24-hour metrics (total received, pending backlog, resolved tickets) alongside extracted customer metadata (phone, secondary email, sentiment).
* ✏️ **Review & Edit Workspace**: Allows human agents to review, edit, and approve AI-generated draft responses before dispatching.

---

## 🏗️ Architecture & Data Flow

```text
  [ Gmail / IMAP Inbox ] ──( 30s Polling Cycle )──> [ Spring Boot Email Worker ]
                                                              │
                                                              ▼
                                                 [ Google Gemini 1.5 Flash ]
                                                    ├── Sentiment Analysis
                                                    ├── Priority Assessment
                                                    └── Entity Extraction
                                                              │
                                                              ▼
  [ React Dashboard UI ] <──( REST API Endpoints )── [ PostgreSQL Database ]
   ├── Priority Queue List                            (Urgency Priority Sorting)
   ├── Extracted Metadata View
   └── Live Draft Editor
```

## 🌟 Dashboard Preview
<img width="1337" height="612" alt="image" src="https://github.com/user-attachments/assets/9271b259-9453-4f26-be0e-1a39f0ff5226" />

## 🌟 AI Reply Preview
<img width="817" height="542" alt="image" src="https://github.com/user-attachments/assets/5527506f-218d-4ee5-879c-60c5971d1b13" />
