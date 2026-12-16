package com.example.smartfit.DAO;

import com.example.smartfit.model.Membresia;
import com.example.smartfit.model.PlanBlack;
import com.example.smartfit.model.PlanSmart;
import com.example.smartfit.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class MembresiaMySQLDAO implements MembresiaDAO {

    @Override
    public boolean insertar(Membresia m) throws SQLException {
        String sqlMembresia = "INSERT INTO MEMBRESIA (CODIGO_MEMBRESIA, TIPO_PLAN, ESTADO, RUT_SOCIO) VALUES (?,?,?,?)";
        String sqlBlack = "INSERT INTO PLAN_BLACK (CODIGO_MEMBRESIA, INVITADOS_MES, ACCESO_MASAJE) VALUES (?,?,?)";
        String sqlSmart = "INSERT INTO PLAN_SMART (CODIGO_MEMBRESIA, SEDE_UNICA, MATRICULA_ANUAL) VALUES (?,?,?)";

        try (Connection conn = ConexionBD.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmtMembresia = conn.prepareStatement(sqlMembresia)) {
                stmtMembresia.setString(1, m.getCodigo());
                stmtMembresia.setString(2, m.getTipoPlan());
                stmtMembresia.setString(3, m.getEstado());
                stmtMembresia.setString(4, m.getSocio().getRut());
                stmtMembresia.executeUpdate();

                int filasPlan;
                if (m instanceof PlanBlack pb) {
                    try (PreparedStatement stmtBlack = conn.prepareStatement(sqlBlack)) {
                        stmtBlack.setString(1, pb.getCodigo());
                        stmtBlack.setInt(2, pb.getInvitadoMes());
                        stmtBlack.setInt(3, pb.isAccesoMasaje() ? 1 : 0);
                        filasPlan = stmtBlack.executeUpdate();
                    }
                } else if (m instanceof PlanSmart ps) {
                    try (PreparedStatement stmtSmart = conn.prepareStatement(sqlSmart)) {
                        stmtSmart.setString(1, ps.getCodigo());
                        stmtSmart.setString(2, ps.getSedeUnica());
                        stmtSmart.setDouble(3, ps.getMatriculaAnual());
                        filasPlan = stmtSmart.executeUpdate();
                    }
                } else {
                    throw new SQLException("Tipo de membresia no soportado.");
                }

                conn.commit();
                return filasPlan > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean actualizar(Membresia m) throws SQLException {
        String sqlMembresia = "UPDATE MEMBRESIA SET ESTADO = ?, RUT_SOCIO = ? WHERE CODIGO_MEMBRESIA = ?";
        String sqlBlack = "UPDATE PLAN_BLACK SET INVITADOS_MES = ?, ACCESO_MASAJE = ? WHERE CODIGO_MEMBRESIA = ?";
        String sqlSmart = "UPDATE PLAN_SMART SET SEDE_UNICA = ?, MATRICULA_ANUAL = ? WHERE CODIGO_MEMBRESIA = ?";

        try (Connection conn = ConexionBD.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmtMembresia = conn.prepareStatement(sqlMembresia)) {
                stmtMembresia.setString(1, m.getEstado());
                stmtMembresia.setString(2, m.getSocio().getRut());
                stmtMembresia.setString(3, m.getCodigo());
                stmtMembresia.executeUpdate();

                int filasPlan;
                if (m instanceof PlanBlack pb) {
                    try (PreparedStatement stmtBlack = conn.prepareStatement(sqlBlack)) {
                        stmtBlack.setInt(1, pb.getInvitadoMes());
                        stmtBlack.setInt(2, pb.isAccesoMasaje() ? 1 : 0);
                        stmtBlack.setString(3, pb.getCodigo());
                        filasPlan = stmtBlack.executeUpdate();
                    }
                } else if (m instanceof PlanSmart ps) {
                    try (PreparedStatement stmtSmart = conn.prepareStatement(sqlSmart)) {
                        stmtSmart.setString(1, ps.getSedeUnica());
                        stmtSmart.setDouble(2, ps.getMatriculaAnual());
                        stmtSmart.setString(3, ps.getCodigo());
                        filasPlan = stmtSmart.executeUpdate();
                    }
                } else {
                    throw new SQLException("Tipo de membresia no soportado.");
                }

                conn.commit();
                return filasPlan > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<Membresia> ListarTodas() throws SQLException {
        List<Membresia> lista = new ArrayList<>();
        String sql = "SELECT m.CODIGO_MEMBRESIA, m.TIPO_PLAN, m.ESTADO, m.RUT_SOCIO, " +
                "s.NOMBRE_COMPLETO, s.TELEFONO, " +
                "pb.INVITADOS_MES, pb.ACCESO_MASAJE, " +
                "ps.SEDE_UNICA, ps.MATRICULA_ANUAL " +
                "FROM MEMBRESIA m " +
                "INNER JOIN SOCIO s ON m.RUT_SOCIO = s.RUT_SOCIO " +
                "LEFT JOIN PLAN_BLACK pb ON m.CODIGO_MEMBRESIA = pb.CODIGO_MEMBRESIA " +
                "LEFT JOIN PLAN_SMART ps ON m.CODIGO_MEMBRESIA = ps.CODIGO_MEMBRESIA";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Socio socio = new Socio(
                        rs.getString("RUT_SOCIO"),
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("TELEFONO")
                );
                String codigo = rs.getString("CODIGO_MEMBRESIA");
                String tipo = rs.getString("TIPO_PLAN");
                String estado = rs.getString("ESTADO");

                if ("BLACK".equals(tipo)) {
                    lista.add(new PlanBlack(
                            codigo, estado, socio,
                            rs.getInt("INVITADOS_MES"),
                            rs.getInt("ACCESO_MASAJE") == 1
                    ));
                } else {
                    lista.add(new PlanSmart(
                            codigo, estado, socio,
                            rs.getString("SEDE_UNICA"),
                            rs.getDouble("MATRICULA_ANUAL")
                    ));
                }
            }
        }
        return lista;
    }

    @Override
    public List<Socio> ListarSocios() throws SQLException {
        List<Socio> socios = new ArrayList<>();
        String sql = "SELECT RUT_SOCIO, NOMBRE_COMPLETO, TELEFONO FROM SOCIO";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                socios.add(new Socio(
                        rs.getString("RUT_SOCIO"),
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("TELEFONO")
                ));
            }
        }
        return socios;
    }

    @Override
    public void guardarSocioSiNoExiste(Socio s) throws SQLException {
        String sqlCheck = "SELECT COUNT(*) FROM SOCIO WHERE RUT_SOCIO = ?";
        String sqlInsert = "INSERT INTO SOCIO (RUT_SOCIO, NOMBRE_COMPLETO, TELEFONO) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmtCheck = conn.prepareStatement(sqlCheck)) {
            stmtCheck.setString(1, s.getRut());
            try (ResultSet rs = stmtCheck.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement stmtIns = conn.prepareStatement(sqlInsert)) {
                        stmtIns.setString(1, s.getRut());
                        stmtIns.setString(2, s.getNombreCompleto());
                        stmtIns.setString(3, s.getTelefono());
                        stmtIns.executeUpdate();
                    }
                }
            }
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sqlDelBlack = "DELETE FROM PLAN_BLACK WHERE CODIGO_MEMBRESIA = ?";
        String sqlDelSmart = "DELETE FROM PLAN_SMART WHERE CODIGO_MEMBRESIA = ?";
        String sqlDelMembresia = "DELETE FROM MEMBRESIA WHERE CODIGO_MEMBRESIA = ?";

        try (Connection conn = ConexionBD.conectar()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmtBlack = conn.prepareStatement(sqlDelBlack)) {
                    stmtBlack.setString(1, codigo);
                    stmtBlack.executeUpdate();
                }
                try (PreparedStatement stmtSmart = conn.prepareStatement(sqlDelSmart)) {
                    stmtSmart.setString(1, codigo);
                    stmtSmart.executeUpdate();
                }

                int filasAfectadas;
                try (PreparedStatement stmtMembresia = conn.prepareStatement(sqlDelMembresia)) {
                    stmtMembresia.setString(1, codigo);
                    filasAfectadas = stmtMembresia.executeUpdate();
                }

                conn.commit();
                return filasAfectadas > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
