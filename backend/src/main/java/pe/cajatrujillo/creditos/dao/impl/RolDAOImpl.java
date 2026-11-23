package pe.cajatrujillo.creditos.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pe.cajatrujillo.creditos.dao.RolDAO;
import pe.cajatrujillo.creditos.model.Rol;

import java.util.List;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Implementación DAO de "rol" con JdbcTemplate. */
@Repository
public class RolDAOImpl implements RolDAO {

    private final JdbcTemplate jdbc;
    private static final RowMapper<Rol> MAPPER = (rs, n) -> new Rol(rs.getInt("idRol"), rs.getString("nombre"));

    public RolDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public List<Rol> listar() {
        return jdbc.query("SELECT idRol, nombre FROM rol ORDER BY idRol", MAPPER);
    }

    @Override
    public Optional<Rol> buscarPorId(int idRol) {
        return jdbc.query("SELECT idRol, nombre FROM rol WHERE idRol = ?", MAPPER, idRol).stream().findFirst();
    }
}
