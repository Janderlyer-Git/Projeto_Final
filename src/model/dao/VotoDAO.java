package model.dao;

import model.bean.*;
import conection.Conexao;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class VotoDAO {
    private Connection conexao;

    public VotoDAO() {
        this.conexao = new Conexao().getConexao();
    }

    // Inserir voto (VALIDO, BRANCO ou NULO) no MySQL
    public void inserir(Voto v) {
        try {
            String sql = "INSERT INTO Voto (idCandidato, idCargo, tipoVoto, dataHora) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conexao.prepareStatement(sql);

            if (v.getCandidato() != null) {
                ps.setInt(1, v.getCandidato().getId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            ps.setInt(2, v.getCargo().getId());
            ps.setString(3, v.getTipoVoto());
            ps.setTimestamp(4, Timestamp.valueOf(v.getDataHora()));

            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Erro na insercao do voto: " + e);
        }
    }

    // Consultar todos os votos (usando LEFT JOIN para não perder votos BRANCOS/NULOS)
    public ArrayList<Voto> consultarTodos() {
        ArrayList<Voto> votos = new ArrayList<>();

        try {
            String sql = "SELECT v.id, v.tipoVoto, v.dataHora, " +
                         "cg.id AS idCargo, cg.nome AS nomeCargo, cg.quantidadeDigitos, cg.descricao, " +
                         "c.id AS idCandidato, c.nome AS nomeCandidato, c.cpf AS cpfCandidato, c.numero AS numeroCandidato, c.foto, " +
                         "p.id AS idPartido, p.numeroPartido, p.sigla, p.nomePartido " +
                         "FROM Voto v " +
                         "INNER JOIN Cargo cg ON v.idCargo = cg.id " +
                         "LEFT JOIN Candidato c ON v.idCandidato = c.id " +
                         "LEFT JOIN Partido p ON c.idPartido = p.id";

            PreparedStatement ps = conexao.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Cargo cargo = new Cargo(
                    rs.getInt("idCargo"),
                    rs.getString("nomeCargo"),
                    rs.getInt("quantidadeDigitos"),
                    rs.getString("descricao")
                );

                Candidato candidato = null;
                if (rs.getObject("idCandidato") != null) {
                    Partido partido = new Partido(
                        rs.getInt("idPartido"),
                        rs.getString("numeroPartido"),
                        rs.getString("sigla"),
                        rs.getString("nomePartido")
                    );

                    candidato = new Candidato(
                        rs.getInt("idCandidato"),
                        rs.getString("nomeCandidato"),
                        rs.getString("cpfCandidato"),
                        rs.getInt("numeroCandidato"),
                        partido, cargo, rs.getBytes("foto")
                    );
                }

                Voto v = new Voto(
                    rs.getInt("id"),
                    cargo,
                    candidato,
                    rs.getString("tipoVoto"),
                    rs.getTimestamp("dataHora").toLocalDateTime()
                );

                votos.add(v);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro na consulta de votos: " + e.getMessage());
        }

        return votos;
    }
}
