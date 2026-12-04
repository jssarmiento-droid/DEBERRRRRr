
package suda.com.herramientasmatutino.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import suda.com.herramientasmatutino.model.OrderItem
import suda.com.herramientasmatutino.model.OrderProductRequest
import suda.com.herramientasmatutino.model.Product
import suda.com.herramientasmatutino.repository.ProductRepository

@Service
class ProductService(
    private val productRepository: ProductRepository
) {

    fun listar(): List<Product> {
        return productRepository.findAll()
    }

    fun crear(product: Product): Product {
        require(product.name.isNotBlank()) { "El nombre del producto es obligatorio" }
        require(product.stock >= 0) { "El stock no puede ser negativo" }
        product.name = product.name.trim()
        product.id = null
        return productRepository.save(product)
    }

    fun actualizar(id: Int, product: Product): Product {
        val productoExistente = productRepository.findById(id)
            .orElseThrow {
                NoSuchElementException("No existe un producto con id $id")
            }

        require(product.name.isNotBlank()) { "El nombre del producto es obligatorio" }
        require(product.stock >= 0) { "El stock no puede ser negativo" }

        productoExistente.name = product.name.trim()
        productoExistente.description = product.description
        productoExistente.stock = product.stock

        return productRepository.save(productoExistente)
    }

    fun eliminar(id: Int) {
        if (!productRepository.existsById(id)) {
            throw NoSuchElementException("No existe un producto con id $id")
        }

        productRepository.deleteById(id)
    }

    @Transactional
    fun reservarStock(products: List<OrderProductRequest>): List<OrderItem> {
        require(products.isNotEmpty()) { "El pedido debe contener al menos un producto" }

        val groupedProducts = products
            .groupBy { it.productName.trim().lowercase() }
            .map { (_, values) ->
                val first = values.first()
                OrderProductRequest(
                    productName = first.productName.trim(),
                    quantity = values.sumOf { it.quantity }
                )
            }

        return groupedProducts.map { requestedProduct ->
            require(requestedProduct.productName.isNotBlank()) {
                "El nombre del producto es obligatorio"
            }
            require(requestedProduct.quantity > 0) {
                "La cantidad debe ser mayor que cero"
            }

            val product = productRepository.findByNameIgnoreCase(requestedProduct.productName)
                .orElseThrow {
                    NoSuchElementException("No existe el producto '${requestedProduct.productName}'")
                }

            val updatedRows = productRepository.decreaseStock(
                product.name,
                requestedProduct.quantity
            )

            if (updatedRows == 0) {
                throw IllegalStateException(
                    "El producto '${product.name}' no tiene stock suficiente"
                )
            }

            OrderItem(productName = product.name, quantity = requestedProduct.quantity)
        }
    }
}
