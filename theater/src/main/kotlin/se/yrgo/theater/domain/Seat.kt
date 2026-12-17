package se.yrgo.theater.domain

import jakarta.persistence.Entity
import jakarta.persistence.Column
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "seats")
class Seat(
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @field:Column(name = "seat_row")
    var row: Char = 'A',
    var num: Int = 0,
    var price: Double = 0.0,
    var description: String = ""
) {


}