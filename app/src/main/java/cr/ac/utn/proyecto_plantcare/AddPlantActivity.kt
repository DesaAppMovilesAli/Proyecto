package cr.ac.utn.proyecto_plantcare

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
import cr.ac.utn.proyecto_plantcare.domain.model.Plant
import cr.ac.utn.proyecto_plantcare.domain.model.PlantLocation
import cr.ac.utn.proyecto_plantcare.domain.model.WateringFrequency
import cr.ac.utn.proyecto_plantcare.viewmodel.PlantRoomViewModel
import java.time.LocalDate

class AddPlantActivity : AppCompatActivity(),
    DatePickerDialog.OnDateSetListener {

    private lateinit var plantViewModel: PlantRoomViewModel
    private lateinit var txtName: EditText
    private lateinit var txtSpecies: EditText
    private lateinit var txtNotes: EditText
    private lateinit var tvAcqDate: TextView
    private lateinit var btnSave: Button

    private var acquisitionDate: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_plant)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        plantViewModel = ViewModelProvider(
            this,
            PlantRoomViewModel.Factory(application)
        )[PlantRoomViewModel::class.java]

        txtName = findViewById(R.id.etPlantName)
        txtSpecies = findViewById(R.id.etPlantSpecies)
        txtNotes = findViewById(R.id.etPlantNotes)
        tvAcqDate = findViewById(R.id.tvAcqDate)
        btnSave = findViewById(R.id.btnSave)

        tvAcqDate.text = formatDate(acquisitionDate)

        val btnAcqDate = findViewById<ImageButton>(
            R.id.btnAcqDate
        )

        btnAcqDate.setOnClickListener(
            View.OnClickListener { view ->
                showDatePickerDialog()
            }
        )

        btnSave.setOnClickListener(
            View.OnClickListener { view ->
                savePlant()
            }
        )

        findViewById<Button>(R.id.btnCancel2)
            .setOnClickListener(View.OnClickListener { view ->
                finish()
            })

        findViewById<Button>(R.id.btnBack)
            .setOnClickListener(View.OnClickListener { view ->
                finish()
            })
    }

    private fun showDatePickerDialog() {

        val dialog = DatePickerDialog(
            this,
            this,
            acquisitionDate.year,
            acquisitionDate.monthValue - 1,
            acquisitionDate.dayOfMonth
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

        acquisitionDate = selectedDate
        tvAcqDate.text = formatDate(acquisitionDate)
    }

    private fun formatDate(date: LocalDate): String {
        return "${date.dayOfMonth}/${date.monthValue}/${date.year}"
    }

    private fun getSelectedLocation(): PlantLocation? {

        return when {

            findViewById<RadioButton>(
                R.id.rbIndoor
            ).isChecked -> PlantLocation.INDOOR

            findViewById<RadioButton>(
                R.id.rbOutdoor
            ).isChecked -> PlantLocation.OUTDOOR

            else -> null
        }
    }

    private fun getSelectedFrequency(): WateringFrequency? {

        return when {

            findViewById<RadioButton>(
                R.id.rbWaterDaily
            ).isChecked -> WateringFrequency.DAILY

            findViewById<RadioButton>(
                R.id.rbWaterThreeDays
            ).isChecked -> WateringFrequency.EVERY_THREE_DAYS

            findViewById<RadioButton>(
                R.id.rbWaterWeekly
            ).isChecked -> WateringFrequency.WEEKLY

            findViewById<RadioButton>(
                R.id.rbWaterFifteenDays
            ).isChecked -> WateringFrequency.EVERY_FIFTEEN_DAYS

            else -> null
        }
    }

    private fun savePlant() {

        val name = txtName.text.toString().trim()
        val species = txtSpecies.text.toString().trim()
        val notes = txtNotes.text.toString().trim()
        val location = getSelectedLocation()
        val frequency = getSelectedFrequency()

        if (
            name.isBlank() ||
            species.isBlank() ||
            location == null ||
            frequency == null ||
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

        if (acquisitionDate.isAfter(LocalDate.now())) {

            Toast.makeText(
                this,
                R.string.future_date_error,
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val plant = Plant(
            name = name,
            species = species,
            location = location,
            wateringFrequency = frequency,
            notes = notes,
            photo = "",
            acquisitionDate = acquisitionDate
        )

        btnSave.isEnabled = false

        plantViewModel.createPlant(
            plant,

            onComplete = {

                Toast.makeText(
                    this,
                    R.string.msg_plant_saved,
                    Toast.LENGTH_LONG
                ).show()

                finish()
            },

            onError = {

                btnSave.isEnabled = true

                Toast.makeText(
                    this,
                    R.string.save_error,
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}

