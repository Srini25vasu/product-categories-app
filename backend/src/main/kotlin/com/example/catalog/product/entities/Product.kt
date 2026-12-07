package com.example.catalog.product.entities

import com.example.catalog.category.entities.Category
import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "product")
class Product(
    @Column(nullable = false, length = 200)
    var name: String,
    @Column(length = 2000)
    var description: String?,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    var category: Category,
    @Embedded
    var price: Price,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}

/**
 * A price as entered ([amount] in [currency]) together with its euro equivalent and the
 * exchange rate that was used, so every conversion stays traceable.
 */
@Embeddable
class Price(
    @Column(name = "price_amount", nullable = false, precision = 19, scale = 4)
    val amount: BigDecimal,
    @Column(name = "price_currency", nullable = false, length = 3)
    val currency: String,
    @Column(name = "price_eur", nullable = false, precision = 19, scale = 2)
    val amountEur: BigDecimal,
    /** Units of [currency] per one euro. */
    @Column(name = "exchange_rate", nullable = false, precision = 19, scale = 8)
    val exchangeRate: BigDecimal,
    @Column(name = "rate_date", nullable = false)
    val rateDate: LocalDate,
)
