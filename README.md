# Night Clerk XR

A spatial detective game for PICO OS 6. You stand at the front desk of the Hotel Larkspur at 1 AM and interrogate Walter Pike, the night clerk, about a stolen 1740s violin. Every answer he gives can light up a clue card on a 3D case board floating next to the conversation. When you think you know who did it, make the accusation.

Walter is played by a frontier language model with a hidden case file. He protects his niece and will not mention the elevator until you push him. The game logic (which clues are found, whether the accusation is right) runs in code, never in the model, so the case is always solvable and always fair.

## How it plays
1. Read the setting at the top of the board.
2. Ask Walter questions with the question buttons. His replies appear in the transcript.
3. Clue cards light up on the 3D board as he reveals them. Tap any card or suspect pillar to read it.
4. Accuse Rosa, Desmond or Theo. The verdict says whether you solved it and how many clues you found.

If the network is unavailable, Walter falls back to scripted lines so the game still plays end to end.

## Demo video
https://youtu.be/eWgd8jBU7Lo

## Screenshots
![Case closed](docs/case_closed.png)

## Build and run
Requirements: PICO CLI (`npm i -g @picoxr/pico-cli`), JDK 21, Android SDK 35, PICO Emulator 6.3 or a PICO headset.

```powershell
.\gradlew.bat assembleDebug
pico-cli emulator start
pico-cli app install app\build\outputs\apk\debug\app-debug.apk
pico-cli app launch com.aaronpeterson.nightclerkxr
```

## Architecture
- `content/HomePage.kt`: window with a `SpatialView` case board (clue cards and suspect pillars are ECS entities with collision and interactable components, picked with `detectSpatialTapGesture`) beside a SpatialUI interrogation panel inside `PicoTheme`.
- `content/CaseData.kt`: the case, suspects, clues, question set and offline lines.
- `content/ClerkClient.kt`: posts `{text, history}` to the Night Clerk server and parses `{reply, clues, accused, found}`.
- `backend/server.py` (`POST /chat`): FastAPI, provider chain (Groq gpt-oss-20b, then DeepSeek V3.2 via OpenRouter), deterministic clue and accusation detection, per caller rate limit. The same server also runs the phone version of the game over Twilio ConversationRelay. Run it with `uvicorn server:app` and set `CLERK_ENDPOINT` in `content/Config.kt`.
- `backend/case_file.py`: the hidden case file and Walter's character prompt.

## Built with AI
Built end to end with Claude Code driving the PICO CLI: project scaffolding, emulator lifecycle, builds and verification. The in-game character runs on frontier models.

All people, places and events in the case are fictional.
