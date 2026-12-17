package se.yrgo.theater.data

import org.springframework.data.jpa.repository.JpaRepository
import se.yrgo.theater.domain.Seat
import java.util.Optional

interface SeatRepository : JpaRepository<Seat, Long> {

    fun findByRowAndNum(row: Char, num: Int): Seat

    fun findAllByRow(row: Char = 'A'): MutableList<Seat>
}