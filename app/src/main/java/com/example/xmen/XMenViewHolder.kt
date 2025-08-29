package com.example.xmen

import android.content.Intent
import android.util.Log
import android.view.ContextMenu
import android.view.ContextMenu.ContextMenuInfo
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.xmen.databinding.XMenBinding
import com.example.xmen.model.XMen
import org.bson.types.ObjectId

class XMenViewHolder(val ui: XMenBinding) : RecyclerView.ViewHolder(ui.root) {
    companion object { val
            MENU_EDIT = 1
        val MENU_DELETE = 2
    }

    var xmenId: ObjectId? = null
    var xmen: XMen? = null
        set(value) {
            // Only set data if xmen is not null
            if (value != null) {
                xmenId = value.id
                ui.image.setImageResource(value.idImage ?: R.drawable.undef)  // Default to undefined image if null
                ui.nom.text = value.nom
                ui.powers.text = value.power
                ui.alias.text = value.alias
                ui.description.text = value.description
                ui.confrerie.text = value.confrerie
            }
        }

    var onItemClick: ((ObjectId?) -> Unit)? = null

    init {
        ui.root.setOnClickListener(this::onClick)
        itemView.setOnCreateContextMenuListener(this::onCreateContextMenu);
    }

    private fun onClick(view: View?) {
        Log.i("Xmen", "Click on item with ID: $xmenId")
        onItemClick?.invoke(xmenId)  // Safe call to invoke onItemClick
    }

    private fun onCreateContextMenu(menu:ContextMenu,view: View?,menuInfo:ContextMenuInfo){
        val intent= Intent().putExtra(EditActivity.EXTRA_ID, xmenId?.toHexString())
        menu.setHeaderTitle(ui.nom.text)
        menu.add(0, MENU_EDIT, 0, "Edit").intent = intent
        menu.add(0, MENU_DELETE, 0, "Delete").intent = intent

    }
}
