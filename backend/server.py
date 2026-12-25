import os
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from openai import OpenAI

app = FastAPI(title="Fove AI Backend", version="0.1.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

class PlanRequest(BaseModel):
    task: str = Field(min_length=1, max_length=4000)

@app.get("/health")
def health():
    return {"ok": True, "service": "Fove AI"}

@app.post("/plan")
def plan(req: PlanRequest):
    key = os.getenv("OPENAI_API_KEY")
    if not key:
        raise HTTPException(status_code=503, detail="Server is missing OPENAI_API_KEY.")
    try:
        client = OpenAI(api_key=key)
        response = client.chat.completions.create(
            model=os.getenv("OPENAI_MODEL", "gpt-4.1-mini"),
            messages=[
                {"role": "system", "content": (
                    "You are Fove, a helpful Android assistant. Understand the user's task. "
                    "For this first version, explain a safe, practical plan in concise steps. "
                    "Do not claim you performed actions on the phone. If the task involves "
                    "payments, purchases, sending messages, deleting data, or account changes, "
                    "tell the user to review and confirm manually."
                )},
                {"role": "user", "content": req.task},
            ],
            temperature=0.2,
        )
        answer = response.choices[0].message.content or "I couldn't produce a response."
        return {"ok": True, "message": answer, "execution": "planning_only"}
    except Exception as exc:
        raise HTTPException(status_code=502, detail=f"AI request failed: {str(exc)[:300]}")
