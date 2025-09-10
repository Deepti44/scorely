package com.example.studentperformanceanalyzer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DatabaseReference;
import java.util.List;

public class TasksAdapter extends RecyclerView.Adapter<TasksAdapter.TaskViewHolder> {
    private List<Task> taskList;
    private DatabaseReference databaseReference;

    // The constructor now correctly accepts the database reference
    public TasksAdapter(List<Task> taskList, DatabaseReference databaseReference) {
        this.taskList = taskList;
        this.databaseReference = databaseReference;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTaskTitle.setText(task.title);
//        holder.pbTaskProgress.setProgress(task.progress);
        // Set the checkbox state without triggering the listener
        holder.cbTaskStatus.setOnCheckedChangeListener(null);
        holder.cbTaskStatus.setChecked(task.isCompleted);

        // Now, set the listener to update Firebase when the user clicks
        holder.cbTaskStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (task.key != null) {
                // Use the valid databaseReference to update the "completed" status
                databaseReference.child(task.key).child("isCompleted").setValue(isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbTaskStatus;
        TextView tvTaskTitle;
        ProgressBar pbTaskProgress;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbTaskStatus = itemView.findViewById(R.id.cb_task_status);
            tvTaskTitle = itemView.findViewById(R.id.tv_task_title);
//            pbTaskProgress = itemView.findViewById(R.id.pb_task_progress);
        }
    }
}
