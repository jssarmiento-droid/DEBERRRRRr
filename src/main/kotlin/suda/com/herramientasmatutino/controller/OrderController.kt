package suda.com.herramientasmatutino.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import suda.com.herramientasmatutino.model.CreateOrderRequest
import suda.com.herramientasmatutino.model.Order
import suda.com.herramientasmatutino.model.ReceiveOrderRequest
import suda.com.herramientasmatutino.service.OrderService

@RestController
@RequestMapping("/orders")
class OrderController(
    private val orderService: OrderService
) {

    @GetMapping
    fun listar(): List<Order> = orderService.listar()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(@RequestBody request: CreateOrderRequest): Order = orderService.crear(request)

    @PatchMapping("/{id}/send")
    fun enviar(@PathVariable id: Long): Order = orderService.enviar(id)

    @PatchMapping("/{id}/receive")
    fun recibir(
        @PathVariable id: Long,
        @RequestBody request: ReceiveOrderRequest
    ): Order = orderService.recibir(id, request)
}
