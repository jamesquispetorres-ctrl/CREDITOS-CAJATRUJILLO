package pe.cajatrujillo.creditos.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.cajatrujillo.creditos.dao.HistorialEstadoDAO;
import pe.cajatrujillo.creditos.model.HistorialEstado;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

/** CAPA DE ACCESO A DATOS – Implementación DAO de "historial_estado" con JdbcTemplate. */
@Repository
public class HistorialEstadoDAOImpl implements HistorialEstadoDAO {

    private static final RowMapper<HistorialEstado> MAPPER = (rs, n) -> {
        HistorialEstado h = new HistorialEstado();
        h.setIdHistorial(rs.getInt("idHistorial"));
        h.setIdSolicitud(rs.getInt("idSolicitud"));
        h.setEstado(rs.getString("estado"));
        h.setFechaCambio(rs.getTimestamp("fechaCambio").toLocalDateTime());
        h.setComentario(rs.getString("comentario"));
        return h;
    };

    private final JdbcTemplate jdbc;

    public HistorialEstadoDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public int insertar(HistorialEstado h) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO historial_estado (idSolicitud, estado, fechaCambio, comentario) VALUES (?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, h.getIdSolicitud());
            ps.setString(2, h.getEstado());
            ps.setTimestamp(3, Timestamp.valueOf(h.getFechaCambio()));
            ps.setString(4, h.getComentario());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).intValue();
    }

    @Override
    public List<HistorialEstado> listarPorSolicitud(int idSolicitud) {
        return jdbc.query("""
                SELECT idHistorial, idSolicitud, estado, fechaCambio, comentario
                FROM historial_estado WHERE idSolicitud = ? ORDER BY fechaCambio, idHistorial""", MAPPER, idSolicitud);
    }
}
