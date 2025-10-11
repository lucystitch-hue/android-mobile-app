package com.imt.test.ui.profile.information_member

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R
import com.imt.test.databinding.ItemSpinnerCustomBinding
import java.time.YearMonth


class SpinnerAdapter(
    private val itemList: ArrayList<String>,
    private val textView: TextView,
    private val dayTextView: TextView,
    private val monthTextView: TextView,
    private val yearTextView: TextView,
    private val type: SpinnerType,
    private val dayArray: ArrayList<String>,
    private val validate: () -> Unit,
    private val dismiss: () -> Unit
) : RecyclerView.Adapter<SpinnerAdapter.SpinnerViewHolder>() {


    inner class SpinnerViewHolder(
        private val binding: ItemSpinnerCustomBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: String) {
            binding.text1.text = item
            if (item == "Month" || item == "Year" || item == "Day") binding.text1.setTextColor(itemView.context.getColor(R.color.text_disable_color))
            else binding.text1.setTextColor(itemView.context.getColor(R.color.text_primary_color))

            binding.root.setOnClickListener {
                textView.text = item
                validate.invoke()
                dismiss.invoke()
                if (type == SpinnerType.MonthSpinner || type == SpinnerType.YearSpinner) {
                    if (monthTextView.text != "Month" && yearTextView.text != "Year") {
                        val year = yearTextView.text.dropLast(1).toString().toInt()
                        val month = monthTextView.text.dropLast(1).toString().toInt()
                        val daysInMonth = YearMonth.of(year, month).lengthOfMonth()
                        val newDateArray = arrayListOf("Day")
                        for (i in 1..daysInMonth) {
                            newDateArray += i.toString()
                        }
                        dayArray.clear()
                        dayArray.addAll(newDateArray)
                        if (dayTextView.text.toString() !in newDateArray) dayTextView.text = newDateArray.last()
                    }
                }

                if (textView.text == "Month" || textView.text == "Year" || textView.text == "Day") textView.setTextColor(
                    itemView.context.getColor(R.color.text_disable_color)
                )
                else textView.setTextColor(itemView.context.getColor(R.color.text_primary_color))

            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpinnerViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemSpinnerCustomBinding.inflate(inflater, parent, false)
        return SpinnerViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: SpinnerViewHolder, position: Int) {
        bind(holder, itemList[position])
    }

    private fun bind(binding: SpinnerViewHolder, item: String) {
        binding.bind(item)
    }
}