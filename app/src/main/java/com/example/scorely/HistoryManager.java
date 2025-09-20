package com.example.studentperformanceanalyzer;

import java.util.ArrayList;
import java.util.List;

public class HistoryManager {
    private static HistoryManager instance;
    private List<AnalysisEntry> entryList;

    private HistoryManager() {
        entryList = new ArrayList<>();
        // Add some mock data for demonstration
        // Add a third value for sleepTime, e.g., 8.0f and 6.5f
        entryList.add(new AnalysisEntry(4.0f, 3.5f, 8.0f));
        entryList.add(new AnalysisEntry(3.0f, 5.0f, 6.5f));
    }

    public static synchronized HistoryManager getInstance() {
        if (instance == null) {
            instance = new HistoryManager();
        }
        return instance;
    }

    public void addEntry(AnalysisEntry entry) {
        entryList.add(0, entry); // Add to the top of the list
    }

    public List<AnalysisEntry> getEntryList() {
        return entryList;
    }
}