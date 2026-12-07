# 🌸 Fragrance Engine

A graph-based fragrance recommendation REST API built with Spring Boot and Neo4j. Uses AI-generated vector embeddings to find semantically similar perfumes based on scent notes and fragrance characteristics.

---

-Neo4j Database 
<img width="1282" height="723" alt="image" src="https://github.com/user-attachments/assets/b43aa221-752c-4dc5-94b8-f118e6e57a11" />

-Example query on Neo4j database:
<img width="1301" height="486" alt="image" src="https://github.com/user-attachments/assets/3e5515ef-b352-4853-80cd-8171b3e85a13" />


-Example query of our program: 
http://localhost:8080/api/perfumes/similar?name=YSL%20Myself&limit=3
-Result:
<img width="1802" height="148" alt="image" src="https://github.com/user-attachments/assets/4d71c918-c62e-476f-8847-141a4b9b5186" />


## 🧠 How It Works

When a perfume is added to the system, its name, brand and notes are sent to a locally running Ollama embedding model. Ollama reads the semantic meaning of those words and returns a 768-dimensional vector that mathematically represents the "vibe" of that fragrance. This vector is stored alongside the perfume node in Neo4j.

When a user searches for similar perfumes, Neo4j computes the cosine similarity between the target perfume's vector and every other perfume's vector, returning the closest matches ranked by similarity score.

```
"Fragrance: Bleu de Chanel by Chanel. Scent notes: Grapefruit, Cedar, Incense, Ginger"
        ↓
Ollama (nomic-embed-text)
        ↓
[0.42, 0.91, 0.13, ...] 768 numbers
        ↓
Stored in Neo4j → compared via cosine similarity → similar perfumes returned
```

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Spring Boot 3 | REST API framework |
| Neo4j | Graph database for perfume and note nodes |
| Spring Data Neo4j | Database access layer |
| Spring AI | AI model abstraction layer |
| Ollama (nomic-embed-text) | Local AI embedding model |
| Spring Security | Admin authentication |
| Lombok | Boilerplate reduction |
| Docker | Neo4j containerization |

---

## 🏗️ Architecture

The project follows a strict layered architecture where each layer has a single responsibility:

```
Controller   → handles HTTP routing and input/output only
Service      → business logic, orchestrates operations
Repository   → database access, Cypher queries
Model        → Neo4j node definitions
DTO          → safe data shapes for API consumers
Exception    → global error handling
Config       → security rules
Component    → startup tasks (database seeding)
```

The graph data model in Neo4j:
```
(Perfume) -[:HAS_NOTE]-> (Note)
(Perfume) -[:HAS_NOTE]-> (Note)
```

Shared notes point to the same node — if two perfumes both have Vanilla, they both point to the same Vanilla node in the graph. This is what makes the graph structure meaningful rather than just a relational database alternative.

---

## 🚀 Getting Started

### Prerequisites

- Java 21
- Maven
- Docker
- Ollama

### 1. Clone the repository

```bash
git clone https://github.com/efe-khrmn/fragrance-engine.git
cd fragrance-engine
```

### 2. Install and start Ollama

Download Ollama from [ollama.com](https://ollama.com) and pull the embedding model:

```bash
ollama pull nomic-embed-text
```

Ollama starts automatically on `http://localhost:11434`.

### 3. Start Neo4j with Docker

```bash
docker run --name fragrance-neo4j \
  -p 7474:7474 -p 7687:7687 \
  -e NEO4J_AUTH=neo4j/yourpassword \
  -d neo4j:latest
```

### 4. Configure environment variables

Create a `.env` file in the project root (use `.env.example` as a template):

```
NEO4J_URI=bolt://localhost:7687
NEO4J_USERNAME=neo4j
NEO4J_PASSWORD=yourpassword
ADMIN_USERNAME=admin
ADMIN_PASSWORD=yourpassword
```

### 5. Run the application

```bash
mvn spring-boot:run
```

On first run the database seeder will automatically populate Neo4j with perfume data and generate AI vectors for each perfume via Ollama.

---

## 📡 API Endpoints

### Public Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Health check |
| GET | `/api/perfumes` | Get all perfumes |
| GET | `/api/perfumes/similar?name=X&limit=N` | Find similar perfumes |
| GET | `/api/notes` | Get all notes |
| GET | `/api/notes/{name}` | Get a specific note |

### Admin Only Endpoints

Requires Basic Auth credentials set in your `.env` file.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/perfumes` | Add a new perfume |
| DELETE | `/api/perfumes/{name}` | Delete a perfume |
| POST | `/api/notes` | Add a new note |
| DELETE | `/api/notes/{name}` | Delete a note |

### Example Request — Find Similar Perfumes

```
GET /api/perfumes/similar?name=Bleu de Chanel&limit=3
```

### Example Response

```json
[
  {
    "id": 14,
    "name": "Baccarat Rouge 540",
    "brand": "Maison Francis Kurkdjian",
    "notes": ["Saffron", "Cedar", "Jasmine", "Amberwood"]
  },
  {
    "id": 19,
    "name": "Tobacco Vanille",
    "brand": "Tom Ford",
    "notes": ["Tonka Bean", "Tobacco", "Cacao", "Vanilla"]
  },
  {
    "id": 10,
    "name": "Aventus",
    "brand": "Creed",
    "notes": ["Oakmoss", "Musk", "Birch", "Pineapple"]
  }
]
```

### Example Request — Add a Perfume (Admin)

```
POST /api/perfumes
Authorization: Basic <base64 encoded credentials>
Content-Type: application/json

{
  "name": "Black Orchid",
  "brand": "Tom Ford",
  "notes": ["Black Orchid", "Patchouli", "Vanilla", "Dark Chocolate"]
}
```

---

## 🔒 Security

Read operations are public. Write and delete operations require admin credentials via HTTP Basic Auth. Credentials are loaded from environment variables and never hardcoded.

```
GET  requests  → public, no authentication needed
POST requests  → admin only
DELETE requests → admin only
```

---

## 💡 Key Technical Decisions

**Why Neo4j?**
Fragrance notes are naturally a graph problem. Multiple perfumes share the same notes and those shared connections are meaningful for recommendations. Neo4j stores these as actual graph relationships rather than foreign keys, enabling efficient traversal and native vector similarity search via Cypher.

**Why vector embeddings?**
Simple note matching would treat Vanilla and Tonka Bean as completely unrelated even though they are semantically very similar. Embedding models understand the meaning of words and produce vectors that capture those relationships — so perfumes with similar vibes end up with similar vectors even if their note names don't exactly match.

**Why Ollama?**
Ollama runs embedding models locally — no API key, no cost, no data leaving your machine. For a project at this scale the quality of `nomic-embed-text` is more than sufficient and the cost savings are significant.

**Why return names from the similarity query and fetch separately?**
Spring Data Neo4j does not automatically load relationships when using custom `@Query` annotations. Rather than writing complex Cypher to manually collect relationships, the similarity search returns perfume names and a second `findByName()` call fetches each full object with its notes properly loaded.

---

## 📁 Project Structure

```
src/main/java/com/efe/fragranceengine/
├── component/
│     └── DatabaseSeeder.java       # Populates DB on first run
├── config/
│     └── SecurityConfig.java       # Spring Security rules
├── controller/
│     ├── HealthController.java     # Health check endpoint
│     ├── NoteController.java       # Note endpoints
│     └── PerfumeController.java    # Perfume endpoints
├── dto/
│     ├── CreatePerfumeRequest.java # Incoming request shape
│     ├── NoteDTO.java              # Note response shape
│     └── PerfumeDTO.java           # Perfume response shape
├── exception/
│     ├── DuplicateResourceException.java
│     ├── GlobalExceptionHandler.java
│     └── ResourceNotFoundException.java
├── model/
│     ├── Note.java                 # Neo4j Note node
│     └── Perfume.java             # Neo4j Perfume node
├── repository/
│     ├── NoteRepository.java
│     └── PerfumeRepository.java   # Includes vector similarity query
└── service/
      ├── EmbeddingService.java     # Ollama integration
      ├── NoteService.java
      └── PerfumeService.java
```

---

## 🗺️ Roadmap

- [ ] Enrich embedding descriptions with season, occasion and longevity data
- [ ] Natural language search endpoint
- [ ] JWT authentication replacing Basic Auth
- [ ] Docker Compose for full containerization
- [ ] Swagger / OpenAPI documentation
- [ ] Expand perfume dataset to 500+ entries

---

## 📄 License

MIT License — feel free to use, modify and distribute.
