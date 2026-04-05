package com.example.reminderapp;

import android.database.Cursor;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ViewHolder> {

    private Cursor cursor;

    public ReminderAdapter(Cursor cursor) {
        this.cursor = cursor;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.reminder_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Move cursor to the current position
        if (cursor.moveToPosition(position)) {
            // 1. Get the Database ID and set it as a Tag for the Swipe-to-Delete feature
            long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
            holder.itemView.setTag(id);

            // 2. Extract data safely using column names
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
            String loc = cursor.getString(cursor.getColumnIndexOrThrow("location"));
            String priority = cursor.getString(cursor.getColumnIndexOrThrow("priority"));

            // 3. Bind data to UI elements
            holder.tvTitle.setText(title);
            holder.tvDesc.setText(desc);
            holder.tvTime.setText("⌚ " + time);

            // Handle empty location cases gracefully
            if (loc == null || loc.equals("Location not set") || loc.isEmpty()) {
                holder.tvLoc.setText("📍 Context Not Set");
            } else {
                holder.tvLoc.setText("📍 " + loc);
            }

            // 4. Priority Color Logic (Red for High, Indigo for others)
            if (priority != null && priority.equalsIgnoreCase("High")) {
                holder.priorityAccent.setBackgroundColor(Color.parseColor("#F87171"));
            } else {
                holder.priorityAccent.setBackgroundColor(Color.parseColor("#818CF8"));
            }
        }
    }

    @Override
    public int getItemCount() {
        return (cursor != null) ? cursor.getCount() : 0;
    }

    // --- NEW METHOD: Used for refreshing the list after a Delete ---
    public void swapCursor(Cursor newCursor) {
        if (this.cursor != null) {
            this.cursor.close(); // Close old cursor to prevent memory leaks
        }
        this.cursor = newCursor;
        if (newCursor != null) {
            this.notifyDataSetChanged();
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvTime, tvLoc;
        View priorityAccent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.itemTitle);
            tvDesc = itemView.findViewById(R.id.itemDescription);
            tvTime = itemView.findViewById(R.id.itemTime);
            tvLoc = itemView.findViewById(R.id.itemLocation);
            priorityAccent = itemView.findViewById(R.id.priorityAccent);
        }
    }
}