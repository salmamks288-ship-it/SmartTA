package com.smartta.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartta.R;
import com.smartta.models.CalendarEvent;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    private Context context;
    private List<CalendarEvent> events;

    public EventAdapter(Context context, List<CalendarEvent> events) {
        this.context = context;
        this.events = events;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CalendarEvent event = events.get(position);
        holder.tvEventTitle.setText(event.getTitle());
        holder.tvEventTime.setText(event.getTime());
        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
            holder.tvEventDescription.setText(event.getDescription());
            holder.tvEventDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvEventDescription.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEventTitle, tvEventTime, tvEventDescription;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            tvEventTime = itemView.findViewById(R.id.tvEventTime);
            tvEventDescription = itemView.findViewById(R.id.tvEventDescription);
        }
    }
}