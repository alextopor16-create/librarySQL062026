package repositories;

import configuration.DBConnection;
import utilities.Author;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Books_Authors {


    private String sqlGetAllBooks_Authors = "select * from books_authors";
    private String sqlGetBooks_Authors = "SELECT \n"+
            "ROW_NUMBER() OVER (ORDER BY b.title) AS row_num,\n" +
            "    b.title,\n" +
            "    STRING_AGG(a.full_name, ', ' ORDER BY a.full_name) AS full_name\n" +
            "FROM books_authors ba\n" +
            "JOIN books b ON ba.isbn = b.isbn\n" +
            "JOIN authors a ON ba.author_id = a.author_id\n" +
            "GROUP BY b.title\n" +
            "ORDER BY b.title;\n";

    //Вывод всех связей книги-авторы
    public void getAllBooks_Authors() throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetAllBooks_Authors)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("ISBN\t\t\t\tAUTHORS");
            while (rs.next()) {
                System.out.println(rs.getString("isbn")+
                        "\t"+rs.getInt("author_id")
                );
            }
        } catch (SQLException ex) {

        }
    }

    //Вывод всех связей книги-авторы в удобочитаемом варианте
    public void getBooks_Authors() throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetBooks_Authors)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("NUM\tTITLE\t\t\t\tAUTHORS");
            while (rs.next()) {
                System.out.println(rs.getInt("row_num")+
                        "\t"+rs.getString("title")+
                        "\t"+rs.getString("full_name")
                );
            }
        } catch (SQLException ex) {

        }
    }


    //Проверка - существует ли связь книга-автор
    private String sqlIsBookAuthor = "SELECT isbn,author_id " +
            "FROM books_authors " +
            "WHERE isbn=? " +
            "AND author_id=?";
    public boolean isBookAuthor(String isbn, Integer id) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlIsBookAuthor)) {
            ps.setString(1, isbn);
            ps.setInt(2, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Связь книга-автор "+isbn+"<->"+id+" найдена в базе");
                return true;
            }
            else {
                System.out.println("Связь книга-автор "+isbn+"<->"+id+" в базе отсутствует");
                return false;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //добавление связи книга-автор
    private String sqlAddBookAuthor = "INSERT INTO books_authors (isbn,author_id) VALUES (?,?)";
    public void addBookAuthor(String isbn, Integer id) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlAddBookAuthor)) {
            ps.setString(1, isbn);
            ps.setInt(2, id);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("В таблицу books_authors добавлена связь книга-автор "+isbn+"<->"+id);
            }
            else {
                System.out.println("!!!При добавлении связи книга-автор "+isbn+"<->"+id+" в таблицу books_authors что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }



}
