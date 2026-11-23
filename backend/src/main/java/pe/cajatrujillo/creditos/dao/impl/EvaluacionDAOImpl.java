package pe.cajatrujillo.creditos.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.cajatrujillo.creditos.dao.EvaluacionDAO;
import pe.cajatrujillo.creditos.model.Evaluacion;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Objects;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Implementación DAO de "evaluacion" con JdbcTemplate. */
@Repository
public class EvaluacionDAOImpl implements EvaluacionDAO {

    private static final RowMapper<Evaluacion> MAPPER = (rs, n) -> {
        Evaluacion e = new Evaluacion();
        e.setIdEvaluacion(rs.getInt("idEvaluacion"));
        e.setIdSolicitud(rs.getInt("idSolicitud"));
        e.setIdAnalista(rs.getInt("idAnalista"));
        int idAprobador = rs.getInt("idAprobador");
        e.setIdAprobador(rs.wasNull() ? null : idAprobador);
        e.setFechaEvaluacion(rs.getDate("fechaEvaluacion").toLocalDate());
        e.setCapacidadPago(rs.getBigDecimal("capacidadPago"));
        e.setResultado(rs.getString("resultado"));
        e.setObservaciones(rs.getString("observaciones"));
        e.setAnalistaNombre(rs.getString("analistaNombre"));
        e.setAprobadorNombre(rs.getString("aprobadorNombre"));
        return e;
    };

    private final JdbcTemplate jdbc;

    public EvaluacionDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public int insertar(Evaluacion e) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO evaluacion (idSolicitud, idAnalista, idAprobador, fechaEvaluacion, capacidadPago, resultado, observaciones)
                    VALUES (?,?,NULL,?,?,NULL,?)""", Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, e.getIdSolicitud());
            ps.setInt(2, e.getIdAnalista());
            ps.setDate(3, Date.valueOf(e.getFechaEvaluacion()));
            ps.setBigDecimal(4, e.getCapacidadPago());
            ps.setString(5, e.getObservaciones());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).intValue();
    }

    @Override
    public void actualizar(Evaluacion e) {
        jdbc.update("""
                UPDATE evaluacion SET idAnalista = ?, fechaEvaluacion = ?, capacidadPago = ?, observaciones = ?
                WHERE idEvaluacion = ?""",
                e.getIdAnalista(), Date.valueOf(e.getFechaEvaluacion()), e.getCapacidadPago(), e.getObservaciones(),
                e.getIdEvaluacion());
    }

    @Override
    public Optional<Evaluacion> buscarPorSolicitud(int idSolicitud) {
        return jdbc.query("""
                SELECT e.*, CONCAT(a.nombres, ' ', a.apellidos) AS analistaNombre,
                       CONCAT(p.nombres, ' ', p.apellidos) AS aprobadorNombre
                FROM evaluacion e
                INNER JOIN usuario a ON a.idUsuario = e.idAnalista
                LEFT JOIN usuario p ON p.idUsuario = e.idAprobador
                WHERE e.idSolicitud = ?
                ORDER BY e.idEvaluacion DESC LIMIT 1""", MAPPER, idSolicitud).stream().findFirst();
    }

    @Override
    public void registrarResultado(int idEvaluacion, int idAprobador, String resultado) {
        jdbc.update("UPDATE evaluacion SET idAprobador = ?, resultado = ? WHERE idEvaluacion = ?",
                idAprobador, resultado, idEvaluacion);
    }
}
