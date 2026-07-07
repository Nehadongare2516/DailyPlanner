package storage;

import model.Task;
import util.DateTimeUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaskStorage {
    // File location (relative to project root / run dir)
    private final Path filePath;

    public TaskStorage(Path filePath) {
        this.filePath = filePath;
    }

    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        try {
            if (!Files.exists(filePath)) {
                // ensure parent dirs exist
                if (filePath.getParent() != null) Files.createDirectories(filePath.getParent());
                Files.createFile(filePath);
                return tasks;
            }

            try (BufferedReader br = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                while ((line = br.readLine()) != null) {
                    // Format: id|completed|createdAt|text
                    // text may contain '|'? We avoid that by simple replacement on save.
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split("\\|", 4);
                    if (parts.length < 4) continue;

                    String id = parts[0];
                    boolean completed = Boolean.parseBoolean(parts[1]);
                    LocalDateTime createdAt = DateTimeUtil.parse(parts[2]);
                    String text = parts[3].replace("&#PIPE;", "|");

                    tasks.add(new Task(id, text, completed, createdAt));
                }
            }
        } catch (IOException e) {
            // beginner-friendly: do not crash UI
            e.printStackTrace();
        }
        return tasks;
    }

    public void saveTasks(List<Task> tasks) {
        try {
            if (filePath.getParent() != null) Files.createDirectories(filePath.getParent());

            try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                for (Task t : tasks) {
                    // Format: id|completed|createdAt|text
                    String safeText = t.getText().replace("|", "&#PIPE;");
                    bw.write(t.getId());
                    bw.write('|');
                    bw.write(Boolean.toString(t.isCompleted()));
                    bw.write('|');
                    bw.write(DateTimeUtil.format(t.getCreatedAt()));
                    bw.write('|');
                    bw.write(safeText);
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

