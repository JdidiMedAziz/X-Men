package com.example.xmen

import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.xmen.databinding.ActivityEditBinding
import com.example.xmen.model.XMen
import io.realm.Realm
import org.bson.types.ObjectId

class EditActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ID = "id"
    }

    private lateinit var ui: ActivityEditBinding
    private lateinit var realm: Realm
    private var idXMen: ObjectId? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ui = ActivityEditBinding.inflate(layoutInflater)
        setContentView(ui.root)
        setSupportActionBar(ui.toolbar)

        realm = Realm.getDefaultInstance()

        // Fetch XMen data asynchronously
        val xmens = realm.where(XMen::class.java).findAllAsync()
        val idstr=intent.getStringExtra(EXTRA_ID)
        idXMen=if (idstr != null){
            ObjectId(idstr)
        }else
            null
        Log.i("XMen", "EditActivity on $idXMen")
        if (idXMen!=null){
            realm.executeTransactionAsync{
                val xmen=it.where(XMen::class.java).equalTo("id", idXMen).findFirst()
                setXMen(xmen)
            }
        }



    }

    private fun setXMen(xmen: XMen?) {
        if(xmen == null)
            return
        ui.nom.setText(xmen.nom)
        ui.alias.setText(xmen.alias)
        ui.powers.setText(xmen.power)
        ui.confrerie.setText(xmen.confrerie)
        ui.description.setText(xmen.description)


    }

    override fun onDestroy() {
        realm.close()
        super.onDestroy()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.accept -> {
                onAccept()
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun onAccept() {
        if (idXMen != null) {
            // Si idXMen n'est pas nul, on met à jour l'existant
            realm.executeTransactionAsync({ transactionRealm ->
                val xmen = transactionRealm.where(XMen::class.java).equalTo("id", idXMen).findFirst()
                if (xmen != null) {
                    // Met à jour les informations du XMen
                    xmen.nom = ui.nom.text.toString()
                    xmen.alias = ui.alias.text.toString()
                    xmen.description = ui.description.text.toString()
                    xmen.power = ui.powers.text.toString()
                    xmen.confrerie = ui.confrerie.text.toString()
                    xmen.idImage = R.drawable.undef // Ou une image choisie par l'utilisateur
                }
            }, {
                // Transaction réussie
                finish() // Ferme l'activité après la mise à jour
            }, {
                // Erreur de la transaction
                Log.e("EditActivity", "Failed to update XMen.")
            })
        } else {
            // Si idXMen est nul, on crée un nouveau personnage
            realm.executeTransactionAsync({ transactionRealm ->
                XMen.create(
                    realm = transactionRealm,
                    nom = ui.nom.text.toString(),
                    alias = ui.alias.text.toString(),
                    description = ui.description.text.toString(),
                    power = ui.powers.text.toString(),
                    confrerie = ui.confrerie.text.toString(),
                    idImage = R.drawable.undef
                )
            }, {
                // Transaction réussie
                finish() // Ferme l'activité après la création
            }, {
                // Erreur de la transaction
                Log.e("EditActivity", "Failed to create new XMen.")
            })
        }
    }
}
