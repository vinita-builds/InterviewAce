# InterviewAce – Android Mock Interview Practice Application

InterviewAce is an Android-based mock interview practice application designed to help users prepare for interviews through question practice and answer evaluation.

## Technologies Used

- Java
- XML
- SQLite
- Python
- FastAPI
- Pydantic

## Features

- Interview question practice
- Different interview categories
- Answer evaluation using a demo/rule-based scoring system
- Feedback, strengths and improvement suggestions
- Score generation and progress tracking

## Project Structure

```
InterviewAce/
├── android/       # Android app (Java, XML, SQLite)
└── ai_backend/    # Python FastAPI backend
```

## Backend

The Python backend provides REST API endpoints:

- `GET /` – Backend status
- `GET /health` – Health check
- `POST /evaluate-answer` – Evaluates submitted answers

## Evaluation Method

The current backend uses word-count checks, keyword matching and category-specific rules to generate scores and feedback. It does not currently use an external generative AI model.

## Project Goal

To provide a simple platform for practising interview questions and improving answer quality.
