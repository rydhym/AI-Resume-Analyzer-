# 🤖 AI Resume Analyzer

> **Java Capstone Project** — An AI-powered resume analyzer that uses a custom-trained NLP engine to score, critique, and improve resumes. No external AI APIs — everything runs locally.

![Java](https://img.shields.io/badge/Java-17+-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green?logo=springboot)
![React](https://img.shields.io/badge/React-18-blue?logo=react)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## 📋 Features

- **Resume Upload** — Drag & drop PDF, DOCX, or TXT files (max 5MB)
- **AI Analysis Engine** (100% Java, zero external APIs):
  - 🔍 Section detection with regex pattern matching
  - 🎯 Skill extraction using 500+ skill dictionary
  - 📊 ATS compatibility scoring (9 weighted dimensions)
  - 🔗 Job description matching via TF-IDF + Cosine Similarity
  - 💡 Rule-based suggestion generation (TIP / WARN / GAP)
- **Results Dashboard** — Overall score, ATS score, job match score
- **Section Breakdown** — Experience, Education, Skills, Formatting
- **Skills Analysis** — Detected skills (green) + missing skills (gray)
- **Actionable Suggestions** — 7-8 specific improvement tips
- **Dark Theme UI** — Premium design with JetBrains Mono + Syne fonts

---

## 🏗️ Architecture

```
                    ┌─────────────────────┐
                    │   React Frontend    │
                    │   (Port 3000)       │
                    └────────┬────────────┘
                             │ REST API
                    ┌────────▼────────────┐
                    │  Spring Boot API    │
                    │  (Port 8080)        │
                    └────────┬────────────┘
                             │
            ┌────────────────┼────────────────┐
            ▼                ▼                ▼
    ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
    │ Apache Tika  │ │ NLP Engine   │ │  Suggestion   │
    │ (PDF/DOCX)   │ │ (Java AI)    │ │  Engine       │
    └──────────────┘ └──────┬───────┘ └──────────────┘
                            │
              ┌─────────────┼─────────────┐
              ▼             ▼             ▼
      ┌────────────┐ ┌───────────┐ ┌───────────┐
      │ ATS Scorer │ │ TF-IDF    │ │  Skill    │
      │ (Rules)    │ │ Matcher   │ │ Extractor │
      └────────────┘ └───────────┘ └───────────┘
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 17+ · Spring Boot 3.x · Maven |
| **AI Engine** | Apache OpenNLP · Custom NLP Pipeline |
| **Text Parsing** | Apache Tika (PDF/DOCX/TXT) |
| **Job Matching** | TF-IDF + Cosine Similarity (pure Java) |
| **Frontend** | React 18 · Vanilla CSS |
| **Fonts** | JetBrains Mono · Syne (Google Fonts) |

---

## 📁 Project Structure

```
resume-ai/
├── backend/
│   ├── src/main/java/com/resumeai/
│   │   ├── ResumeAiApplication.java         # Spring Boot entry
│   │   ├── ai/
│   │   │   ├── ResumeAnalyzer.java          # Master orchestrator
│   │   │   ├── TextExtractionService.java   # Tika text extraction
│   │   │   ├── SectionParser.java           # Section detection
│   │   │   ├── SkillExtractor.java          # 500+ skill matching
│   │   │   ├── ATSScorer.java               # 9-dimension ATS scorer
│   │   │   ├── JobMatcher.java              # TF-IDF + cosine similarity
│   │   │   └── SuggestionEngine.java        # Rule-based suggestions
│   │   ├── controller/
│   │   │   └── ResumeController.java        # REST endpoints
│   │   ├── security/
│   │   │   └── SecurityConfig.java          # CORS + security config
│   │   ├── model/                           # JPA entities
│   │   ├── dto/                             # Data transfer objects
│   │   └── repository/                      # Data access layer
│   ├── src/main/resources/
│   │   ├── application.yml                  # App configuration
│   │   └── data/
│   │       └── skills-database.json         # 500+ skills (13 categories)
│   ├── pom.xml                              # Maven dependencies
│   └── run.ps1                              # PowerShell start script
├── frontend/
│   ├── src/
│   │   ├── App.js                           # Main app component
│   │   ├── index.css                        # Global dark theme
│   │   └── components/
│   │       ├── Header.js                    # Brand bar
│   │       ├── Stepper.js                   # 3-step progress
│   │       ├── UploadPanel.js               # File upload (drag & drop)
│   │       ├── LoadingPanel.js              # Analysis animation
│   │       └── ResultsPanel.js              # Results dashboard
│   └── package.json
├── start.bat                                # One-click Windows launcher
├── .gitignore
└── README.md
```

---

## 🚀 Quick Start

### Prerequisites

- **Java 17+** — [Download](https://adoptium.net/) · Check: `java -version`
- **Node.js 16+** — [Download](https://nodejs.org/) · Check: `node -v`
- Maven is **NOT** needed — the run script downloads it automatically

### Setup

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/resume-ai.git
cd resume-ai
```

### Start the Backend

```powershell
cd backend
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

> ⏳ First run downloads Maven + all Java dependencies (~3-5 minutes).  
> Wait for `Resume AI Analyzer is running!` message.

### Start the Frontend (new terminal)

```bash
cd frontend
npm install    # first time only
npm start
```

### Open the App

Visit **http://localhost:3000** in your browser.

---

## 🧪 How to Use

1. **Upload** a resume file (PDF, DOCX, or TXT)
2. Optionally paste a **job description** for match scoring
3. Click **"Run analysis →"**
4. View your **scores**, **detected skills**, and **improvement suggestions**

---

## 🧠 AI Engine — How It Works

The analysis engine is built entirely in Java with **zero external API calls**:

### Pipeline

| Step | Component | What It Does |
|------|-----------|-------------|
| 1 | `TextExtractionService` | Apache Tika extracts text from PDF/DOCX/TXT |
| 2 | `SectionParser` | Regex patterns identify sections (Experience, Education, Skills, etc.) |
| 3 | `SkillExtractor` | Matches text against 500+ skill dictionary with word-boundary detection |
| 4 | `ATSScorer` | 9 weighted rules score ATS compatibility (0-100) |
| 5 | `JobMatcher` | TF-IDF vectorization + cosine similarity for job matching |
| 6 | `SuggestionEngine` | Rule engine generates TIP/WARN/GAP improvement suggestions |
| 7 | `ResumeAnalyzer` | Orchestrates pipeline, computes weighted overall score |

### ATS Scoring Rubric

| Dimension | Weight | Measures |
|-----------|--------|----------|
| Contact Info | 10% | Email, phone, LinkedIn present |
| Section Structure | 15% | Standard section headers |
| Skills Section | 15% | Number and relevance of skills |
| Experience Quality | 20% | Bullet points, metrics, action verbs |
| Education | 10% | Degree, GPA, dates |
| Formatting | 10% | Clean structure, proper length |
| Action Verbs | 10% | Strong verbs (led, developed, improved...) |
| Resume Length | 5% | Ideal 300-800 words |
| Date Formats | 5% | Properly formatted dates |

### TF-IDF + Cosine Similarity

The job matching algorithm is implemented from scratch:

```
TF(t, d)  = count(t in d) / totalTerms(d)
IDF(t)    = log(totalDocs / docsContaining(t))
TF-IDF(t) = TF × IDF

Similarity = (A · B) / (|A| × |B|)
```

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/analyze` | Upload resume + optional JD → analysis JSON |
| `GET` | `/api/health` | Server status check |

### Example Request

```bash
curl -X POST http://localhost:8080/api/analyze \
  -F "resume=@resume.pdf" \
  -F "jobDescription=Looking for a Java developer..."
```

---

## 👥 Team

**Capstone Project — Unit 6**

| Member | Role |
|--------|------|
| | |
| | |
| | |

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.
