import os
import requests
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

app = FastAPI(title="Fove AI Gemini Backend", version="0.2.0")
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
    return {"ok": True, "service": "Fove AI", "provider": "Google Gemini"}

@app.post("/plan")
def plan(req: PlanRequest):
    api_key = os.getenv("GEMINI_API_KEY")
    if not api_key:
        raise HTTPException(status_code=503, detail="Backend is missing GEMINI_API_KEY. Add it in your hosting provider's environment settings.")
    model = os.getenv("GEMINI_MODEL", "gemini-3.8-flash")
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"
    payload = {
        "system_instruction": {
            "parts": [{
                "text": (
                    "You are Fove, a helpful Android assistant. Understand the user's task "
                    "and explain a safe, practical plan in concise steps. This version is "
                    "planning-only: never claim you performed actions on the phone. For "
                    "payments, purchases, sending messages, deleting data, or account changes, "
                    "tell the user to review and confirm manually."
                )
            }]
        },
        "contents": [{"role": "user", "parts": [{"text": req.task}]}],
        "generationConfig": {"temperature": 0.2, "maxOutputTokens": 1200}
    }
    try:
        response = requests.post(
            url,
            headers={"x-goog-api-key": api_key, "Content-Type": "application/json"},
            json=payload,
            timeout=60,
        )
        if not response.ok:
            try:
                detail = response.json().get("error", {}).get("message", response.text)
            except Exception:
                detail = response.text
            raise HTTPException(status_code=502, detail=f"Gemini API error ({response.status_code}): {str(detail)[:500]}")
        data = response.json()
        parts = data.get("candidates", [{}])[0].get("content", {}).get("parts", [])
        answer = "\n".join(p.get("text", "") for p in parts if p.get("text"))
        if not answer:
            raise HTTPException(status_code=502, detail="Gemini returned no text. Try rephrasing your task.")
        return {"ok": True, "message": answer, "provider": "google-gemini", "execution": "planning_only"}
    except HTTPException:
        raise
    except requests.Timeout:
        raise HTTPException(status_code=504, detail="Gemini request timed out. Please try again.")
    except requests.RequestException as exc:
        raise HTTPException(status_code=502, detail=f"Could not reach Gemini: {str(exc)[:300]}")
