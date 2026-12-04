package suda.com.herramientasmatutino.model

import java.time.Instant

enum class OrderStatus {
    PENDIENTE,
    ENVIADO,
    RECIBIDO
}

data class OrderItem(
    val productName: String,
    val quantity: Int
)

data class OrderProductRequest(
    val productName: String,
    val quantity: Int
)

data class CreateOrderRequest(
    val customerName: String,
    val products: List<OrderProductRequest>
)

data class ReceiveOrderRequest(
    val verificationCode: String
)

data class Order(
    var id: Long? = null,
    val customerName: String,
    val products: List<OrderItem>,
    var status: OrderStatus = OrderStatus.PENDIENTE,
    val verificationCode: String,
    var createdAt: Instant? = null
)
