package com.example.firstapplication.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firstapplication.R;
import com.example.firstapplication.models.Quest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Binds Quest items to either the full card (item_quest_card) or the
 * compact card (item_quest_card_compact) used on the Home fragment.
 */
public class QuestAdapter extends RecyclerView.Adapter<QuestAdapter.QuestViewHolder> {

    public interface OnQuestClickListener {
        void onQuestClick(Quest quest);
    }

    private final List<Quest> quests = new ArrayList<>();
    private final boolean compact;
    private final OnQuestClickListener clickListener;

    public QuestAdapter(boolean compact, OnQuestClickListener clickListener) {
        this.compact = compact;
        this.clickListener = clickListener;
    }

    public void setQuests(List<Quest> newQuests) {
        quests.clear();
        quests.addAll(newQuests);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public QuestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutRes = compact ? R.layout.item_quest_card_compact : R.layout.item_quest_card;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new QuestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestViewHolder holder, int position) {
        holder.bind(quests.get(position));
    }

    @Override
    public int getItemCount() {
        return quests.size();
    }

    class QuestViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvDifficultyBadge;
        private final TextView tvXp;
        private final TextView tvTime;

        QuestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_quest_name);
            tvDifficultyBadge = itemView.findViewById(R.id.tv_difficulty_badge);
            tvXp = itemView.findViewById(R.id.tv_quest_xp);
            tvTime = itemView.findViewById(R.id.tv_quest_time);
        }

        void bind(Quest quest) {
            Context context = itemView.getContext();
            tvName.setText(quest.getName());
            tvXp.setText(context.getString(R.string.quest_xp_reward, quest.getXpReward()));
            bindDifficultyBadge(quest.getDifficulty());

            if (tvTime != null) {
                tvTime.setText(formatTimeRemaining(context, quest));
            }

            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onQuestClick(quest);
                }
            });
        }

        private void bindDifficultyBadge(Quest.Difficulty difficulty) {
            Context context = itemView.getContext();
            int colorRes;
            int labelRes;
            switch (difficulty) {
                case MEDIUM:
                    colorRes = R.color.difficulty_medium;
                    labelRes = R.string.difficulty_medium;
                    break;
                case HARD:
                    colorRes = R.color.difficulty_hard;
                    labelRes = R.string.difficulty_hard;
                    break;
                case EASY:
                default:
                    colorRes = R.color.difficulty_easy;
                    labelRes = R.string.difficulty_easy;
                    break;
            }
            tvDifficultyBadge.setText(labelRes);
            tvDifficultyBadge.setBackgroundColor(context.getColor(colorRes));
        }

        private String formatTimeRemaining(Context context, Quest quest) {
            if (quest.isCompleted()) {
                return context.getString(R.string.quest_completed_label);
            }
            long remainingMs = quest.getDeadlineMillis() - System.currentTimeMillis();
            if (remainingMs <= 0) {
                return context.getString(R.string.quest_overdue);
            }
            long days = TimeUnit.MILLISECONDS.toDays(remainingMs);
            if (days >= 1) {
                String unit = days == 1 ? "day" : "days";
                return context.getString(R.string.quest_time_remaining, days + " " + unit);
            }
            long hours = Math.max(1, TimeUnit.MILLISECONDS.toHours(remainingMs));
            String unit = hours == 1 ? "hour" : "hours";
            return context.getString(R.string.quest_time_remaining, hours + " " + unit);
        }
    }
}
