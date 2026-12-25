# Fove AI

Android 10+ client and a small hosted AI planning API.

## What works in this milestone
- Android task entry and speech-to-text.
- The app sends the task to the HTTPS backend.
- The backend calls the OpenAI API and returns a real AI-generated plan.
- The OpenAI key stays on the backend, never inside the APK.

**This milestone is AI planning only. It does not yet tap, swipe, or operate other apps.** Android automation (Accessibility Service + explicit screen-capture permission) is a separate next milestone.

## Deploy the backend (phone-friendly)
1. Push this repository to GitHub (already done).
2. In Render, create a new **Blueprint** and select this repository. Render reads `render.yaml`.
3. In the Render service environment settings, set `OPENAI_API_KEY` to your OpenAI API key. Never put the key in the Android app or GitHub source.
4. Wait for deployment. Open `https://YOUR-SERVICE.onrender.com/health`; it should return JSON with `"ok": true`.
5. Copy the service's HTTPS URL.

Open Fove AI, paste that URL into **Backend URL**, enter a task, and tap **ASK FOVE**.

OpenAI API usage is billed separately from a ChatGPT subscription. Do not share your API key in this chat.

## Build the Android APK
GitHub Actions builds a debug APK on pushes to main. Download the `Fove-AI-debug-apk` artifact from the latest successful Actions run.
