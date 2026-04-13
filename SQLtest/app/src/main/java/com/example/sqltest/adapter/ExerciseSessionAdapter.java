package com.example.sqltest.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sqltest.R;
import com.example.sqltest.model.ExerciseSession;
import java.util.List;

public class ExerciseSessionAdapter extends RecyclerView.Adapter<ExerciseSessionAdapter.SessionViewHolder> {
    private List<ExerciseSession> sessions;
    private OnSessionClickListener listener;

    public interface OnSessionClickListener {
        void onSessionClick(ExerciseSession session);
    }

    public ExerciseSessionAdapter(List<ExerciseSession> sessions, OnSessionClickListener listener) {
        this.sessions = sessions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exercise_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        ExerciseSession session = sessions.get(position);
        holder.bind(session, listener);
    }

    @Override
    public int getItemCount() {
        return sessions.size();
    }

    public void updateSessions(List<ExerciseSession> newSessions) {
        this.sessions = newSessions;
        notifyDataSetChanged();
    }

    static class SessionViewHolder extends RecyclerView.ViewHolder {
        private TextView tvExerciseName, tvDate, tvNote;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExerciseName = itemView.findViewById(R.id.tv_exercise_name);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvNote = itemView.findViewById(R.id.tv_note);
        }

        public void bind(ExerciseSession session, OnSessionClickListener listener) {
            tvExerciseName.setText(session.getExercise_name());
            
            // 格式化日期顯示
            String dateStr = session.getDate();
            if (dateStr.length() > 16) {
                dateStr = dateStr.substring(0, 16); // 截取到分鐘
            }
            tvDate.setText(dateStr);
            
            String note = session.getNote();
            if (note != null && !note.isEmpty()) {
                tvNote.setText(note);
                tvNote.setVisibility(View.VISIBLE);
            } else {
                tvNote.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSessionClick(session);
                }
            });
        }
    }
}