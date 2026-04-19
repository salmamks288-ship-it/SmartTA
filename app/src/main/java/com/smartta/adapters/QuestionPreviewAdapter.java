package com.smartta.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartta.R;
import com.smartta.models.Question;

import java.util.List;

public class QuestionPreviewAdapter extends RecyclerView.Adapter<QuestionPreviewAdapter.ViewHolder> {

    private Context context;
    private List<Question> questions;

    public QuestionPreviewAdapter(Context context, List<Question> questions) {
        this.context = context;
        this.questions = questions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_question_preview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Question question = questions.get(position);

        holder.tvQuestionNumber.setText("Question " + (position + 1));
        holder.tvQuestionText.setText(question.getQuestionText());

        List<String> options = question.getOptions();
        if (options != null && options.size() >= 4) {
            holder.rbOption1.setText(options.get(0));
            holder.rbOption2.setText(options.get(1));
            holder.rbOption3.setText(options.get(2));
            holder.rbOption4.setText(options.get(3));
        }

        // For preview mode, disable radio buttons
        holder.radioGroup.setEnabled(false);
    }

    @Override
    public int getItemCount() {
        return questions != null ? questions.size() : 0;
    }

    public void updateQuestions(List<Question> newQuestions) {
        this.questions = newQuestions;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestionNumber, tvQuestionText;
        RadioGroup radioGroup;
        RadioButton rbOption1, rbOption2, rbOption3, rbOption4;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestionText = itemView.findViewById(R.id.tvQuestionText);
            radioGroup = itemView.findViewById(R.id.radioGroup);
            rbOption1 = itemView.findViewById(R.id.rbOption1);
            rbOption2 = itemView.findViewById(R.id.rbOption2);
            rbOption3 = itemView.findViewById(R.id.rbOption3);
            rbOption4 = itemView.findViewById(R.id.rbOption4);
        }
    }
}