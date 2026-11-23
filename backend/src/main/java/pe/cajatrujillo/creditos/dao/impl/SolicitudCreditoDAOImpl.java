package pe.cajatrujillo.creditos.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.cajatrujillo.creditos.dao.SolicitudCreditoDAO;
import pe.cajatrujillo.creditos.dto.FiltroSolicitud;
import pe.cajatrujillo.creditos.dto.ResumenEstadoDTO;
import pe.cajatrujillo.creditos.model.SolicitudCredito;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Implementación DAO de "solicitud_credito" con JdbcTemplate. */
@Repository
public class SolicitudCreditoDAOImpl implements SolicitudCreditoDAO {

    private static final String SELECT_BASE = """
            SELECT s.idSolicitud, s.idCliente, s.idUsuario, s.fechaRegistro, s.tipoCredito, s.monto,
                   s.plazoMeses, s.estado,
                   CONCAT(c.nombres, ' ', c.apellidos) AS clienteNombre, c.numeroDocumento AS clienteDocumento,
                   CONCAT(u.nombres, ' ', u.apellidos) AS usuarioNombre
            FROM solicitud_credito s
            INNER JOIN cliente c ON c.idCliente = s.idCliente
            INNER JOIN usuario u ON u.idUsuario = s.idUsuario
            """;

    private static final RowMapper<SolicitudCredito> MAPPER = (rs, n) -> {
        SolicitudCredito s = new SolicitudCredito();
        s.setIdSolicitud(rs.getInt("idSolicitud"));
        s.setIdCliente(rs.getInt("idCliente"));
        s.setIdUsuario(rs.getInt("idUsuario"));
        s.setFechaRegistro(rs.getDate("fechaRegistro").toLocalDate());
        s.setTipoCredito(rs.getString("tipoCredito"));
        s.setMonto(rs.getBigDecimal("monto"));
        s.setPlazoMeses(rs.getInt("plazoMeses"));
        s.setEstado(rs.getString("estado"));
        s.setClienteNombre(rs.getString("clienteNombre"));
        s.setClienteDocumento(rs.getString("clienteDocumento"));
        s.setUsuarioNombre(rs.getString("usuarioNombre"));
        return s;
    };

    private final JdbcTemplate jdbc;

    public SolicitudCreditoDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public int insertar(SolicitudCredito s) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO solicitud_credito (idCliente, idUsuario, fechaRegistro, tipoCredito, monto, plazoMeses, estado)
                    VALUES (?,?,?,?,?,?,?)""", Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, s.getIdCliente());
            ps.setInt(2, s.getIdUsuario());
            ps.setDate(3, Date.valueOf(s.getFechaRegistro()));
            ps.setString(4, s.getTipoCredito());
            ps.setBigDecimal(5, s.getMonto());
            ps.setInt(6, s.getPlazoMeses());
            ps.setString(7, s.getEstado());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).intValue();
    }

    @Override
    public Optional<SolicitudCredito> buscarPorId(int idSolicitud) {
        return jdbc.query(SELECT_BASE + " WHERE s.idSolicitud = ?", MAPPER, idSolicitud).stream().findFirst();
    }

    @Override
    public List<SolicitudCredito> listar(FiltroSolicitud f) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (f != null) {
            if (f.estado() != null && !f.estado().isBlank()) {
                sql.append(" AND s.estado = ?");
                params.add(f.estado());
            }
            if (f.desde() != null) {
                sql.append(" AND s.fechaRegistro >= ?");
                params.add(Date.valueOf(f.desde()));
            }
            if (f.hasta() != null) {
                sql.append(" AND s.fechaRegistro <= ?");
                params.add(Date.valueOf(f.hasta()));
            }
            if (f.cliente() != null && !f.cliente().isBlank()) {
                sql.append(" AND (c.numeroDocumento LIKE ? OR CONCAT(c.nombres, ' ', c.apellidos) LIKE ?)");
                String patron = "%" + f.cliente().trim() + "%";
                params.add(patron);
                params.add(patron);
            }
        }
        sql.append(" ORDER BY s.fechaRegistro DESC, s.idSolicitud DESC");
        return jdbc.query(sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public List<SolicitudCredito> listarPorCliente(int idCliente) {
        return jdbc.query(SELECT_BASE + " WHERE s.idCliente = ? ORDER BY s.fechaRegistro DESC", MAPPER, idCliente);
    }

    @Override
    public void actualizarEstado(int idSolicitud, String estado) {
        jdbc.update("UPDATE solicitud_credito SET estado = ? WHERE idSolicitud = ?", estado, idSolicitud);
    }

    @Override
    public List<ResumenEstadoDTO> resumenPorEstado(LocalDate desde, LocalDate hasta) {
        StringBuilder sql = new StringBuilder(
                "SELECT estado, COUNT(*) AS cantidad, COALESCE(SUM(monto), 0) AS montoTotal FROM solicitud_credito WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (desde != null) { sql.append(" AND fechaRegistro >= ?"); params.add(Date.valueOf(desde)); }
        if (hasta != null) { sql.append(" AND fechaRegistro <= ?"); params.add(Date.valueOf(hasta)); }
        sql.append(" GROUP BY estado");
        return jdbc.query(sql.toString(),
                (rs, n) -> new ResumenEstadoDTO(rs.getString("estado"), rs.getLong("cantidad"), rs.getBigDecimal("montoTotal")),
                params.toArray());
    }
}
