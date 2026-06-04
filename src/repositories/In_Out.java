package repositories;

import configuration.DBConnection;
import configuration.DefValues;
import lombok.Builder;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class In_Out {

    //Вывести все связи читатель-книга
    private String sqlGetAllInOut = "select * from in_out";
    public void getAllInOut() throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetAllInOut)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("ID\tID_R\tISBN\tDATE_BGN\tDATE_END\tDATE_FACT");
            while (rs.next()) {
                System.out.println(rs.getInt("in_out_id")+
                        "\t"+rs.getInt("reader_id")+
                        "\t"+rs.getString("isbn")+
                        "\t"+rs.getDate("borrowed_at")+
                        "\t"+rs.getDate("due_date")+
                        "\t"+rs.getDate("returned_at")
                );
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //добавление взятия книги
    private String sqlBorrowBook = "INSERT INTO in_out (reader_id,isbn,borrowed_at,due_date) VALUES (?,?,?,?)";
    public int borrowBook(Integer reader_id, String isbn) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlBorrowBook, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reader_id);
            ps.setString(2, isbn);
            LocalDate now= LocalDate.now();
            ps.setObject(3, now);
            ps.setObject(4, now.plusDays(DefValues.DAYS_BOOK_ON_HAND.getValue()));
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("В таблицу in_out добавлена связь читатель-книга id("+reader_id+")<->"+isbn);
                try (var generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1); // Возвращаем полученный in_out_id
                    }
                }
            }
            else {
                System.out.println("!!!При добавлении связи читатель-книга id("+reader_id+")<->"+isbn+" в таблицу in_out что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
        return 0;
    }

    //удаление записи про взятие книги
    private String sqlDelBorrowBook = "DELETE FROM in_out WHERE in_out_id = ?;";
    public void delBorrowBook(Integer in_out_id) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlDelBorrowBook)) {
            ps.setInt(1, in_out_id);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("Из таблицы in_out удалена связь читатель-книга id="+in_out_id);
            }
            else {
                System.out.println("!!!При удалении связи читатель-книга id="+in_out_id+" из таблицы in_out что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //Вернуть id связи читатель-книга у которого returned_at=NULL
    private String sqlIsReaderBookNotBack = "SELECT in_out_id,reader_id,isbn,returned_at FROM in_out WHERE reader_id=? AND isbn=? AND returned_at IS NULL";
    public int isReaderBookNotBack(int reader_id, String isbn) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlIsReaderBookNotBack)) {
            ps.setInt(1,reader_id);
            ps.setString(2,isbn);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Связь читатель-книга с пустой датой возврата найдена: ID="+ rs.getInt(1));
                return rs.getInt(1);
            }
            else {
                System.out.println("Связь читатель-книга с пустой датой возврата не найдена");
                return 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //изменение даты возврата returned_at
    private String sqlSetReturnDate = "UPDATE in_out SET returned_at = ? WHERE in_out_id = ?";
    public boolean setReturnDate(Integer in_out_id) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlSetReturnDate)) {
            ps.setObject(1, LocalDate.now());
            ps.setInt(2, in_out_id);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("В связь читатель-книга ID="+in_out_id+" изменена дата возврата книги");
                return true;
            }
            else {
                System.out.println("!!!При изменении даты возврата книги в связи читатель-книга ID="+in_out_id+" таблицы in_out что-то пошло не так..." );
                return false;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }


}
