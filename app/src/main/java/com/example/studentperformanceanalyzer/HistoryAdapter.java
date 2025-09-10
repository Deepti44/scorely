package com.example.studentperformanceanalyzer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private Context context;
    private List<Entry> entryList;

    public HistoryAdapter(Context context, List<Entry> entryList) {
        this.context = context;
        this.entryList = entryList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Entry entry = entryList.get(position);

        holder.tvDate.setText("Date: " + entry.getDate());
        holder.tvScore.setText("Score: " + entry.getBalanceScore() + "/100");

        String dataDetails = "• Sleep: " + entry.getSleepHours() + "h | Study: " + entry.getStudyHours() + "h | Screen: " + entry.getScreenTimeHours() + "h\n" +
                "• Exercise: " + (int)entry.getExerciseMins() + "m | Hobby: " + (int)entry.getHobbyMins() + "m | Relax: " + (int)entry.getRelaxationMins() + "m\n" +
                "• Platform: " + entry.getSocialPlatform() + " (" + entry.getPrimaryUsage() + ")";
        holder.tvDataDetails.setText(dataDetails);

        // Format suggestions with bullet points
        String[] suggestions = entry.getSuggestions().split(";;");
        StringBuilder suggestionsFormatted = new StringBuilder();
        for (String s : suggestions) {
            suggestionsFormatted.append("• ").append(s).append("\n");
        }
        // Remove the last newline character
        if (suggestionsFormatted.length() > 0) {
            suggestionsFormatted.setLength(suggestionsFormatted.length() - 1);
        }
        holder.tvSuggestions.setText(suggestionsFormatted.toString());
    }

    @Override
    public int getItemCount() {
        return entryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvScore, tvDataDetails, tvSuggestions;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvScore = itemView.findViewById(R.id.tv_score);
            tvDataDetails = itemView.findViewById(R.id.tv_data_details);
            tvSuggestions = itemView.findViewById(R.id.tv_suggestions);
        }
    }
}
