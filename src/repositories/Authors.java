package repositories;

import configuration.DBConnection;
import utilities.Author;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Authors {
    //Вывод всех авторов
    private String sqlGetAuthors = "select * from authors";
    public void getAllAuthors() throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetAuthors)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("ID\tFIO\t\t\tBIRTH\t\tCREATED");
            while (rs.next()) {
                System.out.println(rs.getInt("author_id")+
                        "\t"+rs.getString("full_name")+
                        "\t"+rs.getDate("birth_date")+
                        "\t"+rs.getDate("created_at")
                );
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //Проверка - существует ли автор
    private String sqlIsAuthors = "SELECT author_id,full_name,birth_date " +
            "FROM authors " +
            "WHERE full_name=? " +
            "AND birth_date=?";
    public Integer isAuthor(Author author) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlIsAuthors)) {
            ps.setString(1, author.getFullName());
            ps.setObject(2, author.getDate());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Автор "+author.getFullName()+" найден в базе");
                return rs.getInt(1);
            }
            else {
                System.out.println("Автор "+author.getFullName()+" в базе отсутствует");
                return 0;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //добавление автора
    private String sqlAddAuthor = "INSERT INTO authors (full_name,birth_date) VALUES (?,?)";
    public void addAuthor(Author author) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlAddAuthor)) {
            ps.setString(1, author.getFullName());
            ps.setObject(2, author.getDate());
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("В таблицу authors добавлен автор: " + author.getFullName() + " с датой рождения: " + author.getDate());
            }
            else {
                System.out.println("!!!При добавлении автора "+author.getFullName()+" в таблицу authors что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }


}
