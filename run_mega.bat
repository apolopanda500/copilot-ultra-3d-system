@echo off
cd /d C:\Users\Micro\copilot-ultra-3d-system\nuvem_mcp_hub
set COPILOT_TOKEN=teste_token_local_123
set GEMINI_API_KEY=
set GROQ_API_KEY=
set GITHUB_TOKEN=
.venv\Scripts\python.exe tests\mega_bateria_15_cenarios.py > mega_report.txt 2>&1
echo exit=%ERRORLEVEL%
type mega_report.txt
