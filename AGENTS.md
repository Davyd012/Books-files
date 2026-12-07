# BuildShare

Use BuildShare at
`C:\Users\david\Development\development\apps_in_progress\builder` to build
and share Android release APKs to the configured Telegram channel. From this
repository root in Windows Command Prompt:

```cmd
"C:\Users\david\Development\development\apps_in_progress\builder\.venv\Scripts\python.exe" -m buildshare.cli enqueue --project . --profile Release
```

BuildShare queues the build and upload. A returned build ID means the request
was accepted; check BuildShare history and logs before reporting completion.
