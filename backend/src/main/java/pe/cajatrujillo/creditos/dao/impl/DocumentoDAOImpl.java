package pe.cajatrujillo.creditos.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.cajatrujillo.creditos.dao.DocumentoDAO;
import pe.cajatrujillo.creditos.model.Documento;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Implementación DAO de "documento" con JdbcTemplate. */
@Repository
public class DocumentoDAOImpl implements DocumentoDAO {

    private static final String SELECT_BASE =
            "SELECT idDocumento, idSolicitud, tipo, nombreArchivo, fechaCarga FROM documento";

    private static final RowMapper<Documento> MAPPER = (rs, n) -> {
        Documento d = new Documento();
        d.setIdDocumento(rs.getInt("idDocumento"));
        d.setIdSolicitud(rs.getInt("idSolicitud"));
        d.setTipo(rs.getString("tipo"));
        d.setNombreArchivo(rs.getString("nombreArchivo"));
        d.setFechaCarga(rs.getDate("fechaCarga").toLocalDate());
        return d;
    };

    private final JdbcTemplate jdbc;

    public DocumentoDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public int insertar(Documento d) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO documento (idSolicitud, tipo, nombreArchivo, fechaCarga) VALUES (?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, d.getIdSolicitud());
            ps.setString(2, d.getTipo());
            ps.setString(3, d.getNombreArchivo());
            ps.setDate(4, Date.valueOf(d.getFechaCarga()));
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).intValue();
    }

    @Override
    public Optional<Documento> buscarPorId(int idDocumento) {
        return jdbc.query(SELECT_BASE + " WHERE idDocumento = ?", MAPPER, idDocumento).stream().findFirst();
    }

    @Override
    public List<Documento> listarPorSolicitud(int idSolicitud) {
        return jdbc.query(SELECT_BASE + " WHERE idSolicitud = ? ORDER BY idDocumento", MAPPER, idSolicitud);
    }
}
