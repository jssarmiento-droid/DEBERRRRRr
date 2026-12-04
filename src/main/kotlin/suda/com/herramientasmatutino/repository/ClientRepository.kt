package suda.com.herramientasmatutino.repository

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.jdbc.support.KeyHolder
import org.springframework.stereotype.Repository
import suda.com.herramientasmatutino.model.Client

@Repository
class ClientRepository(
    @Qualifier("clientJdbcTemplate") private val jdbcTemplate: JdbcTemplate
) {

    fun save(client: Client): Client {
        val keyHolder: KeyHolder = GeneratedKeyHolder()
        jdbcTemplate.update({ connection ->
            connection.prepareStatement(INSERT_SQL, arrayOf("id")).apply {
                setString(1, client.name)
            }
        }, keyHolder)
        client.id = keyHolder.key?.toLong()
        return client
    }

    fun existsByName(name: String): Boolean =
        jdbcTemplate.queryForObject(
            "SELECT EXISTS(SELECT 1 FROM cliente WHERE LOWER(nombre) = LOWER(?))",
            Boolean::class.java,
            name
        ) ?: false

    private companion object {
        const val INSERT_SQL = "INSERT INTO cliente (nombre) VALUES (?)"
    }
}
