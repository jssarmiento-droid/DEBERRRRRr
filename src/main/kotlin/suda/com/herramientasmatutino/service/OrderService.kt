package suda.com.herramientasmatutino.service

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import suda.com.herramientasmatutino.model.CreateOrderRequest
import suda.com.herramientasmatutino.model.Order
import suda.com.herramientasmatutino.model.OrderStatus
import suda.com.herramientasmatutino.model.ReceiveOrderRequest
import suda.com.herramientasmatutino.repository.OrderRepository
import java.security.SecureRandom

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val productService: ProductService,
    private val clientService: ClientService
) {

    @Transactional
    fun crear(request: CreateOrderRequest): Order {
        val customerName = request.customerName.trim()
        require(customerName.isNotBlank()) { "El nombre del cliente es obligatorio" }

        if (!clientService.existe(customerName)) {
            throw NoSuchElementException("No existe el cliente '$customerName'")
        }

        if (orderRepository.hasPendingForCustomer(customerName)) {
            throw BusinessRuleException("El cliente ya tiene un pedido pendiente")
        }

        val reservedProducts = productService.reservarStock(request.products)
        val order = Order(
            customerName = customerName,
            products = reservedProducts,
            verificationCode = generateVerificationCode()
        )

        return try {
            orderRepository.save(order)
        } catch (_: DataIntegrityViolationException) {
            throw BusinessRuleException("El cliente ya tiene un pedido pendiente")
        }
    }

    fun listar(): List<Order> = orderRepository.findAll()

    @Transactional
    fun enviar(id: Long): Order {
        val order = findOrder(id)
        if (order.status != OrderStatus.PENDIENTE) {
            throw BusinessRuleException("El pedido debe estar pendiente para marcarlo como enviado")
        }

        orderRepository.updateStatus(id, OrderStatus.ENVIADO)
        order.status = OrderStatus.ENVIADO
        return order
    }

    @Transactional
    fun recibir(id: Long, request: ReceiveOrderRequest): Order {
        val order = findOrder(id)
        if (order.status != OrderStatus.ENVIADO) {
            throw BusinessRuleException("El pedido debe estar enviado antes de recibirlo")
        }

        if (request.verificationCode.trim() != order.verificationCode) {
            throw BusinessRuleException("El código de verificación no es válido")
        }

        orderRepository.updateStatus(id, OrderStatus.RECIBIDO)
        order.status = OrderStatus.RECIBIDO
        return order
    }

    private fun findOrder(id: Long): Order =
        orderRepository.findById(id)
            ?: throw NoSuchElementException("No existe el pedido con id $id")

    private fun generateVerificationCode(): String =
        "%06d".format(SecureRandom().nextInt(1_000_000))
}
