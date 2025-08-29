package com.example.xmen

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.xmen.databinding.XMenBinding
import com.example.xmen.model.XMen
import io.realm.RealmResults
import org.bson.types.ObjectId

class XMenAdapter(val xmens: RealmResults<XMen>) : RecyclerView.Adapter<XMenViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): XMenViewHolder {
        val binding = XMenBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return XMenViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return xmens.count()
    }

    override fun onBindViewHolder(holder: XMenViewHolder, position: Int) {
        holder.xmen = xmens[position]
        holder.onItemClick=onItemClick
    }
    init {
        xmens.addChangeListener{ _, changeSet->
            for (change in changeSet.deletionRanges) { notifyItemRangeRemoved(change.startIndex,
            change.length)
        }
            for (change in changeSet.insertionRanges) { notifyItemRangeInserted(change.startIndex,
                change.length)
            }
            for (change in changeSet.changeRanges) { notifyItemRangeChanged(change.startIndex,
                change.length)
            }
        }
    }
    //----------------------------
    lateinit var onItemClick:(ObjectId?)->Unit


}