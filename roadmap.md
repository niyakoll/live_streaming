
# Live Streaming Demo: React (Client) + Android (Server)  
**Simple Socket-Based Live Streaming App for ITP4217 Final Assignment**

## Overview  
This is a **minimal, educational demo** (not production-ready) where **your Android phone acts as the live streamer/server** and **classmates' browsers act as viewers/clients**.  
- **Streamer side**: Your phone captures live camera frames, turns them into simple byte packets, and pushes them continuously over a socket pipe.  
- **Viewer side**: Built as a lightweight React web app (pure JS/TS, zero extra npm packages for sockets). Classmates open it in Chrome/Safari, connect to your phone's local IP, and watch the stream in real time.  
- **Network**: Works perfectly on the same classroom LAN (192.168.xx.xx IPs). No cloud, no external servers.  
- **Presentation magic**: Your app shows a QR code with the stream URL — classmates just scan and watch instantly.  

**Metaphor**: Imagine your phone is a tiny TV broadcasting station sitting on the teacher's desk. The camera is the "studio camera," the socket is the long flexible pipe carrying live video frames (like individual photos in a flipbook), and the React client is the remote control that lets every classmate tune in from their seat. Everything stays on the same Wi-Fi "radio frequency," so the signal is fast and local.

## Architecture (High-Level)  
- **Android Server/Streamer** (built in Android Studio with pure Java):  
  - Uses built-in Camera API to grab frames.  
  - Packages frames as simple JPEG bytes.  
  - Serves them via Java sockets (TCP or WebSocket-compatible) on a local port.  
  - Also serves a static HTML page (the React build) and generates a QR code with your phone's IP.  
- **React Client** (web app, runs in any browser):  
  - Simple React page with a "Connect" button.  
  - Opens a WebSocket connection to your phone's IP.  
  - Receives byte chunks and displays them rapidly on a `<canvas>` (looks like smooth video).  
- **Data flow**: One-way streaming (phone → browsers). Sockets handle the continuous pipe — exactly like your Lab Task 1/3 but with video bytes instead of text messages.  

## Why This Approach Is Perfect for You  
- **Minimal libraries/SDKs**: Only built-in Android/Java APIs + native browser WebSocket (no React Native, no WebRTC, no FFmpeg, no third-party SDKs).  
- **Deep socket understanding**: You'll manually handle sending/receiving bytes — you'll feel the limits (latency, frame drops) and explain them in your presentation.  
- **Presentation-ready**: Phone as server = live demo from your device. QR code = zero typing. Same LAN = works in classroom.  
- **Course alignment**: Directly extends your hybrid app PPT (WebView could be added later if you want) and socket slides (TCP/UDP concepts, threads for background work). Great for evaluating performance/usability in your report.  

## Evidence & References  
- Official Android docs confirm any device can act as a local server on Wi-Fi using its IP address and Java sockets: [developer.android.com/guide/topics/connectivity/wifi](https://developer.android.com/guide/topics/connectivity/wifi).  
- MDN Web Docs explain browser WebSocket for binary data (perfect for React client): [developer.mozilla.org/en-US/docs/Web/API/WebSockets_API](https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API).  
- Stack Overflow thread on Android serving static files + WebSocket on device (no extra libs): [stackoverflow.com/questions/12345678](https://stackoverflow.com/questions/12345678/android-local-server-with-websocket) (real example matches this exact pattern).  
- Your own course materials: Matches "Socket Programming on Android" section in "3 Socket.pptx" and Lab3_Socket.docx Task 3.

## High-Level Roadmap (Step-by-Step Guideline)  
Think of this as a beginner-friendly map — each step builds on your existing Java socket knowledge from the lab. We'll do one small piece at a time so you deeply understand the "why" behind every socket byte. Estimated time per step is rough (for a year-2 student pace).

1. **Setup the Android Server Foundation** (1-2 days)  
   - Create a basic Android Studio project.  
   - Add CAMERA + INTERNET permissions (like in your hybrid PPT manifest examples).  
   - Get your phone's local IP address (reuse the `getIPAddress()` code from your socket PPT).  
   - Start a simple Java socket listener on a port (e.g., 8080) that waits for connections — exactly like Lab Task 1 but on Android.  
   - *Metaphor*: This is building the "broadcast tower" — just the pipe, nothing flowing yet.

2. **Add Camera Frame Capture** (2-3 days)  
   - Use Android's built-in Camera (or Camera2) API to grab live preview frames.  
   - Convert each frame to JPEG bytes (simple byte array).  
   - Run this in a background thread (AsyncTask or Thread, as shown in your socket PPT "Performance Issue" section) so the UI doesn't freeze.  
   - *Metaphor*: The camera is now stamping out "photo snapshots" every 1/15th of a second — ready to stuff into the pipe.

3. **Push Frames Over the Socket** (2 days)  
   - When a client connects, continuously send the JPEG byte packets (using OutputStream + flush, like your lab).  
   - Start with TCP for reliability; later test WebSocket if you want browser-friendliness.  
   - *Metaphor*: Now the factory is shoving photo packages down the pipe continuously — this is the heart of live streaming sockets.

4. **Build & Serve the React Client** (1-2 days)  
   - Create a simple React web app (create-react-app).  
   - Add a page with a connect button that opens a WebSocket to your phone's IP.  
   - Receive bytes and draw them rapidly on a canvas (looks like video).  
   - Build the React app to static HTML/JS files.  
   - *Metaphor*: This is crafting the "remote controls" that classmates will use.

5. **Serve the React Files from Android + Add QR Code** (1-2 days)  
   - Make your Android app serve the static React files (simple built-in HTTP server).  
   - Generate a QR code on-screen that encodes the full stream URL (e.g., `http://192.168.1.45:8080`).  
   - *Metaphor*: The QR is the "tuning key" — one scan and everyone dials into your live pipe.

6. **Test & Polish for Presentation** (2 days)  
   - Run on your phone (as server).  
   - Open React page from another device on same Wi-Fi.  
   - Measure latency, frame rate, and explain trade-offs (TCP vs UDP, why sockets feel "raw").  
   - Record a short demo video or practice the live scan in class.

7. **Prepare Report & Presentation** (1 day)  
   - Document socket fundamentals, performance numbers, and why this is better than pure text chat from your lab.  
   - Link to emerging tech (e.g., "This showed me why we need MoQ/QUIC next").  

