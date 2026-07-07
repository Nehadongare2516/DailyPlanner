package ui;

import model.Task;
import storage.TaskStorage;
import util.DateTimeUtil;
import util.IdUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PlannerFrame extends JFrame {

    private final TaskStorage storage;
    private final List<Task> tasks;

    private final JTextField taskInput;
    private final JTextField searchInput;
    private final JLabel dateLabel;
    private final JLabel timeLabel;

    private final DefaultTableModel tableModel;
    private final JTable tasksTable;

    public PlannerFrame() {
        this.storage = new TaskStorage(Paths.get("data", "tasks.txt"));
        this.tasks = new ArrayList<>(storage.loadTasks());

        setTitle("Daily Planner");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(900, 600);

        setLocationRelativeTo(null);

        // Main container
        JPanel content = new JPanel(new BorderLayout(14, 14));
        content.setBorder(new EmptyBorder(14, 14, 14, 14));
        setContentPane(content);

        // Top header panel (date & time)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(17, 24, 39));
        header.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Daily Planner");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        timePanel.setOpaque(false);

        dateLabel = new JLabel();
        dateLabel.setForeground(new Color(226, 232, 240));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        timeLabel = new JLabel();
        timeLabel.setForeground(new Color(226, 232, 240));
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        timePanel.add(dateLabel);
        timePanel.add(timeLabel);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(timePanel, BorderLayout.EAST);

        content.add(header, BorderLayout.NORTH);

        // Center: table + controls
        JPanel center = new JPanel(new BorderLayout(12, 12));
        content.add(center, BorderLayout.CENTER);

        // Table model (keep internal ID for actions, but hide the column from the user later)
        String[] columns = {"Done", "Task", "Created At", "ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };



        tasksTable = new JTable(tableModel);
        tasksTable.setRowHeight(26);

        // Hide internal ID column for a clearer UI.
        // Keep it in the model so actions can still reference it.
        tasksTable.getColumnModel().getColumn(3).setMinWidth(0);
        tasksTable.getColumnModel().getColumn(3).setMaxWidth(0);
        tasksTable.getColumnModel().getColumn(3).setPreferredWidth(0);

        tasksTable.setFillsViewportHeight(true);
        tasksTable.getTableHeader().setReorderingAllowed(false);
        tasksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(tasksTable);

        center.add(scrollPane, BorderLayout.CENTER);

        // Right: controls panel.
        // Fix for hidden Add/Search buttons: avoid fragile BoxLayout compression inside a scroll pane.
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(new EmptyBorder(0, 8, 0, 0));
        controls.setBackground(new Color(249, 250, 251));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);

        // Add task panel
        JPanel addPanel = new JPanel(new BorderLayout(10, 10));
        addPanel.setBackground(new Color(249, 250, 251));
        addPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Add Task"));

        taskInput = new JTextField();
        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton addButton = styledButton("Add");
        addButton.addActionListener(e -> onAddTask());
        addButton.setPreferredSize(new Dimension(120, 40));

        addPanel.add(taskInput, BorderLayout.CENTER);
        addPanel.add(addButton, BorderLayout.EAST);

        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(new Color(249, 250, 251));
        searchPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Search"));

        searchInput = new JTextField();
        searchInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton searchButton = styledButton("Search");
        searchButton.addActionListener(e -> onSearch());
        searchButton.setPreferredSize(new Dimension(120, 40));

        // Optional: Enter triggers search
        searchInput.addActionListener(e -> onSearch());

        searchPanel.add(searchInput, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // Buttons panel
        JPanel actionsPanel = new JPanel(new GridBagLayout());
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        actionsPanel.setBackground(new Color(249, 250, 251));

        JButton viewButton = styledButton("View All");
        viewButton.addActionListener(e -> refreshTable());

        JButton completeButton = styledButton("Mark Completed");
        completeButton.addActionListener(e -> onMarkCompleted());

        JButton deleteButton = styledButton("Delete");
        deleteButton.addActionListener(e -> onDeleteTask());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);

        gbc.gridy = 0;
        actionsPanel.add(viewButton, gbc);
        gbc.gridy = 1;
        actionsPanel.add(completeButton, gbc);
        gbc.gridy = 2;
        actionsPanel.add(deleteButton, gbc);

        // Lay out panels vertically
        c.gridy = 0;
        controls.add(addPanel, c);

        c.gridy = 1;
        controls.add(searchPanel, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 0, 0);
        controls.add(actionsPanel, c);

        JScrollPane controlsScrollPane = new JScrollPane(controls,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        controlsScrollPane.setBorder(null);
        // Match frame height so Add/Search are not pushed out of view.
        controlsScrollPane.setPreferredSize(new Dimension(360, 560));


        center.add(controlsScrollPane, BorderLayout.EAST);



        // Initial table load
        refreshTable();
        startClock();
    }

    private JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        // Make button text highly visible.
        btn.setForeground(Color.BLACK);

        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(new Color(59, 130, 246));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Ensure consistent height; width should be handled by the layout so buttons never get clipped.
        btn.setPreferredSize(new Dimension(0, 40));
        btn.setMinimumSize(new Dimension(0, 40));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        // hover-ish effect (simple)

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(37, 99, 235));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(59, 130, 246));
            }
        });

        return btn;
    }

    private void onAddTask() {
        String text = taskInput.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a task first.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task newTask = new Task(IdUtil.newId(), text, false, LocalDateTime.now());
        tasks.add(newTask);
        storage.saveTasks(tasks);

        taskInput.setText("");
        refreshTable();
    }

    private void onMarkCompleted() {
        int row = tasksTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a task row first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Table columns: 0=Done, 1=Task, 2=Created At, 3=ID
        String id = (String) tasksTable.getValueAt(row, 3);
        Task task = findTaskById(id);
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task not found (file may have changed).", "Error", JOptionPane.ERROR_MESSAGE);
            refreshTable();
            return;
        }

        task.setCompleted(!task.isCompleted());
        storage.saveTasks(tasks);
        refreshTable();
    }

    private void onDeleteTask() {
        int row = tasksTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a task row first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Table columns: 0=Done, 1=Task, 2=Created At, 3=ID
        String id = (String) tasksTable.getValueAt(row, 3);
        Task task = findTaskById(id);
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task not found (file may have changed).", "Error", JOptionPane.ERROR_MESSAGE);
            refreshTable();
            return;
        }

        tasks.remove(task);
        storage.saveTasks(tasks);
        refreshTable();
    }

    private Task findTaskById(String id) {
        for (Task t : tasks) {
            if (t.getId().equals(id)) return t;
        }
        return null;
    }


    private void onSearch() {
        String query = searchInput.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            refreshTable();
            return;
        }

        // Filter rows in the table model (keeps IDs in column 3 so actions work correctly)
        tableModel.setRowCount(0);
        for (Task t : tasks) {
            if (t.getText() != null && t.getText().toLowerCase().contains(query)) {
                addTaskRow(t);
            }
        }

        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No tasks found.", "Search", JOptionPane.INFORMATION_MESSAGE);
        }
    }


    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Task t : tasks) {
            addTaskRow(t);
        }
    }

    private void addTaskRow(Task t) {
        // Store ID in column 0 but display completion status using custom rendering later is overkill.
        // Simpler: use "Done" column as boolean, and keep ID in hidden way by using the Task text's row mapping.
        // We'll implement a hidden mapping by storing ID in model's column 0 object and overriding display.
        // For beginner simplicity and correctness, we will instead change the table model to have 4 columns.
        // But since tableModel columns are fixed above, we handle using a 4th column in model.
        // This method currently relies on that correction.
        tableModel.addRow(new Object[]{t.isCompleted(), t.getText(), t.getCreatedAt().toString(), t.getId()});
    }

    private void startClock() {
        SwingTimer timer = new SwingTimer();
        timer.start();
    }

    // Small helper without needing extra files
    private class SwingTimer {
        private final javax.swing.Timer timer;

        SwingTimer() {
            timer = new javax.swing.Timer(1000, e -> updateClock());
            timer.setRepeats(true);
        }

        void start() {
            updateClock();
            timer.start();
        }

        void updateClock() {
            LocalDateTime now = LocalDateTime.now();
            dateLabel.setText(DateTimeUtil.displayDate(now));
            timeLabel.setText(DateTimeUtil.displayTime(now));
        }
    }
}

