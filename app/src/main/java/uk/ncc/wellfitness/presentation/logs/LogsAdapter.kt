package uk.ncc.wellfitness.presentation.logs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uk.ncc.wellfitness.databinding.ItemLogBinding
import uk.ncc.wellfitness.domain.model.ActivityLog
import kotlin.math.roundToInt

class LogsAdapter : ListAdapter<ActivityLog, LogsAdapter.LogViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class LogViewHolder(private val binding: ItemLogBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ActivityLog) {
            binding.tvTitle.text = item.activityTitle
            binding.tvMeta.text = "${item.activityType} • ${item.durationTime}"
            binding.tvStats.text = "${item.distance} km • ${item.burnCalories.toInt()} kcal"
            binding.tvGoalInfo.text =
                "Goal ${item.expectedGoalCalories.toInt()} kcal • Burn ${item.burnCalories.toInt()} kcal"
            binding.tvTime.text = item.createdTime

            val progressPercent = if (item.expectedGoalCalories <= 0.0) {
                0
            } else {
                ((item.burnCalories / item.expectedGoalCalories) * 100.0).roundToInt().coerceIn(0, 100)
            }
            binding.progressGoal.max = 100
            binding.progressGoal.progress = progressPercent
            binding.tvGoalPercent.text = "$progressPercent%"
        }
    }

    private object Diff : DiffUtil.ItemCallback<ActivityLog>() {
        override fun areItemsTheSame(oldItem: ActivityLog, newItem: ActivityLog): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ActivityLog, newItem: ActivityLog): Boolean =
            oldItem == newItem
    }
}
