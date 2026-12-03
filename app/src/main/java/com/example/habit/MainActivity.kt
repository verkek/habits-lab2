package com.example.habit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.time.LocalDate
import java.util.UUID

class MainActivity : ComponentActivity() {

    private lateinit var service: HabitService
    private lateinit var adapter: HabitAdapter
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        service = HabitService()

        val etName = findViewById<TextInputEditText>(R.id.et_name)
        val etTime = findViewById<TextInputEditText>(R.id.et_time)
        val btnCreate = findViewById<MaterialButton>(R.id.btn_create)
        val rv = findViewById<RecyclerView>(R.id.rv_habits)
        tvStatus = findViewById(R.id.tv_status)

        rv.layoutManager = LinearLayoutManager(this)
        adapter = HabitAdapter(service)
        rv.adapter = adapter

        btnCreate.setOnClickListener {
            val name = etName.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                tvStatus.text = "Введите название"
                return@setOnClickListener
            }
            val time = etTime.text?.toString()?.trim()?.ifEmpty { "09:00" } ?: "09:00"
            val id = UUID.randomUUID().toString()
            service.createHabit(Habit(id, name, "", "DAILY", time))
            etName.text?.clear()
            etTime.setText("09:00")
            adapter.refresh()
            tvStatus.text = "Привычка \"$name\" создана"
        }

        tvStatus.text = "Создайте привычку и отмечайте выполнение"
    }
}

class HabitAdapter(private val service: HabitService) :
    RecyclerView.Adapter<HabitAdapter.VH>() {

    private var habits: List<Habit> = emptyList()

    fun refresh() {
        habits = service.listHabits()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = habits.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(habits[position])
    }

    inner class VH(private val view: View) : RecyclerView.ViewHolder(view) {
        private val cb = view.findViewById<CheckBox>(R.id.cb_done)
        private val tvName = view.findViewById<TextView>(R.id.tv_habit_name)
        private val tvTime = view.findViewById<TextView>(R.id.tv_habit_time)
        private val tvStreak = view.findViewById<TextView>(R.id.tv_habit_streak)

        fun bind(habit: Habit) {
            tvName.text = habit.name
            tvTime.text = "🕐 ${habit.desiredTime} · ${habit.cadence}"

            val today = LocalDate.now()
            val result = StreakCalculator.calculate(habit.id, service.getAllCheckIns(), today)
            tvStreak.text = "🔥 ${result.currentStreak}"

            val completedToday = service.getCheckIns(habit.id)
                .any { it.date == today && it.completed }
            cb.setOnCheckedChangeListener(null)
            cb.isChecked = completedToday
            cb.setOnCheckedChangeListener { _, checked ->
                service.checkIn(CheckInEntry(habit.id, today, checked))
                refresh()
            }
        }
    }
}
