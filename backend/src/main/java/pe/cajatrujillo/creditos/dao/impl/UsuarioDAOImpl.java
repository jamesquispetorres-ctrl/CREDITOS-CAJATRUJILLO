package pe.cajatrujillo.creditos.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.cajatrujillo.creditos.dao.UsuarioDAO;
import pe.cajatrujillo.creditos.model.Usuario;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Implementación DAO de "usuario" con JdbcTemplate. */
@Repository
public class UsuarioDAOImpl implements UsuarioDAO {

    private static final String SELECT_BASE = """
            SELECT u.idUsuario, u.idRol, r.nombre AS nombreRol, u.nombreUsuario, u.contrasena,
                   u.nombres, u.apellidos, u.estado
            FROM usuario u INNER JOIN rol r ON r.idRol = u.idRol
            """;

    private static final RowMapper<Usuario> MAPPER = (rs, n) -> {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("idUsuario"));
        u.setIdRol(rs.getInt("idRol"));
        u.setNombreRol(rs.getString("nombreRol"));
        u.setNombreUsuario(rs.getString("nombreUsuario"));
        u.setContrasena(rs.getString("contrasena"));
        u.setNombres(rs.getString("nombres"));
        u.setApellidos(rs.getString("apellidos"));
        u.setEstado(rs.getString("estado"));
        return u;
    };

    private final JdbcTemplate jdbc;

    public UsuarioDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public List<Usuario> listar() {
        return jdbc.query(SELECT_BASE + " ORDER BY u.idUsuario", MAPPER);
    }

    @Override
    public Optional<Usuario> buscarPorId(int idUsuario) {
        return jdbc.query(SELECT_BASE + " WHERE u.idUsuario = ?", MAPPER, idUsuario).stream().findFirst();
    }

    @Override
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        return jdbc.query(SELECT_BASE + " WHERE u.nombreUsuario = ?", MAPPER, nombreUsuario).stream().findFirst();
    }

    @Override
    public boolean existeNombreUsuario(String nombreUsuario) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM usuario WHERE nombreUsuario = ?", Integer.class, nombreUsuario);
        return total != null && total > 0;
    }

    @Override
    public int insertar(Usuario u) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO usuario (idRol, nombreUsuario, contrasena, nombres, apellidos, estado) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, u.getIdRol());
            ps.setString(2, u.getNombreUsuario());
            ps.setString(3, u.getContrasena());
            ps.setString(4, u.getNombres());
            ps.setString(5, u.getApellidos());
            ps.setString(6, u.getEstado());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).intValue();
    }

    @Override
    public void actualizar(Usuario u) {
        jdbc.update("UPDATE usuario SET idRol = ?, nombres = ?, apellidos = ?, estado = ? WHERE idUsuario = ?",
                u.getIdRol(), u.getNombres(), u.getApellidos(), u.getEstado(), u.getIdUsuario());
    }

    @Override
    public void actualizarContrasena(int idUsuario, String contrasenaCifrada) {
        jdbc.update("UPDATE usuario SET contrasena = ? WHERE idUsuario = ?", contrasenaCifrada, idUsuario);
    }

    @Override
    public void actualizarEstado(int idUsuario, String estado) {
        jdbc.update("UPDATE usuario SET estado = ? WHERE idUsuario = ?", estado, idUsuario);
    }
}
