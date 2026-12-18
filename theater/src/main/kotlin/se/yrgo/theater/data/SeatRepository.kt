package se.yrgo.theater.data

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional
import se.yrgo.theater.domain.Seat
import java.util.Optional

interface SeatRepository : JpaRepository<Seat, Long> {

    fun findByRowAndNum(row: Char, num: Int): Seat?

    fun findAllByRow(row: Char = 'A'): MutableList<Seat>

    @Transactional
    fun deleteByRowAndNum(row: Char, num: Int): Int

    fun findSeatByRowAndNum(row: Char, num: Int): MutableList<Seat>
}