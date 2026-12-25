# Fove AI

Android 10+ client with a hosted Google Gemini AI planning backend.

## Current milestone
- Android task entry and speech-to-text.
- Android app sends tasks to your HTTPS backend.
- Backend calls Google Gemini and returns an AI-generated plan.
- Gemini API key stays on the backend, never inside the APK.

**Important:** This milestone understands tasks and creates plans. It does not yet tap, swipe, or operate other apps. Android automation using an Accessibility Service and user-approved screen capture is a separate next milestone.

## Deploy from an Android phone

### 1. Create a Gemini API key
1. Open [Google AI Studio API keys](https://aistudio.google.com/apikey) in your phone browser.
2. Sign in with your Google account.
3. Create an API key and copy it. Treat it like a password. Never paste it into GitHub, the Android app, or this chat.
4. Google offers a free tier for eligible models/usage, but limits and availability vary by account, region, and model. Check the AI Studio usage and billing page.

### 2. Deploy the backend on Render
1. Open [Render](https://render.com/) and sign in with GitHub.
2. Choose **New +** → **Blueprint**.
3. Connect the repository `itsfoveguy/Fove-AI-`.
4. Render should detect `render.yaml` and create the `fove-ai-api` web service.
5. When asked for `GEMINI_API_KEY`, paste the key from Google AI Studio into the secret/environment field. Do not put it in a source file.
6. Keep `GEMINI_MODEL` as `gemini-3.8-flash` unless that model is unavailable for your key.
7. Deploy and wait until the service is live.

### 3. Connect the Android app
1. Open the Render service and copy its public HTTPS URL, for example `https://fove-ai-api.onrender.com`.
2. Open Fove AI.
3. Paste that URL into **Backend URL** (no trailing slash is needed).
4. Enter a task such as "Explain how to organize my phone home screen" and tap **ASK FOVE**.
5. If the backend is asleep on a free hosting plan, the first request may take a little while.

### Troubleshooting
- Open `https://YOUR-SERVICE.onrender.com/health`. It should return JSON with `"ok": true` and provider `"Google Gemini"`.
- A 503 means the `GEMINI_API_KEY` environment variable is missing.
- A 502 from Gemini usually means the key, model access, quota, or request needs attention. Check the error shown in Fove and your Google AI Studio usage.
- API usage is separate from a ChatGPT subscription. Do not share API keys.

## Build the Android APK
GitHub Actions builds a debug APK on pushes to main. Download the `Fove-AI-debug-apk` artifact from the latest successful Actions run.
