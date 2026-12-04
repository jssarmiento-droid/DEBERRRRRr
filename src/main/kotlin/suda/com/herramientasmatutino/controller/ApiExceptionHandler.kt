package suda.com.herramientasmatutino.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import suda.com.herramientasmatutino.service.BusinessRuleException

data class ApiError(
    val status: Int,
    val message: String
)

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(NoSuchElementException::class)
    fun notFound(exception: NoSuchElementException): ResponseEntity<ApiError> =
        response(HttpStatus.NOT_FOUND, exception.message ?: "Recurso no encontrado")

    @ExceptionHandler(IllegalArgumentException::class)
    fun badRequest(exception: IllegalArgumentException): ResponseEntity<ApiError> =
        response(HttpStatus.BAD_REQUEST, exception.message ?: "Solicitud inválida")

    @ExceptionHandler(BusinessRuleException::class)
    fun conflict(exception: BusinessRuleException): ResponseEntity<ApiError> =
        response(HttpStatus.CONFLICT, exception.message ?: "La operación no está permitida")

    @ExceptionHandler(IllegalStateException::class)
    fun invalidState(exception: IllegalStateException): ResponseEntity<ApiError> =
        response(HttpStatus.CONFLICT, exception.message ?: "La operación no está permitida")

    private fun response(status: HttpStatus, message: String): ResponseEntity<ApiError> =
        ResponseEntity.status(status).body(ApiError(status.value(), message))
}
