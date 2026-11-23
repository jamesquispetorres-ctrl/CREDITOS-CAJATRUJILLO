package pe.cajatrujillo.creditos.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.cajatrujillo.creditos.dao.ClienteDAO;
import pe.cajatrujillo.creditos.model.Cliente;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** CAPA DE ACCESO A DATOS – Implementación DAO de "cliente" con JdbcTemplate (SQL explícito). */
@Repository
public class ClienteDAOImpl implements ClienteDAO {

    private static final String SELECT_BASE =
            "SELECT idCliente, tipoDocumento, numeroDocumento, nombres, apellidos, telefono, correo FROM cliente";

    private static final RowMapper<Cliente> MAPPER = (rs, n) -> {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("idCliente"));
        c.setTipoDocumento(rs.getString("tipoDocumento"));
        c.setNumeroDocumento(rs.getString("numeroDocumento"));
        c.setNombres(rs.getString("nombres"));
        c.setApellidos(rs.getString("apellidos"));
        c.setTelefono(rs.getString("telefono"));
        c.setCorreo(rs.getString("correo"));
        return c;
    };

    private final JdbcTemplate jdbc;

    public ClienteDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public int insertar(Cliente c) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO cliente (tipoDocumento, numeroDocumento, nombres, apellidos, telefono, correo) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, c.getTipoDocumento());
            ps.setString(2, c.getNumeroDocumento());
            ps.setString(3, c.getNombres());
            ps.setString(4, c.getApellidos());
            ps.setString(5, c.getTelefono());
            ps.setString(6, c.getCorreo());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).intValue();
    }

    @Override
    public Optional<Cliente> buscarPorId(int idCliente) {
        return jdbc.query(SELECT_BASE + " WHERE idCliente = ?", MAPPER, idCliente).stream().findFirst();
    }

    @Override
    public Optional<Cliente> buscarPorDocumento(String numeroDocumento) {
        return jdbc.query(SELECT_BASE + " WHERE numeroDocumento = ?", MAPPER, numeroDocumento).stream().findFirst();
    }

    @Override
    public List<Cliente> buscarPorNombre(String texto) {
        String patron = "%" + texto.trim() + "%";
        return jdbc.query(SELECT_BASE + " WHERE CONCAT(nombres, ' ', apellidos) LIKE ? ORDER BY apellidos, nombres",
                MAPPER, patron);
    }

    @Override
    public List<Cliente> listar() {
        return jdbc.query(SELECT_BASE + " ORDER BY apellidos, nombres", MAPPER);
    }

    @Override
    public boolean existeDocumento(String numeroDocumento) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM cliente WHERE numeroDocumento = ?", Integer.class, numeroDocumento);
        return total != null && total > 0;
    }
}
