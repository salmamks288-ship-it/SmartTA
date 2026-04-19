package com.smartta.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartta.R;
import com.smartta.activities.TakeQuizActivity;
import com.smartta.models.Quiz;

import java.util.List;

public class QuizListAdapter extends RecyclerView.Adapter<QuizListAdapter.ViewHolder> {

    private Context context;
    private List<Quiz> quizList;
    private boolean isInstructorView;
    private OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(int position, String quizId);
    }

    public QuizListAdapter(Context context, List<Quiz> quizList, boolean isInstructorView) {
        this.context = context;
        this.quizList = quizList;
        this.isInstructorView = isInstructorView;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_quiz, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Quiz quiz = quizList.get(position);

        holder.tvQuizTitle.setText(quiz.getTitle());
        holder.tvQuizDifficulty.setText("Difficulty: " + quiz.getDifficulty());
        holder.tvQuestionCount.setText(quiz.getQuestions() != null ? quiz.getQuestions().size() + " questions" : "0 questions");

        if (!isInstructorView) {
            // Student view - show Take Quiz button
            holder.btnTakeQuiz.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnTakeQuiz.setOnClickListener(v -> {
                Intent intent = new Intent(context, TakeQuizActivity.class);
                intent.putExtra("quiz_id", quiz.getId());
                intent.putExtra("quiz", quiz);
                context.startActivity(intent);
            });
        } else {
            // Instructor view - show Delete button
            holder.btnTakeQuiz.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteClick(position, quiz.getId());
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return quizList.size();
    }

    public void updateList(List<Quiz> newList) {
        this.quizList = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuizTitle, tvQuizDifficulty, tvQuestionCount;
        Button btnTakeQuiz, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuizTitle = itemView.findViewById(R.id.tvQuizTitle);
            tvQuizDifficulty = itemView.findViewById(R.id.tvQuizDifficulty);
            tvQuestionCount = itemView.findViewById(R.id.tvQuestionCount);
            btnTakeQuiz = itemView.findViewById(R.id.btnTakeQuiz);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}