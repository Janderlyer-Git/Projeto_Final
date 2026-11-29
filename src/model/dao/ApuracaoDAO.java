package model.dao;

import conection.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ApuracaoDAO {
    private Connection conexao;

    public ApuracaoDAO() {
        this.conexao = new Conexao().getConexao();
    }

    // 1. Lista todas as zonas cadastradas nos eleitores (para o JComboBox)
    public List<String> listarZonas() {
        List<String> zonas = new ArrayList<>();
        zonas.add("Todas");
        String sql = "SELECT DISTINCT zona FROM Eleitor WHERE zona IS NOT NULL AND zona <> '' ORDER BY zona";
        try {
            PreparedStatement ps = conexao.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                zonas.add(rs.getString("zona"));
            }
        } catch (Exception e) {
            System.out.println("Erro ao listar zonas: " + e.getMessage());
        }
        return zonas;
    }

    // 2. Ranking de candidatos por cargo e zona: {Nome, Numero, Sigla, TotalVotos}
    public List<Object[]> apurarCandidatos(int idCargo, String zona) {
        List<Object[]> lista = new ArrayList<>();
        boolean filtrarZona = zona != null && !zona.equalsIgnoreCase("Todas");

        String sql = "SELECT c.nome, c.numero, p.sigla, COUNT(v.id) AS totalVotos "
                   + "FROM Candidato c "
                   + "INNER JOIN Partido p ON c.idPartido = p.id "
                   + "LEFT JOIN Voto v ON v.idCandidato = c.id AND v.tipoVoto = 'VALIDO' "
                   + (filtrarZona ? "AND v.zona = ? " : "")
                   + "WHERE c.idCargo = ? "
                   + "GROUP BY c.id, c.nome, c.numero, p.sigla "
                   + "ORDER BY totalVotos DESC, c.nome ASC";
        try {
            PreparedStatement ps = conexao.prepareStatement(sql);
            if (filtrarZona) {
                ps.setString(1, zona);
                ps.setInt(2, idCargo);
            } else {
                ps.setInt(1, idCargo);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("nome"),
                    rs.getInt("numero"),
                    rs.getString("sigla"),
                    rs.getInt("totalVotos")
                });
            }
        } catch (Exception e) {
            System.out.println("Erro ao apurar candidatos: " + e.getMessage());
        }
        return lista;
    }

    // 3. Totais por cargo e zona: [0]=VALIDOS, [1]=BRANCOS, [2]=NULOS
    public int[] contarTotais(int idCargo, String zona) {
        int[] totais = {0, 0, 0};
        boolean filtrarZona = zona != null && !zona.equalsIgnoreCase("Todas");

        String sql = "SELECT tipoVoto, COUNT(*) AS qtd FROM Voto "
                   + "WHERE idCargo = ? "
                   + (filtrarZona ? "AND zona = ? " : "")
                   + "GROUP BY tipoVoto";
        try {
            PreparedStatement ps = conexao.prepareStatement(sql);
            ps.setInt(1, idCargo);
            if (filtrarZona) {
                ps.setString(2, zona);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipoVoto");
                int qtd = rs.getInt("qtd");
                if ("VALIDO".equals(tipo)) totais[0] = qtd;
                else if ("BRANCO".equals(tipo)) totais[1] = qtd;
                else if ("NULO".equals(tipo)) totais[2] = qtd;
            }
        } catch (Exception e) {
            System.out.println("Erro ao contar totais: " + e.getMessage());
        }
        return totais;
    }
}