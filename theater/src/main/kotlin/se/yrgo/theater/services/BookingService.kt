package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.domain.Seat

@Service
class BookingService(repository: SeatRepository) {
    fun isSeatFree(row: Char, num: Int, repository: SeatRepository) : Boolean {
        val checkSeat : Seat? = TheaterService(repository).find(row, num)
        if(checkSeat != null){
            return true
        }
        else{
            return false
        }
    }
}