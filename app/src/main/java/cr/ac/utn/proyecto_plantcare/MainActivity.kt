package cr.ac.utn.proyecto_plantcare

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import cr.ac.utn.proyecto_plantcare.Util.util
import cr.ac.utn.proyecto_plantcare.domain.model.Plant
import cr.ac.utn.proyecto_plantcare.domain.model.PlantLocation
import cr.ac.utn.proyecto_plantcare.domain.model.WateringFrequency
import cr.ac.utn.proyecto_plantcare.viewmodel.PlantRoomViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var plantViewModel: PlantRoomViewModel
    private var allPlants: List<Plant> = emptyList()
    private var selectedLocation: PlantLocation? = null
    private var selectedFrequency: WateringFrequency? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        plantViewModel = ViewModelProvider(
            this,
            PlantRoomViewModel.Factory(application)
        )[PlantRoomViewModel::class.java]

        findViewById<Button>(R.id.btnAddPlant)
            .setOnClickListener(View.OnClickListener { view ->

                util.openActivity(
                    this,
                    AddPlantActivity::class.java
                )
            })

        findViewById<Button>(R.id.btnMap)
            .setOnClickListener(View.OnClickListener { view ->

                util.openActivity(
                    this,
                    MapActivity::class.java
                )
            })

        findViewById<EditText>(R.id.etSearchPlant)
            .addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    showPlants()
                }

                override fun afterTextChanged(s: Editable?) {
                }
            })

        findViewById<Button>(R.id.btnAllPlants)
            .setOnClickListener(View.OnClickListener { view ->

                selectedLocation = null
                selectedFrequency = null

                updateFilterButtons()
                showPlants()
            })

        findViewById<Button>(R.id.btnIndoorPlants)
            .setOnClickListener(View.OnClickListener { view ->

                selectedLocation =
                    if (selectedLocation == PlantLocation.INDOOR) {
                        null
                    } else {
                        PlantLocation.INDOOR
                    }

                updateFilterButtons()
                showPlants()
            })

        findViewById<Button>(R.id.btnOutdoorPlants)
            .setOnClickListener(View.OnClickListener { view ->

                selectedLocation =
                    if (selectedLocation == PlantLocation.OUTDOOR) {
                        null
                    } else {
                        PlantLocation.OUTDOOR
                    }

                updateFilterButtons()
                showPlants()
            })

        findViewById<Button>(R.id.btnDailyPlants)
            .setOnClickListener(View.OnClickListener { view ->

                selectedFrequency =
                    if (selectedFrequency == WateringFrequency.DAILY) {
                        null
                    } else {
                        WateringFrequency.DAILY
                    }

                updateFilterButtons()
                showPlants()
            })

        findViewById<Button>(R.id.btnThreeDaysPlants)
            .setOnClickListener(View.OnClickListener { view ->

                selectedFrequency =
                    if (
                        selectedFrequency ==
                        WateringFrequency.EVERY_THREE_DAYS
                    ) {
                        null
                    } else {
                        WateringFrequency.EVERY_THREE_DAYS
                    }

                updateFilterButtons()
                showPlants()
            })

        findViewById<Button>(R.id.btnWeeklyPlants)
            .setOnClickListener(View.OnClickListener { view ->

                selectedFrequency =
                    if (selectedFrequency == WateringFrequency.WEEKLY) {
                        null
                    } else {
                        WateringFrequency.WEEKLY
                    }

                updateFilterButtons()
                showPlants()
            })

        findViewById<Button>(R.id.btnFifteenDaysPlants)
            .setOnClickListener(View.OnClickListener { view ->

                selectedFrequency =
                    if (
                        selectedFrequency ==
                        WateringFrequency.EVERY_FIFTEEN_DAYS
                    ) {
                        null
                    } else {
                        WateringFrequency.EVERY_FIFTEEN_DAYS
                    }

                updateFilterButtons()
                showPlants()
            })

        updateFilterButtons()

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                plantViewModel.plants.collect { plants ->

                    allPlants = plants
                    showPlants()
                }
            }
        }

        showPlants()
    }

    private fun updateButtonColor(
        button: Button,
        isSelected: Boolean
    ) {

        button.backgroundTintList = ColorStateList.valueOf(
            getColor(
                if (isSelected) {
                    R.color.plant_green
                } else {
                    R.color.plant_pink
                }
            )
        )

        button.setTextColor(
            getColor(
                if (isSelected) {
                    R.color.plant_white
                } else {
                    R.color.plant_green_dark
                }
            )
        )
    }

    private fun updateFilterButtons() {

        updateButtonColor(
            findViewById(R.id.btnAllPlants),
            selectedLocation == null &&
                    selectedFrequency == null
        )

        updateButtonColor(
            findViewById(R.id.btnIndoorPlants),
            selectedLocation == PlantLocation.INDOOR
        )

        updateButtonColor(
            findViewById(R.id.btnOutdoorPlants),
            selectedLocation == PlantLocation.OUTDOOR
        )

        updateButtonColor(
            findViewById(R.id.btnDailyPlants),
            selectedFrequency == WateringFrequency.DAILY
        )

        updateButtonColor(
            findViewById(R.id.btnThreeDaysPlants),
            selectedFrequency ==
                    WateringFrequency.EVERY_THREE_DAYS
        )

        updateButtonColor(
            findViewById(R.id.btnWeeklyPlants),
            selectedFrequency == WateringFrequency.WEEKLY
        )

        updateButtonColor(
            findViewById(R.id.btnFifteenDaysPlants),
            selectedFrequency ==
                    WateringFrequency.EVERY_FIFTEEN_DAYS
        )
    }

    private fun showPlants() {

        val plantContainer = findViewById<LinearLayout>(
            R.id.plantContainer
        )

        plantContainer.removeAllViews()

        val searchText = findViewById<EditText>(
            R.id.etSearchPlant
        ).text.toString().trim()

        val filtered = allPlants.filter { plant ->

            val matchesSearch =
                searchText.isEmpty() ||
                        plant.name.contains(
                            searchText,
                            ignoreCase = true
                        ) ||
                        plant.id.toString().contains(searchText)

            val matchesLocation =
                selectedLocation == null ||
                        plant.location == selectedLocation

            val matchesFrequency =
                selectedFrequency == null ||
                        plant.wateringFrequency == selectedFrequency

            matchesSearch &&
                    matchesLocation &&
                    matchesFrequency
        }

        if (filtered.isEmpty()) {

            val message = TextView(this)

            message.setText(R.string.no_data_found)
            message.textSize = 17f

            message.setTextColor(
                getColor(R.color.plant_gray)
            )

            plantContainer.addView(message)
            return
        }

        for (plant in filtered) {

            val card = LinearLayout(this)

            card.orientation = LinearLayout.VERTICAL
            card.setPadding(24, 20, 24, 20)

            card.setBackgroundColor(
                getColor(R.color.plant_white)
            )

            // Plant name
            val name = TextView(this)

            name.text = plant.name + "  >"
            name.textSize = 21f

            name.setTextColor(
                getColor(R.color.plant_green_dark)
            )

            name.setTypeface(null, Typeface.BOLD)

            card.addView(name)

            // Species
            val species = TextView(this)

            species.text = plant.species
            species.textSize = 14f

            species.setTextColor(
                getColor(R.color.plant_gray)
            )

            species.setPadding(0, 5, 0, 5)

            card.addView(species)

            // Location
            val location = TextView(this)

            location.setText(
                if (plant.location == PlantLocation.INDOOR) {
                    R.string.plant_indoor
                } else {
                    R.string.plant_outdoor
                }
            )

            location.textSize = 15f

            location.setTextColor(
                getColor(R.color.plant_green)
            )

            location.setPadding(0, 8, 0, 8)

            card.addView(location)

            // Watering frequency
            val frequency = TextView(this)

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

            frequency.text =
                getString(R.string.watering_frequency) +
                        ": " +
                        getString(frequencyLabel)

            frequency.textSize = 14f

            frequency.setTextColor(
                getColor(R.color.plant_green_dark)
            )

            card.addView(frequency)

            // Plant ID
            val id = TextView(this)

            id.text =
                getString(R.string.plant_id) +
                        ": " +
                        plant.id

            id.textSize = 12f

            id.setTextColor(
                getColor(R.color.plant_gray)
            )

            id.setPadding(0, 10, 0, 0)

            card.addView(id)

            // Open details
            card.setOnClickListener(
                View.OnClickListener { view ->

                    val intent = Intent(
                        this,
                        PlantDetailActivity::class.java
                    )

                    intent.putExtra(
                        "plant_id",
                        plant.id
                    )

                    startActivity(intent)
                }
            )

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 0, 0, 16)

            plantContainer.addView(card, params)
        }
    }
}
