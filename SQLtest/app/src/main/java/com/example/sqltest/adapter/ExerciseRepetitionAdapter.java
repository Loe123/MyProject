package com.example.sqltest.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sqltest.R;
import com.example.sqltest.model.ExerciseRepetition;
import java.util.List;

public class ExerciseRepetitionAdapter extends RecyclerView.Adapter<ExerciseRepetitionAdapter.RepetitionViewHolder> {
    private List<ExerciseRepetition> repetitions;

    public ExerciseRepetitionAdapter(List<ExerciseRepetition> repetitions) {
        this.repetitions = repetitions;
    }

    @NonNull
    @Override
    public RepetitionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exercise_repetition, parent, false);
        return new RepetitionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RepetitionViewHolder holder, int position) {
        ExerciseRepetition repetition = repetitions.get(position);
        holder.bind(repetition);
    }

    @Override
    public int getItemCount() {
        return repetitions.size();
    }

    public void updateRepetitions(List<ExerciseRepetition> newRepetitions) {
        this.repetitions = newRepetitions;
        notifyDataSetChanged();
    }

    static class RepetitionViewHolder extends RecyclerView.ViewHolder {
        private TextView tvRepNumber, tvAssessment, tvSpeed;

        public RepetitionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRepNumber = itemView.findViewById(R.id.tv_rep_number);
            tvAssessment = itemView.findViewById(R.id.tv_assessment);
            tvSpeed = itemView.findViewById(R.id.tv_speed);
        }

        public void bind(ExerciseRepetition repetition) {
            tvRepNumber.setText("第 " + repetition.getRep_number() + " 次");
            tvAssessment.setText("評估: " + repetition.getAssessment());
            tvSpeed.setText("速度: " + String.format("%.1f", repetition.getSpeed()));
        }
    }
}