@echo off
echo ========================================
echo   Frontend Server for Tournament App
echo ========================================
echo.
echo Starting HTTP server on port 5500...
echo Open: http://localhost:5500
echo.
echo Press Ctrl+C to stop the server
echo.

cd /d "%~dp0front"
python -m http.server 5500
