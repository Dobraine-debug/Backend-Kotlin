package se.yrgo.theater.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.domain.Seat
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService

@Controller
class MainController(private val repository: SeatRepository){
    private val seats: TheaterService = TheaterService(repository)
    private val booking: BookingService = BookingService(repository)

    @GetMapping("/helloworld")
    fun helloWorld(model: Model): String{
        model.addAttribute("message", "Hello from Kotlin!")
        return ("helloworld")
    }
    @GetMapping("")
    fun homePage(model: Model): String{
        model.addAttribute("bean", CheckAvailabiltyBackingBean())
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabiltyBackingBean,
                           model: Model): String{
        val foundSeat : Seat = seats.find(bean.selectedSeatRow, bean.selectedSeatNum)
        if(booking.isSeatFree(foundSeat.row, foundSeat.num, repository)){
            bean.result = "Seat available"
        }
        else{
            bean.result = "Seat not available"
        }
        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("bootstrap")
    fun createInitialData(model: Model) :String{
        val seats = seats.seats
        repository.saveAll(seats)
        return homePage(model)
    }
}