package my.edu.umt.parkingfee

import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {
    var calculationCount: Int = 0
        private set

    fun incrementCount() {
        calculationCount++
    }
}
