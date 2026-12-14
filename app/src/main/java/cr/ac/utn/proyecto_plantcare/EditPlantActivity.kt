package cr.ac.utn.proyecto_plantcare

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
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
import java.time.LocalDate

class EditPlantActivity : AppCompatActivity(),
    DatePickerDialog.OnDateSetListener {

    private lateinit var plantViewModel: PlantRoomViewModel

    private var plantId: Int = 0
    private lateinit var currentPlant: Plant
    private var newAcquisitionDate: LocalDate? = null
    private var isUpdating: Boolean = false

    private lateinit var txtName: EditText
    private lateinit var txtSpecies: EditText
    private lateinit var txtNotes: EditText
    private lateinit var tvAcqDate: TextView
    private lateinit var btnSaveChanges: Button
    private lateinit var btnAcqDate: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_plant)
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

        txtName = findViewById(R.id.etEditPlantName)
        txtSpecies = findViewById(R.id.etEditPlantSpecies)
        txtNotes = findViewById(R.id.etEditPlantNotes)
        tvAcqDate = findViewById(R.id.tvAcqDate)
        btnSaveChanges = findViewById(R.id.btnSaveChanges)
        btnAcqDate = findViewById(R.id.btnAcqDate)

        btnSaveChanges.isEnabled = false
        btnAcqDate.isEnabled = false

        btnAcqDate.setOnClickListener(
            View.OnClickListener { view ->
                showDatePickerDialog()
            }
        )

        btnSaveChanges.setOnClickListener(
            View.OnClickListener { view ->
                confirmUpdatePlant()
            }
        )

        findViewById<Button>(R.id.btnEditCancel)
            .setOnClickListener(View.OnClickListener { view ->
                finish()
            })

        findViewById<Button>(R.id.btnBack)
            .setOnClickListener(View.OnClickListener { view ->
                finish()
            })

        if (plantId <= 0) {

            Toast.makeText(
                this,
                R.string.load_error,
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        loadPlant()
    }

    private fun loadPlant() {

        lifecycleScope.launch {

            try {

                val plant = plantViewModel.getPlantById(plantId)

                if (plant == null) {

                    Toast.makeText(
                        this@EditPlantActivity,
                        R.string.load_error,
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                    return@launch
                }

                currentPlant = plant

                findViewById<TextView>(
                    R.id.tvPlantName
                ).text = plant.name

                findViewById<TextView>(
                    R.id.tvPlantSpecie
                ).text = plant.species

                findViewById<TextView>(
                    R.id.tvLocation
                ).setText(
                    if (plant.location == PlantLocation.INDOOR) {
                        R.string.plant_indoor
                    } else {
                        R.string.plant_outdoor
                    }
                )

                val frequencyLabel = when (
                    plant.wateringFrequency
                ) {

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

                tvAcqDate.text = formatDate(
                    plant.acquisitionDate
                )

                findViewById<TextView>(
                    R.id.tvNotes
                ).text = plant.notes

                btnSaveChanges.isEnabled = true
                btnAcqDate.isEnabled = true

            } catch (e: Exception) {

                Toast.makeText(
                    this@EditPlantActivity,
                    R.string.load_error,
                    Toast.LENGTH_LONG
                ).show()

                finish()
            }
        }
    }

    private fun formatDate(date: LocalDate): String {
        return "${date.dayOfMonth}/${date.monthValue}/${date.year}"
    }

    private fun showDatePickerDialog() {

        if (!::currentPlant.isInitialized) {
            return
        }

        val date = newAcquisitionDate
            ?: currentPlant.acquisitionDate

        val dialog = DatePickerDialog(
            this,
            this,
            date.year,
            date.monthValue - 1,
            date.dayOfMonth
        )

        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    override fun onDateSet(
        view: DatePicker?,
        year: Int,
        month: Int,
        dayOfMonth: Int
    ) {

        val selectedDate = LocalDate.of(
            year,
            month + 1,
            dayOfMonth
        )

        if (selectedDate.isAfter(LocalDate.now())) {

            Toast.makeText(
                this,
                R.string.future_date_error,
                Toast.LENGTH_LONG
            ).show()

            return
        }

        newAcquisitionDate = selectedDate

        tvAcqDate.text =
            formatDate(currentPlant.acquisitionDate) +
                    "  ->  " +
                    formatDate(selectedDate)
    }

    private fun getSelectedLocation(): PlantLocation {

        return when {

            findViewById<RadioButton>(
                R.id.rbIndoor
            ).isChecked -> PlantLocation.INDOOR

            findViewById<RadioButton>(
                R.id.rbOutdoor
            ).isChecked -> PlantLocation.OUTDOOR

            else -> currentPlant.location
        }
    }

    private fun getSelectedFrequency(): WateringFrequency {

        return when {

            findViewById<RadioButton>(
                R.id.rbWaterDaily
            ).isChecked -> WateringFrequency.DAILY

            findViewById<RadioButton>(
                R.id.rbWaterThreeDays
            ).isChecked ->
                WateringFrequency.EVERY_THREE_DAYS

            findViewById<RadioButton>(
                R.id.rbWaterWeekly
            ).isChecked -> WateringFrequency.WEEKLY

            findViewById<RadioButton>(
                R.id.rbWaterFifteenDays
            ).isChecked ->
                WateringFrequency.EVERY_FIFTEEN_DAYS

            else -> currentPlant.wateringFrequency
        }
    }

    private fun confirmUpdatePlant() {

        if (!::currentPlant.isInitialized || isUpdating) {
            return
        }

        val name = txtName.text.toString().trim()
            .ifBlank { currentPlant.name }

        val species = txtSpecies.text.toString().trim()
            .ifBlank { currentPlant.species }

        val notes = txtNotes.text.toString().trim()
            .ifBlank { currentPlant.notes }

        if (
            name.isBlank() ||
            species.isBlank() ||
            name.length > 80 ||
            species.length > 100 ||
            notes.length > 500
        ) {

            Toast.makeText(
                this,
                R.string.invalid_data,
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val finalDate = newAcquisitionDate
            ?: currentPlant.acquisitionDate

        if (finalDate.isAfter(LocalDate.now())) {

            Toast.makeText(
                this,
                R.string.future_date_error,
                Toast.LENGTH_LONG
            ).show()

            return
        }

        AlertDialog.Builder(this)
            .setMessage(R.string.dialog_update)
            .setPositiveButton(R.string.dialog_yes) { dialog, which ->
                updatePlant()
            }
            .setNegativeButton(R.string.dialog_no) { dialog, which ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updatePlant() {

        if (isUpdating || !::currentPlant.isInitialized) {
            return
        }

        val updatedPlant = currentPlant.copy(
            // The ID is not editable
            name = txtName.text.toString().trim()
                .ifBlank { currentPlant.name },

            species = txtSpecies.text.toString().trim()
                .ifBlank { currentPlant.species },

            location = getSelectedLocation(),

            wateringFrequency = getSelectedFrequency(),

            notes = txtNotes.text.toString().trim()
                .ifBlank { currentPlant.notes },

            acquisitionDate = newAcquisitionDate
                ?: currentPlant.acquisitionDate
        )

        isUpdating = true
        btnSaveChanges.isEnabled = false

        plantViewModel.updatePlant(
            updatedPlant,

            onComplete = {

                Toast.makeText(
                    this,
                    R.string.msg_plant_updated,
                    Toast.LENGTH_LONG
                ).show()

                finish()
            },

            onError = {

                isUpdating = false
                btnSaveChanges.isEnabled = true

                Toast.makeText(
                    this,
                    R.string.update_error,
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}


