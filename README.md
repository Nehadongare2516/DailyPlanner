# Daily Planner (Core Java + Swing)

A simple, beginner-friendly Daily Planner desktop application built with **Core Java** and **Java Swing**.

## Features
- Add a new task
- View all tasks
- Mark a task as completed
- Delete a task
- Search tasks
- Show today’s date and current time
- Auto-save tasks to a file (no database)

## Project Structure
```
main/
  (launcher)
model/
  Task model
ui/
  Swing UI
storage/
  File storage
util/
  Helpers
```

## How to Run (Windows)
### Option 1: Using run_windows.bat
1. Double-click **run_windows.bat**

### Option 2: Using build + run
1. Double-click **build.bat**
2. Double-click **run_windows.bat**

## Notes
- Tasks are stored in: `data/tasks.txt` (created automatically).
- No MySQL or database is used.
- The app auto-saves after add/complete/delete.

