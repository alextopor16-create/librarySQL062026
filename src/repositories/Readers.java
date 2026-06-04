package repositories;

import configuration.DBConnection;
import utilities.Author;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Readers {

    //Вывод всех читателей
    private String sqlGetReaders = "SELECT * FROM readers ORDER BY full_name";
    public void getAllReaders() throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetReaders)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("ID\tFIO\tREADEDBOOKS\tDATE_REG\tLIMITONHAND");
            while (rs.next()) {
                System.out.println(rs.getInt("reader_id")+
                        "\t"+rs.getString("full_name")+
                        "\t"+rs.getInt("total_books_read")+
                        "\t"+rs.getDate("registered_at")+
                        "\t"+rs.getInt("limit_books")
                );
            }
        } catch (SQLException ex) {

        }
    }


    //Проверка - существует ли читатель
    private String sqlIsReader = "SELECT reader_id,full_name " +
            "FROM readers " +
            "WHERE full_name=? ";
    public Integer isReader(String name) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlIsReader)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Читатель "+name+" найден в базе");
                return rs.getInt(1);
            }
            else {
                System.out.println("Читатель "+name+" в базе отсутствует");
                return 0;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //добавление читателя
    private String sqlAddReader = "INSERT INTO readers (full_name) VALUES (?)";
    public void addReader(String name) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlAddReader)) {
            ps.setString(1, name);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("В таблицу readers добавлен читатель: " + name);
            }
            else {
                System.out.println("!!!При добавлении читателя "+name+" в таблицу readers что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //изменение лимита взятия книг читаетелем
    private String sqlUpdateLimit = "UPDATE readers SET limit_books = ? WHERE reader_id = ?";
    public void changeLimit(int reader_id, int limit) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlUpdateLimit)) {
            ps.setInt(1, limit);
            ps.setInt(2, reader_id);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("Для читателя ID=" + reader_id + "изменен лимит книг \"на руки\" на "+limit+" книг(и)");
            }
            else {
                System.out.println("!!!Не удалось изменить лимит книг \"на руки\" для читателя ID="+reader_id+" в таблицe readers, что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //проверка лимита взятия книг читаетелем
    private String sqlIsNotLimitReached = "SELECT CASE WHEN COUNT(io.in_out_id) < r.limit_books THEN TRUE " +
            "ELSE FALSE END AS can_borrow " +
            "FROM readers r " +
            "LEFT JOIN in_out io ON r.reader_id = io.reader_id AND io.returned_at IS NULL " +
            "WHERE r.reader_id = ? " +
            "GROUP BY r.reader_id, r.limit_books";
    public boolean isNotLimitReached(int reader_id) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlIsNotLimitReached)) {
            ps.setInt(1, reader_id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBoolean(1);
            }
            else {
                return false;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }


    //увеличение total_books_read у читаетеля
    private String sqlPlusBook = "UPDATE readers SET total_books_read = total_books_read + 1 WHERE reader_id = ?";
    public boolean plusBook(int reader_id) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlPlusBook)) {
            ps.setInt(1, reader_id);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("Для читателя ID=" + reader_id + " увеличено общее количество прочитанных книг");
                return true;
            }
            else {
                System.out.println("!!!Не удалось увеличить общее количество прочитанных книг для читателя ID="+reader_id+" в таблицe readers, что-то пошло не так..." );
                return false;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }




}
