package suda.com.herramientasmatutino.repository

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.jdbc.support.KeyHolder
import org.springframework.stereotype.Repository
import suda.com.herramientasmatutino.model.Order
import suda.com.herramientasmatutino.model.OrderItem
import suda.com.herramientasmatutino.model.OrderStatus
import tools.jackson.databind.ObjectMapper

@Repository
class OrderRepository(
    @Qualifier("mainJdbcTemplate") private val jdbcTemplate: JdbcTemplate,
    private val objectMapper: ObjectMapper
) {

    fun save(order: Order): Order {
        val keyHolder: KeyHolder = GeneratedKeyHolder()
        jdbcTemplate.update({ connection ->
            connection.prepareStatement(INSERT_SQL, arrayOf("id")).apply {
                setString(1, order.customerName)
                setString(2, order.status.name)
                setString(3, order.verificationCode)
                setString(4, objectMapper.writeValueAsString(order.products))
            }
        }, keyHolder)

        order.id = keyHolder.key?.toLong()
        return order
    }

    fun findById(id: Long): Order? =
        jdbcTemplate.query(SELECT_BASE + " WHERE id = ?", rowMapper, id).firstOrNull()

    fun findAll(): List<Order> =
        jdbcTemplate.query(SELECT_BASE + " ORDER BY id", rowMapper)

    fun hasPendingForCustomer(customerName: String): Boolean =
        jdbcTemplate.queryForObject(
            """
            SELECT EXISTS(
                SELECT 1 FROM pedido
                WHERE LOWER(nombre_cliente) = LOWER(?)
                  AND estado = 'PENDIENTE'
            )
            """.trimIndent(),
            Boolean::class.java,
            customerName
        ) ?: false

    fun updateStatus(id: Long, status: OrderStatus): Int =
        jdbcTemplate.update(
            "UPDATE pedido SET estado = ? WHERE id = ?",
            status.name,
            id
        )

    private val rowMapper = org.springframework.jdbc.core.RowMapper<Order> { resultSet, _ ->
        Order(
            id = resultSet.getLong("id"),
            customerName = resultSet.getString("nombre_cliente"),
            products = objectMapper.readValue(
                resultSet.getString("productos"),
                Array<OrderItem>::class.java
            ).toList(),
            status = OrderStatus.valueOf(resultSet.getString("estado")),
            verificationCode = resultSet.getString("codigo_verificacion"),
            createdAt = resultSet.getTimestamp("creado_en")?.toInstant()
        )
    }

    private companion object {
        const val INSERT_SQL = """
            INSERT INTO pedido
                (nombre_cliente, estado, codigo_verificacion, productos)
            VALUES (?, ?, ?, ?::jsonb)
        """

        const val SELECT_BASE = """
            SELECT id, nombre_cliente, estado, codigo_verificacion, productos, creado_en
            FROM pedido
        """
    }
}
