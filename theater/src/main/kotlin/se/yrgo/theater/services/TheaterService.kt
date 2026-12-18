package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.domain.Seat

@Service
class TheaterService(val repository: SeatRepository) {
    private val hiddenSeats = mutableListOf<Seat>()

    init {

        fun getPrice(row: Char, num: Int) : Double {
            val range: CharRange = 'N'..'O'
            return when {
                row in range -> 14.50
                num <=3 || num >= 34 -> 16.50
                row == 'A' -> 21.0
                else -> 18.0
            }

        }

        fun getDescription(row: Char, num: Int) : String {
            val range: CharRange = 'A'..'B'
            return when {
                row == 'O' -> "Back Row"
                row == 'N' -> "Cheaper Seat"
                num <=3 || num >= 34 -> "Restricted View"
                row in range -> "Best View"
                else -> "Standard Seat"
            }
        }

        for (row in 'A'..'O') {
            for (num in 1..36) {
                val newSeat = Seat()
                newSeat.row = row
                newSeat.num = num
                newSeat.price = getPrice(row, num)
                newSeat.description = getDescription(row, num)
                hiddenSeats.add(newSeat)
            }
        }
    }

    val seats
        get() = hiddenSeats.toList()

    fun find(row: Char, num:Int) :Seat?{
        val foundSeat :Seat? = repository.findByRowAndNum(row, num)
        return foundSeat
    }
}