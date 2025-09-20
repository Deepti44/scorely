package com.example.studentperformanceanalyzer;

import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private static TaskManager instance;
    private List<Task> taskList;

    private TaskManager() {
        taskList = new ArrayList<>();
        // Add some initial mock data
        taskList.add(new Task("Read 5 books", 60, false));
        taskList.add(new Task("Learn how to play piano", 100, true));
    }

    public static synchronized TaskManager getInstance() {
        if (instance == null) {
            instance = new TaskManager();
        }
        return instance;
    }

    public List<Task> getTaskList() {
        return taskList;
    }

    public void addTask(Task task) {
        taskList.add(0, task); // Add new tasks to the top of the list
    }
}
