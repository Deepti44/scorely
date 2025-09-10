package com.example.studentperformanceanalyzer;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private final List<AnalysisEntry> entryList;
    private final Context context;

    public HistoryAdapter(List<AnalysisEntry> entryList, HistoryActivity context) {
        this.entryList = entryList;
        this.context = context;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_entry, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        AnalysisEntry entry = entryList.get(position);
        holder.tvDate.setText(entry.getFormattedDate());
        holder.tvStudyTime.setText("Study: " + entry.getStudyTime() + " hrs");
        holder.tvScreenTime.setText("Screen: " + entry.getScreenTime() + " hrs");

        // Set the click listener on the item view
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HistoryDetailActivity.class);
            intent.putExtra("ENTRY_KEY", entry.getKey()); // Pass the unique key
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return entryList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvStudyTime, tvScreenTime;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStudyTime = itemView.findViewById(R.id.tv_study_time_history);
            tvScreenTime = itemView.findViewById(R.id.tv_screen_time_history);
        }
    }
}