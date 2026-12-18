package se.yrgo.theater.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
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
        model.addAttribute("booked", false)
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabiltyBackingBean,
                           model: Model): String{

        if(booking.isSeatFree(bean.selectedSeatRow, bean.selectedSeatNum, repository)){
            bean.result = "Seat available"
            val foundSeat : Seat? = seats.find(bean.selectedSeatRow, bean.selectedSeatNum)
            val notNull: Seat = foundSeat!!
            model.addAttribute("seat", notNull)
        }
        else{
            bean.result = "Seat not available"
        }
        model.addAttribute("bean", bean)
        model.addAttribute("booked", false)
        return "seatBooking"
    }
    @PostMapping("/bookSeat")
    fun bookSeat(@RequestParam("row") row: Char, @RequestParam("num") num: Int, @ModelAttribute("bean") bean: CheckAvailabiltyBackingBean,
                 model: Model): String{
        repository.deleteByRowAndNum(row, num)
        model.addAttribute("bean", bean)
        model.addAttribute("booked", true)
        return  "seatBooking"
    }

    @GetMapping("bootstrap")
    fun createInitialData(model: Model) :String{
        val seatsCheck: List<Seat> = repository.findAll()
        if(seatsCheck.isEmpty()){
            val seats = seats.seats
            repository.saveAll(seats)
        }
        if(repository.findSeatByRowAndNum('C', 12).isNotEmpty()){
            repository.deleteByRowAndNum('C', 12)
        }
        return homePage(model)
    }
}