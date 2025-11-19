@echo off
setlocal ENABLEDELAYEDEXPANSION

REM ==== Basisinstellingen ====
set "BASE_URL=http://localhost:8080"
set "API=%BASE_URL%/api/calendar/items"

:menu
cls
echo ==========================================
echo   SharedLists Agenda - CURL CLI (Windows)
echo   Huidige BASE_URL: %BASE_URL%
echo ==========================================
echo.
echo  [1] POST  - Nieuwe afspraak maken
echo  [2] GET   - Afspraak opvragen (op ID)
echo  [3] GET   - Afspraken binnen periode (from/to)
echo  [4] DELETE- Afspraak verwijderen (op ID)
echo  [5] BASE  - Base URL wijzigen
echo  [6] SEED  - Voeg 10 testafspraken toe
echo  [0] EXIT  - Stoppen
echo.
set /p choice=Maak een keuze (0-5):

if "%choice%"=="1" goto post_item
if "%choice%"=="2" goto get_by_id
if "%choice%"=="3" goto get_by_range
if "%choice%"=="4" goto delete_by_id
if "%choice%"=="5" goto set_base
if "%choice%"=="6" goto seed_items
if "%choice%"=="0" goto end

echo Ongeldige keuze. Druk op een toets...
pause >nul
goto menu


:post_item
cls
echo === Nieuwe afspraak (POST) ===
set /p TITLE=Title:
set /p DESC=Description (mag leeg):
set /p START=StartAt (ISO 8601, bv. 2025-09-12T08:30:00Z):
set /p END=EndAt   (ISO 8601, bv. 2025-09-12T08:45:00Z):
echo.
echo Request wordt verstuurd...
echo.

REM Let op: JSON quotes escapen met \"
curl -s -X POST "%API%" ^
  -H "Content-Type: application/json" ^
  -d "{\"title\":\"%TITLE%\",\"description\":\"%DESC%\",\"startAt\":\"%START%\",\"endAt\":\"%END%\"}"

echo.
echo.
pause
goto menu


:get_by_id
cls
echo === Afspraak ophalen (GET by ID) ===
set /p ID=UUID:
echo.
curl -s "%API%/%ID%"
echo.
echo.
pause
goto menu


:get_by_range
cls
echo === Afspraken in periode (GET range) ===
set /p FROM=From (ISO 8601, bv. 2025-09-12T00:00:00Z):
set /p TO=To   (ISO 8601, bv. 2025-09-13T23:59:59Z):
echo.

REM In CMD is & een control char; escape met ^&
set "RANGE_URL=%API%?from=%FROM%^&to=%TO%"
curl -s "%RANGE_URL%"
echo.
echo.
pause
goto menu


:delete_by_id
cls
echo === Afspraak verwijderen (DELETE) ===
set /p ID=UUID:
echo.
curl -i -X DELETE "%API%/%ID%"
echo.
echo (Let op de HTTP status: 204 = verwijderd, 404 = niet gevonden)
echo.
pause
goto menu


:set_base
cls
echo === Base URL wijzigen ===
echo Huidig: %BASE_URL%
set /p NEWBASE=Nieuwe BASE_URL (bv. http://localhost:8080):
if "%NEWBASE%"=="" goto menu
set "BASE_URL=%NEWBASE%"
set "API=%BASE_URL%/api/calendar/items"
echo Aangepast. Druk op een toets...
pause >nul
goto menu

:seed_items
cls
echo === Testdata toevoegen (10 afspraken) ===

echo Voeg afspraken toe...
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Standup\",\"description\":\"Daily check\",\"startAt\":\"2025-09-12T08:30:00Z\",\"endAt\":\"2025-09-12T08:45:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Team Meeting\",\"description\":\"Weekly sync\",\"startAt\":\"2025-09-13T10:00:00Z\",\"endAt\":\"2025-09-13T11:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Workshop\",\"description\":\"Spring Boot basics\",\"startAt\":\"2025-09-14T14:00:00Z\",\"endAt\":\"2025-09-14T16:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Lunch\",\"description\":\"Team lunch\",\"startAt\":\"2025-09-15T12:00:00Z\",\"endAt\":\"2025-09-15T13:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Code Review\",\"description\":\"Review pull requests\",\"startAt\":\"2025-09-16T15:00:00Z\",\"endAt\":\"2025-09-16T16:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Planning\",\"description\":\"Sprint planning\",\"startAt\":\"2025-09-17T09:00:00Z\",\"endAt\":\"2025-09-17T11:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Demo\",\"description\":\"Sprint demo\",\"startAt\":\"2025-09-18T16:00:00Z\",\"endAt\":\"2025-09-18T17:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Workshop\",\"description\":\"Advanced JPA\",\"startAt\":\"2025-09-19T13:00:00Z\",\"endAt\":\"2025-09-19T15:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"1-op-1\",\"description\":\"Feedbackgesprek\",\"startAt\":\"2025-09-20T10:30:00Z\",\"endAt\":\"2025-09-20T11:00:00Z\"}"
curl -s -X POST "%API%" -H "Content-Type: application/json" -d "{\"title\":\"Retro\",\"description\":\"Sprint retrospective\",\"startAt\":\"2025-09-21T15:00:00Z\",\"endAt\":\"2025-09-21T16:00:00Z\"}"

echo.
echo 10 afspraken toegevoegd!
echo.
pause
goto menu


:end
echo Tot ziens!
endlocal
