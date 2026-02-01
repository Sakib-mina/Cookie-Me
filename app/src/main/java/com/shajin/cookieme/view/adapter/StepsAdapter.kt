package com.shajin.cookieme.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.shajin.cookieme.R

class StepsAdapter(private val steps: List<String>) :
    RecyclerView.Adapter<StepsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtStepNum: TextView = view.findViewById(R.id.txtStepNumber)
        val txtStepDesc: TextView = view.findViewById(R.id.txtStepDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_step, parent, false)
        return ViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.txtStepNum.text = (position + 1).toString()
        holder.txtStepDesc.text = steps[position]
    }

    override fun getItemCount() = steps.size
}