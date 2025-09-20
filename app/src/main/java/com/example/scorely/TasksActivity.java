package com.example.studentperformanceanalyzer;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TasksActivity extends AppCompatActivity {
    private TasksAdapter adapter;
    private List<Task> tasks;
    private RecyclerView recyclerView;
    private DatabaseReference databaseReference;
    private final Calendar reminderCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        recyclerView = findViewById(R.id.recycler_view_tasks);
        tasks = new ArrayList<>();

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        databaseReference = FirebaseDatabase.getInstance().getReference("users")
                .child(currentUser.getUid()).child("tasks");

        adapter = new TasksAdapter(tasks, databaseReference);
        recyclerView.setAdapter(adapter);

        loadTasks();

        FloatingActionButton fab = findViewById(R.id.fab_add_task);
        fab.setOnClickListener(v -> showAddTaskDialog());
    }

    private void loadTasks() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tasks.clear();
                for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                    Task task = taskSnapshot.getValue(Task.class);
                    if (task != null) {
                        task.key = taskSnapshot.getKey();
                        tasks.add(task);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TasksActivity.this, "Failed to load tasks.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_task, null);
        builder.setView(dialogView);
        builder.setTitle("Add New Task");

        final EditText etTaskTitle = dialogView.findViewById(R.id.et_task_title);
        final EditText etReminderNote = dialogView.findViewById(R.id.et_reminder_note);
        final TextView tvSelectDate = dialogView.findViewById(R.id.tv_select_date);
        final TextView tvSelectTime = dialogView.findViewById(R.id.tv_select_time);

        tvSelectDate.setOnClickListener(v -> showDatePicker(tvSelectDate));
        tvSelectTime.setOnClickListener(v -> showTimePicker(tvSelectTime));

        builder.setPositiveButton("Save", (dialog, which) -> {
            String taskTitle = etTaskTitle.getText().toString();
            String reminderNote = etReminderNote.getText().toString();

            if (!taskTitle.isEmpty()) {
                Task newTask = new Task(taskTitle, 0, false);
                databaseReference.push().setValue(newTask);

                // Check if a date/time has been set
                if (tvSelectDate.getText().toString().equals("Select Date") || tvSelectTime.getText().toString().equals("Select Time")) {
                    Toast.makeText(this, "Task added without a reminder.", Toast.LENGTH_SHORT).show();
                } else {
                    setAlarm(reminderCalendar, taskTitle, reminderNote);
                    Toast.makeText(this, "Task and reminder saved!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Title cannot be empty.", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showDatePicker(TextView tvSelectDate) {
        Calendar today = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    reminderCalendar.set(Calendar.YEAR, year);
                    reminderCalendar.set(Calendar.MONTH, month);
                    reminderCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault());
                    tvSelectDate.setText(sdf.format(reminderCalendar.getTime()));
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker(TextView tvSelectTime) {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    reminderCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    reminderCalendar.set(Calendar.MINUTE, minute);
                    reminderCalendar.set(Calendar.SECOND, 0);
                    SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
                    tvSelectTime.setText(sdf.format(reminderCalendar.getTime()));
                },
                reminderCalendar.get(Calendar.HOUR_OF_DAY),
                reminderCalendar.get(Calendar.MINUTE),
                false
        );
        timePickerDialog.show();
    }

    private void setAlarm(Calendar calendar, String title, String note) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra("REMINDER_TITLE", title);
        intent.putExtra("REMINDER_NOTE", note);

        int requestCode = (int) System.currentTimeMillis();
        // The fix is here: Removed FLAG_UPDATE_CURRENT
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, requestCode, intent, PendingIntent.FLAG_IMMUTABLE);

        alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
    }
}