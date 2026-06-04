package repositories;

import configuration.DBConnection;
import utilities.Author;

import java.sql.*;

public class Books {

    //Вывод всех книг
    private String sqlGetBooks = "select * from books";
    public void getAllBooks() throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetBooks)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("ISBN\t\t\t\tYEAR\tCOUNT\tCREATED\t\tTITLE");
            while (rs.next()) {
                System.out.println(rs.getString("isbn")+
                                "\t"+rs.getInt("year_published")+
                                "\t"+rs.getInt("total_presents")+
                                "\t\t"+rs.getDate("created_at")+
                                "\t"+rs.getString("title")
                );
            }
        } catch (SQLException ex) {

        }
    }

    //Проверка - существует ли книга
    private String sqlIsBook = "SELECT isbn " +
            "FROM books " +
            "WHERE isbn=? ";
    public boolean isBook(String isbn) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlIsBook)) {
            ps.setString(1, isbn);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Книга ISBN="+isbn+" найдена в базе");
                return true;
            }
            else {
                System.out.println("Книга ISBN="+isbn+" в базе отсутствует");
                return false;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //добавление книги
    private String sqlAddBook = "INSERT INTO books (isbn, title, year_published, total_presents) VALUES (?,?,?,?)";
    public void addBook(String isbn, String title, Integer year, Integer count) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlAddBook)) {
            ps.setString(1, isbn);
            ps.setString(2, title);
            ps.setInt(3, year);
            ps.setInt(4, count);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("В таблицу books добавлена книга ISBN=" + isbn + " \"" + title+"\" "+year+" года издания в количестве "+count+" единиц");
            }
            else {
                System.out.println("!!!При добавлении книги ISBN=" + isbn + " \"" + title+"\" в таблицу books что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }


    //Возвращение количества свободных книг total_presents
    private String sqlGetBookTotal = "SELECT isbn, total_presents " +
            "FROM books " +
            "WHERE isbn=? ";
    public int getTotal(String isbn) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetBookTotal)) {
            ps.setString(1, isbn);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Количество свободных книг ISBN="+isbn+" - "+rs.getInt(2)+" экземпляра(-ов)");
                return rs.getInt(2);
            }
            else {
                System.out.println("Книга ISBN="+isbn+" в базе отсутствует");
                return -1;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //Изменение количества свободных книг total_presents
    private String sqlChangeBookTotal = "UPDATE books " +
            "SET total_presents = total_presents + ? " +
            "WHERE isbn=? ";
    public boolean ChangeTotal(String isbn, int step) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlChangeBookTotal)) {
            ps.setInt(1, step);
            ps.setString(2, isbn);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("Количество свободных книг ISBN="+isbn+" изменено на "+step);
                return true;
            }
            else {
                System.out.println("Книга ISBN="+isbn+" в базе отсутствует");
                return false;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }


}
