package com.example.xmen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.xmen.databinding.ActivityMainBinding
import com.example.xmen.model.XMen
import io.realm.Realm
import org.bson.types.ObjectId

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private lateinit var realm: Realm

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        setSupportActionBar(ui.toolbar)

        Realm.init(this)
        realm = Realm.getDefaultInstance()

        initXMens(realm)

        val xmens = realm.where(XMen::class.java).findAllAsync()

        // Create the adapter
        val adapter = XMenAdapter(xmens)
        ui.recycler.adapter = adapter
        ui.recycler.setHasFixedSize(true)
        val lm: RecyclerView.LayoutManager = LinearLayoutManager(this)
        ui.recycler.layoutManager = lm
        val dividerItemDecoration = DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        ui.recycler.addItemDecoration(dividerItemDecoration)

        // Item click listener
        adapter.onItemClick = this::onItemClick
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.reinit -> {
                val application = application as XMenApplication
                initXMens(realm)
                true
            }
            R.id.create -> {
                onEdit()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    private fun onItemClick(idXMen: ObjectId?) {
        if (idXMen == null) return  // Avoid null id
        realm.executeTransactionAsync { transactionRealm ->
            val xmen = transactionRealm.where(XMen::class.java).equalTo("id", idXMen).findFirst()
            xmen?.idImage = R.drawable.undef
            Log.i("id", idXMen.toString())
        }

    }
    private fun onReallyDelete(idXMen:ObjectId?) {
// TODO dans une transaction asynchrone, voir TP5
        realm.executeTransactionAsync { transactionRealm ->
            val xmen = transactionRealm.where(XMen::class.java).equalTo("id", idXMen).findFirst()
            if (xmen != null) {
                xmen.deleteFromRealm()
                Log.i("EditActivity", "XMen with ID $idXMen deleted successfully.")

            }
        }
    }

    private fun onEdit(idXMen: ObjectId? =null) {
        val intent = Intent(this, EditActivity::class.java)
        intent.putExtra(EditActivity.EXTRA_ID, idXMen?.toHexString())
        startActivity(intent)
        Log.i("id", idXMen.toString())
    }

    fun initXMens(realm: Realm) {
        realm.executeTransactionAsync { transactionRealm ->
            val res = getResources()
            val noms = res.getStringArray(R.array.noms)
            val alias = res.getStringArray(R.array.alias)
            val description = res.getStringArray(R.array.descriptions)
            val power = res.getStringArray(R.array.pouvoirs)
            val confrerie = res.getStringArray(R.array.confrerie)
            val images = res.obtainTypedArray(R.array.idImage)

            for (i in noms.indices) {
                val existingXMen = transactionRealm.where(XMen::class.java)
                    .equalTo("nom", noms[i])
                    .findFirst()

                if (existingXMen == null) {
                    XMen.create(
                        realm = transactionRealm,
                        nom = noms[i],
                        idImage = images.getResourceId(i, R.drawable.undef),
                        alias = alias[i],
                        description = description[i],
                        power = power[i],
                        confrerie = confrerie[i]
                    )
                }
            }
            images.recycle()
        }

    }


    override fun onContextItemSelected(item: MenuItem): Boolean {
        val idstr=item.intent?.getStringExtra(EditActivity.EXTRA_ID)
        val idXMen= if(idstr!=null){
            ObjectId(idstr)
        }
        else{
            null
        }
        return when (item.itemId){
            XMenViewHolder.MENU_EDIT->{
                onEdit(idXMen)
                true
            }
            XMenViewHolder.MENU_DELETE -> {
                onDelete(idXMen)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun onDelete(idXMen: ObjectId?) {
        AlertDialog.Builder(this)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setMessage("Vous confirmez la suppression ?")
            .setPositiveButton(android.R.string.ok) { dialog, idbtn -> onReallyDelete(idXMen)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()

    }


    override fun onDestroy() {
        realm.close()
        super.onDestroy()
    }
}
