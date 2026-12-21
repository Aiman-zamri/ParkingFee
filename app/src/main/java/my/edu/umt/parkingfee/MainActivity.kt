package my.edu.umt.parkingfee

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import my.edu.umt.parkingfee.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    private val resultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            binding.editPlate.text?.clear()
            binding.editHours.text?.clear()
            binding.radioCar.isChecked = true
            binding.textError.text = ""
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        showCount()
        binding.btnCalculate.setOnClickListener {
            onCalculate()
        }
    }

    private fun onCalculate() {
        val plateNum = binding.editPlate.text.toString().trim()
        if (plateNum.isEmpty()) {
            binding.textError.text = "Please enter Plate Number"
            return
        }

        val hours = binding.editHours.text.toString().trim().toIntOrNull()
        if (hours == null || hours < 1 || hours > 24) {
            binding.textError.text = "Hours must be 1 to 24"
            return
        }

        val isCar = binding.radioCar.isChecked
        val vehicleType = if (isCar) "Car" else "Motorcycle"
        val fee = calculateFee(hours, isCar)
        binding.textError.text = ""

        viewModel.incrementCount()
        showCount()

        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra(ResultActivity.EXTRA_PLATE, plateNum)
            putExtra(ResultActivity.EXTRA_VEHICLE, vehicleType)
            putExtra(ResultActivity.EXTRA_HOURS, hours)
            putExtra(ResultActivity.EXTRA_FEE, fee)
        }
        resultLauncher.launch(intent)
    }

    private fun showCount() {
        binding.textCount.text = "Calculation today: ${viewModel.calculationCount}"
    }

    private fun calculateFee(hours: Int, isCar: Boolean): Double {
        return when {
            isCar && hours < 24 -> hours * 2.00
            isCar -> 10.00
            hours < 24 -> hours * 1.00
            else -> 5.00
        }
    }
}
