package my.edu.umt.parkingfee

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import my.edu.umt.parkingfee.databinding.ActivityResultBinding
import java.util.Locale

class ResultActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val initialLeft = binding.main.paddingLeft
        val initialTop = binding.main.paddingTop
        val initialRight = binding.main.paddingRight
        val initialBottom = binding.main.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                initialLeft + systemBars.left,
                initialTop + systemBars.top,
                initialRight + systemBars.right,
                initialBottom + systemBars.bottom
            )
            insets
        }

        val plate = intent.getStringExtra(EXTRA_PLATE).orEmpty()
        val vehicle = intent.getStringExtra(EXTRA_VEHICLE).orEmpty()
        val hours = intent.getIntExtra(EXTRA_HOURS, 0)
        val fee = intent.getDoubleExtra(EXTRA_FEE, 0.0)
        val formattedFee = String.format(Locale.getDefault(), "RM %.2f", fee)

        binding.textPlate.text = "Plate Number: $plate"
        binding.textVehicle.text = "Vehicle: $vehicle"
        binding.textHours.text = "Hours: $hours"
        binding.textFee.text = "Total Fee: $formattedFee"

        binding.btnNew.setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }

        binding.btnshare.setOnClickListener {
            val shareText = buildString {
                appendLine("Parking Fee Receipt")
                appendLine("Plate Number: $plate")
                appendLine("Vehicle: $vehicle")
                appendLine("Hours: $hours")
                append("Total Fee: $formattedFee")
            }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Parking Fee Receipt")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Parking Fee"))
        }
    }

    companion object {
        const val EXTRA_PLATE = "extra_plate"
        const val EXTRA_VEHICLE = "extra_vehicle"
        const val EXTRA_HOURS = "extra_hours"
        const val EXTRA_FEE = "extra_fee"
    }
}
