package cr.ac.utn.proyecto_plantcare

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.proyecto_plantcare.domain.model.Plant
import cr.ac.utn.proyecto_plantcare.domain.model.PlantLocation
import cr.ac.utn.proyecto_plantcare.domain.model.WateringFrequency
import cr.ac.utn.proyecto_plantcare.viewmodel.PlantRoomViewModel
import kotlinx.coroutines.launch

class PlantDetailActivity : AppCompatActivity() {

    private lateinit var plantViewModel: PlantRoomViewModel
    private var plantId: Int = 0
    private var isDeleting: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_plant_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        plantViewModel = ViewModelProvider(
            this,
            PlantRoomViewModel.Factory(application)
        )[PlantRoomViewModel::class.java]

        plantId = intent.getIntExtra("plant_id", 0)

        if (plantId <= 0) {

            Toast.makeText(
                this,
                R.string.load_error,
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        findViewById<Button>(R.id.btnEditPlant)
            .setOnClickListener(View.OnClickListener { view ->

                val intent = Intent(
                    this,
                    EditPlantActivity::class.java
                )

                intent.putExtra("plant_id", plantId)
                startActivity(intent)
            })

        findViewById<Button>(R.id.btnDeletePlant)
            .setOnClickListener(View.OnClickListener { view ->
                confirmDeletePlant()
            })

        findViewById<Button>(R.id.btnHome)
            .setOnClickListener(View.OnClickListener { view ->
                finish()
            })
    }

    override fun onResume() {
        super.onResume()

        if (plantId > 0 && !isDeleting) {
            loadPlant()
        }
    }

    private fun loadPlant() {

        lifecycleScope.launch {

            try {

                val plant = plantViewModel.getPlantById(plantId)

                if (plant == null) {

                    Toast.makeText(
                        this@PlantDetailActivity,
                        R.string.load_error,
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                    return@launch
                }

                showPlant(plant)

            } catch (e: Exception) {

                Toast.makeText(
                    this@PlantDetailActivity,
                    R.string.load_error,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showPlant(plant: Plant) {

        findViewById<TextView>(R.id.tvPlantId).text =
            plant.id.toString()

        findViewById<TextView>(R.id.tvPlantName).text =
            plant.name

        findViewById<TextView>(R.id.tvSpecie).text =
            plant.species

        findViewById<TextView>(R.id.tvLocation).setText(
            if (plant.location == PlantLocation.INDOOR) {
                R.string.plant_indoor
            } else {
                R.string.plant_outdoor
            }
        )

        val frequencyLabel = when (plant.wateringFrequency) {

            WateringFrequency.DAILY ->
                R.string.watering_daily

            WateringFrequency.EVERY_THREE_DAYS ->
                R.string.watering_three_days

            WateringFrequency.WEEKLY ->
                R.string.watering_weekly

            WateringFrequency.EVERY_FIFTEEN_DAYS ->
                R.string.watering_fifteen_days
        }

        findViewById<TextView>(
            R.id.tvWateringFrequency
        ).setText(frequencyLabel)

        findViewById<TextView>(R.id.tvAcqDate).text =
            "${plant.acquisitionDate.dayOfMonth}/" +
                    "${plant.acquisitionDate.monthValue}/" +
                    "${plant.acquisitionDate.year}"

        findViewById<TextView>(R.id.tvNotes).text =
            plant.notes
    }

    private fun confirmDeletePlant() {

        if (isDeleting) {
            return
        }

        AlertDialog.Builder(this)
            .setMessage(R.string.dialog_delete)
            .setPositiveButton(R.string.dialog_yes) { dialog, which ->
                deletePlant()
            }
            .setNegativeButton(R.string.dialog_no) { dialog, which ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deletePlant() {

        if (isDeleting) {
            return
        }

        isDeleting = true

        val btnDeletePlant = findViewById<Button>(
            R.id.btnDeletePlant
        )

        btnDeletePlant.isEnabled = false

        plantViewModel.removePlant(
            plantId,

            onComplete = {

                Toast.makeText(
                    this,
                    R.string.msg_plant_deleted,
                    Toast.LENGTH_LONG
                ).show()

                finish()
            },

            onError = {

                isDeleting = false
                btnDeletePlant.isEnabled = true

                Toast.makeText(
                    this,
                    R.string.delete_error,
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}


