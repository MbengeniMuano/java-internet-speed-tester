# Internet Speed Tester (Java Swing)

Minimal, well-structured Java Swing application to measure internet speed. It performs short download and upload tests, shows real-time instantaneous and average Mbps, a progress bar, and summarizes results on completion. The codebase favors clarity, efficiency, and documentation, with MIT license headers on all source files.

## Features
- Real-time speed updates (instantaneous and average Mbps)
- Download and upload tests run sequentially
- Progress bar and final summary of bytes and durations
- Fallback download endpoint for reliability
- Simple, dependency-free Swing UI

## Installation

Prerequisites:
- JDK 8 or later
- Windows PowerShell, macOS, or Linux terminal

Build (Windows PowerShell):
```
javac -d out $(Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
```

Build (macOS/Linux Bash):
```
find src -name "*.java" -print0 | xargs -0 javac -d out
```

## Usage

Run the GUI application:
```
java -cp out com.mm.Main
```

In the app:
- Click `Start Test` to begin.
- Watch the instantaneous and average speeds update.
- Click `Cancel` to stop an in-progress test.
- Review the summary (download/upload Mbps, MB transferred, seconds elapsed).

## Configuration

- Test durations: Defaults to `8000 ms` each. Adjust in `src/com/mm/ui/MainFrame.java` (method `startTest`):
  ```java
  SpeedTestResult result = tester.runSpeedTest(8000, 8000, MainFrame.this, token);
  ```
  Increase to `15000–20000 ms` for more stable averages on fast links.

- Endpoints: Defaults to `https://speed.hetzner.de/100MB.bin` (download) and `https://httpbin.org/post` (upload). A fallback `http://speedtest.tele2.net/100MB.zip` is attempted if the primary download returns zero bytes. You can provide custom endpoints:
  ```java
  SpeedTester tester = new SpeedTester(
      "https://your-download.example/100MB.bin",
      "https://your-upload.example/post"
  );
  ```

- TLS handling: The app currently configures HTTPS connections to trust all certificates and hostnames via `NetUtil.maybeTrustAll(...)` for better compatibility in environments with corporate proxies or custom CAs. This is insecure and intended for development-only scenarios. For production, remove those calls or add a conditional guard to restrict trust behavior.

## Known Limitations
- Single-connection download; very fast links may not fully saturate.
- Short durations can under-estimate averages if startup latency is high.
- Upload uses chunked streaming to avoid fixed content length; some endpoints may throttle.

## Contribution Guidelines
- Fork the repository and create a feature branch.
- Keep changes focused and well-documented.
- Match the existing code style and package structure.
- Include the MIT license header in all new source files, preserving `${year}` and your `${copyright_holder}`.
- Prefer small, descriptive commits and clear PR descriptions.

## License

This project is licensed under the MIT License. See the full text in [`LICENSE`](LICENSE).