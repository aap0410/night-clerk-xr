# Night Clerk XR: Devpost submission text

**Tracks:** Android / Kotlin (Spatial SDK). Also enter University Cup (UW-Parkside MBA) and the Frontier Models category.
**Repo:** https://github.com/aap0410/night-clerk-xr (MIT)
**APK:** https://github.com/aap0410/night-clerk-xr/releases/tag/v0.1.0
**Video:** https://youtu.be/eWgd8jBU7Lo

## Tagline
Interrogate an AI night clerk at 1 AM, light up a 3D clue board, and name the thief.

## Inspiration
Detective games usually hand you a dialogue tree. I wanted a witness who actually talks back, has something to hide, and can still be fair. A hotel front desk at 1 AM felt right for a headset: one person, one counter, and a case board you can reach out and touch.

## What it does
You stand at the front desk of the Hotel Larkspur. A 1740s violin has vanished from room 312. Walter Pike, the night clerk, is played by a frontier language model holding a hidden case file. He is polite, tired, and protective of his niece Rosa, so he will not mention the elevator until you press him.

Every answer can light up a clue card on a 3D case board floating beside the conversation. Tap a card or a suspect pillar to read it. When you are ready, accuse Rosa, Desmond or Theo. The verdict tells you whether you solved it and how many of the six clues you found.

## How I built it
- **Client:** Kotlin on PICO Spatial SDK 6.3. A `SpatialView` holds the case board. Clue cards and suspect pillars are ECS entities with mesh, collision and interactable components, picked with `detectSpatialTapGesture`. The interrogation panel is SpatialUI inside `PicoTheme`.
- **Character:** a FastAPI server runs Walter on Groq (gpt-oss-20b), with DeepSeek V3.2 through OpenRouter as a fallback. The client sends the question and the conversation history; the server returns the reply plus which clues were revealed.
- **Fair play:** the game state never depends on the model remembering anything. Clue reveals and accusations are detected in code from what Walter actually said, and a clue the model tags without revealing does not count. If the network drops, Walter falls back to scripted lines so the game still plays end to end.
- **Built with AI:** Claude Code drove the whole build through the PICO CLI: scaffolding, emulator lifecycle, builds, installs, UI automation for testing, spatial screenshots and the demo recording.

## Challenges
- The emulator crashed in the GPU driver on my desktop, so I moved testing to a laptop and ran the emulator in the signed-in desktop session so app windows render.
- My first 3D board was too big and covered the buttons. I scaled the pieces down and kept them inside the window.
- A language model will happily tag a clue it did not reveal. I added a guard so the hidden elevator clue only counts when Walter actually says it.

## Accomplishments
A full playable case in a headset: live AI dialogue, a spatial board that reacts to what the character says, and a verdict you earn.

## What I learned
Keep the model in charge of voice and personality, and keep the rules in code. That split is what makes an AI character fun instead of random.

## What's next
Voice input so you can question Walter out loud, more cases with new staff at the hotel, and hand tracking to pin clue cards to the wall.

## Built with
kotlin, pico-spatial-sdk, jetpack-compose, android, fastapi, python, groq, openrouter, deepseek, claude-code, pico-cli
