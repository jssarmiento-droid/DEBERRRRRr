package suda.com.herramientasmatutino.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import suda.com.herramientasmatutino.model.Product
import java.util.Optional

@Repository
interface ProductRepository: JpaRepository<Product, Int>{

    fun findByNameIgnoreCase(name: String): Optional<Product>

    @Modifying
    @Query("""
        UPDATE Product p
        SET p.stock = p.stock - :quantity
        WHERE LOWER(p.name) = LOWER(:name)
          AND p.stock >= :quantity
    """)
    fun decreaseStock(
        @Param("name") name: String,
        @Param("quantity") quantity: Int
    ): Int
}
