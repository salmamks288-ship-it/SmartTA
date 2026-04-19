package com.smartta.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartta.R;
import com.smartta.models.Summary;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SummaryListAdapter extends RecyclerView.Adapter<SummaryListAdapter.ViewHolder> {

    private Context context;
    private List<Summary> summaryList;
    private SimpleDateFormat dateFormat;

    public SummaryListAdapter(Context context, List<Summary> summaryList) {
        this.context = context;
        this.summaryList = summaryList;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Summary summary = summaryList.get(position);

        holder.tvSummaryContent.setText(summary.getContent());
        holder.tvInstructorName.setText("By: " + summary.getInstructorName());
        holder.tvDate.setText(dateFormat.format(new Date(summary.getCreatedAt())));

        holder.itemView.setOnClickListener(v -> {
            // Expand/collapse logic
            if (holder.tvSummaryContent.getMaxLines() == 3) {
                holder.tvSummaryContent.setMaxLines(Integer.MAX_VALUE);
            } else {
                holder.tvSummaryContent.setMaxLines(3);
            }
        });
    }

    @Override
    public int getItemCount() {
        return summaryList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSummaryContent, tvInstructorName, tvDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSummaryContent = itemView.findViewById(R.id.tvSummaryContent);
            tvInstructorName = itemView.findViewById(R.id.tvInstructorName);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}