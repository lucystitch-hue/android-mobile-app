package com.imt.test.ui.ticketMemorial.listBettingTicketMemorial

import android.annotation.SuppressLint
import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.checkbox.MaterialCheckBox
import com.imt.test.R
import com.imt.test.databinding.ItemBettingTicketBinding
import com.imt.test.ui.models.BettingTicketModel

@SuppressLint("NotifyDataSetChanged")
class ListBettingTicketAdapter(
    private val navigateCallback: (BettingTicketModel) -> Unit,
    private val updateItemCallback: (BettingTicketModel) -> Unit,
    private val selectionCountChange: () -> Unit
) : RecyclerView.Adapter<ListBettingTicketAdapter.ListBettingTicketViewHolder>() {

    var currentList: MutableList<BettingTicketModel> = mutableListOf()
    override fun onCreateViewHolder(p0: ViewGroup, p1: Int): ListBettingTicketViewHolder {
        val binding = ItemBettingTicketBinding.inflate(LayoutInflater.from(p0.context))
        return ListBettingTicketViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return currentList.size
    }

    override fun onBindViewHolder(p0: ListBettingTicketViewHolder, p1: Int) {
        val item = currentList[p1]
        when (item.grade) {
            "J-GI", "J-GI", "GI", "GI", "JpnI" -> p0.tvType.background.colorFilter =
                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                    p0.itemView.context.getColor(R.color.bg_type_blue), BlendModeCompat.SRC_ATOP
                )

            "J-GII", "J-GII", "GII", "GII", "JpnII" -> p0.tvType.background.colorFilter =
                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                    p0.itemView.context.getColor(R.color.bg_type_red), BlendModeCompat.SRC_ATOP
                )

            "J-GIII", "J-GIII", "GIII", "GIII", "JpnIII" -> p0.tvType.background.colorFilter =
                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                    p0.itemView.context.getColor(R.color.bg_type_green), BlendModeCompat.SRC_ATOP
                )
            // "L"
            else -> p0.tvType.background.colorFilter = BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                p0.itemView.context.getColor(R.color.bg_type_grey), BlendModeCompat.SRC_ATOP
            )
        }
        p0.cbTicket.visibility = if (item.isSelected != null) VISIBLE else GONE

        p0.cbTicket.setOnCheckedChangeListener(null)


        item.isSelected?.let {
            p0.cbTicket.isChecked = it
            selectionCountChange.invoke()
        }

        p0.cbTicket.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                currentList[p1].isSelected?.let {
                    currentList[p1] = currentList[p1].copy(isSelected = true)
                }
            } else {
                currentList[p1].isSelected?.let {
                    currentList[p1] = currentList[p1].copy(isSelected = false)
                }
            }
            updateItemCallback(currentList[p1].copy(isSelected = isChecked))
            selectionCountChange.invoke()
        }

        p0.root.setOnClickListener {
            if (item.isSelected == null) navigateCallback.invoke(item)
            else p0.cbTicket.toggle()
        }

        p0.tvType.visibility = if (item.grade.isNullOrEmpty()) GONE else VISIBLE

        var month = ""
        var date = ""
        var year = ""
        var raceNo = ""
        if (item.date.isNotEmpty() && item.date.subSequence(4, 8).toString() == "    ") {
            month = if (item.date.subSequence(0, 2).toString().isNotEmpty() && item.date.subSequence(0, 2)
                    .toString() != "  "
            ) {
                item.date.subSequence(0, 2).toString()
            } else ""
            date = if (item.date.subSequence(2, 4).toString().isNotEmpty() && item.date.subSequence(2, 4)
                    .toString() != "  "
            ) {
                item.date.subSequence(2, 4).toString()
            } else ""
            year = if (item.date.subSequence(4, 8).toString().isNotEmpty() && item.date.subSequence(4, 8)
                    .toString() != "    "
            ) {
                item.date.subSequence(4, 8).toString() + " Year"
            } else ""
        } else if (item.date.isNotEmpty() && item.date.subSequence(4, 8).toString() != "    ") {
            month = if (item.date.subSequence(4, 6).toString().isNotEmpty() && item.date.subSequence(4, 6)
                    .toString() != "  "
            ) {
                item.date.subSequence(4, 6).toString() + " Month"
            } else ""
            date = if (item.date.subSequence(6, 8).toString().isNotEmpty() && item.date.subSequence(6, 8)
                    .toString() != "  "
            ) {
                item.date.subSequence(6, 8).toString()
            } else ""
            year = if (item.date.subSequence(0, 4).toString().isNotEmpty() && item.date.subSequence(0, 4)
                    .toString() != "    "
            ) {
                item.date.subSequence(0, 4).toString()
            } else ""
        }
        if (date.subSequence(0, 1) == "0") {
            date = date.subSequence(1, 2).toString()
        }
        if (month.subSequence(0, 1) == "0") {
            month = month.subSequence(1, 2).toString()
        }
        p0.tvNameRace.text = item.name.replace("　", "")
        p0.tvType.text = item.grade
        raceNo = if (item.raceNo.subSequence(0, 1) == "0") {
            item.raceNo.subSequence(1, 2).toString() + "R"
        } else {
            "${item.raceNo}R"
        }
        p0.tvHorseNumber.text = raceNo
        p0.tvRaceTime.text = buildString {
            append(year)
            append(month)
            append(date)
        }
        p0.tvCity.text = item.place

    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setList(newList: MutableList<BettingTicketModel>) {
        currentList = newList
        notifyDataSetChanged()
    }

//    fun toggleMutiple() {
//        currentList = currentList.map { elem -> elem.copy(isSelected = false) }.toMutableList()
//        notifyDataSetChanged()
//    }
//
//    fun selectAll() {
//        currentList = currentList.map { elem -> elem.copy(isSelected = true) }.toMutableList()
//        notifyDataSetChanged()
//    }

    private fun toggleSelection(pos: Int) {
        notifyItemChanged(pos)
    }

    inner class ListBettingTicketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val root = itemView
        val cbTicket: MaterialCheckBox = itemView.findViewById(R.id.cb_ticket)
        val tvRaceTime: TextView = itemView.findViewById(R.id.tvRaceTime)
        val tvHorseNumber: TextView = itemView.findViewById(R.id.tvHorseNumber)
        val tvNameRace: TextView = itemView.findViewById(R.id.tvNameRace)
        val tvType: TextView = itemView.findViewById(R.id.tvType)
        val tvCity: TextView = itemView.findViewById(R.id.tvCity)
    }
}

class SpacesItemTicketDecoration(private val space: Int) : RecyclerView.ItemDecoration() {override fun getItemOffsets(
    outRect: Rect,
    view: View,
    parent: RecyclerView,
    state: RecyclerView.State
) {
    outRect.left = space/4
    outRect.right = space/4
    outRect.bottom = space/2
}
}