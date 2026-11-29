from typing import List
from fastapi import FastAPI
from pydantic import BaseModel


app = FastAPI(
    title="InterviewAce AI Backend",
    description="AI-based interview practice backend",
    version="1.0.0"
)


class InterviewRequest(BaseModel):
    question: str
    answer: str
    category: str = "General"


class InterviewResponse(BaseModel):
    score: int
    feedback: str
    strengths: List[str]
    improvements: List[str]
    ai_type: str


@app.get("/")
def home():
    return {
        "app": "InterviewAce AI Backend",
        "status": "running",
        "ai_type": "DEMO/RULE-BASED AI"
    }


@app.get("/health")
def health_check():
    return {
        "status": "healthy"
    }


@app.post("/evaluate-answer", response_model=InterviewResponse)
def evaluate_answer(request: InterviewRequest):
    answer = request.answer.strip()
    words = answer.split()
    word_count = len(words)

    if not answer:
        return InterviewResponse(
            score=0,
            feedback="No answer was provided. Try answering the question clearly.",
            strengths=[],
            improvements=[
                "Provide an answer",
                "Use complete sentences",
                "Explain your thoughts clearly"
            ],
            ai_type="DEMO/RULE-BASED AI"
        )

    score = 40
    strengths = []
    improvements = []

    if word_count >= 10:
        score += 20
        strengths.append("The answer contains enough detail.")
    else:
        improvements.append("Give a more detailed answer.")

    if word_count >= 25:
        score += 15
        strengths.append("The answer shows good explanation skills.")

    keywords = [
        "because",
        "example",
        "experience",
        "learned",
        "team",
        "problem",
        "solution",
        "project",
        "improve"
    ]

    matched_keywords = [
        keyword for keyword in keywords
        if keyword in answer.lower()
    ]

    if matched_keywords:
        score += 15
        strengths.append("The answer includes relevant supporting points.")

    if request.category.lower() == "hr":
        if "experience" in answer.lower() or "project" in answer.lower():
            strengths.append("The answer includes personal or project-related context.")
        else:
            improvements.append("Add a personal experience or project example.")

    if request.category.lower() == "technical":
        if "because" in answer.lower() or "example" in answer.lower():
            strengths.append("The answer attempts to explain the concept.")
        else:
            improvements.append("Explain the concept with an example.")

    score = min(score, 100)

    if score >= 80:
        feedback = "Excellent answer. Your response is detailed and relevant."
    elif score >= 60:
        feedback = "Good answer. Add a little more clarity and supporting detail."
    elif score >= 40:
        feedback = "Your answer is a good start, but it needs more explanation."
    else:
        feedback = "More practice is recommended. Try answering in complete sentences."

    if not strengths:
        strengths.append("You attempted to answer the question.")

    if not improvements:
        improvements.append("Continue practicing clear and confident answers.")

    return InterviewResponse(
        score=score,
        feedback=feedback,
        strengths=strengths,
        improvements=improvements,
        ai_type="DEMO/RULE-BASED AI"
    )