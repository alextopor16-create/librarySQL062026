package repositories;

import configuration.DBConnection;
import utilities.Author;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Events {
    private String sqlGetAllEvents = "select * from event_log";

    //Вывод всех событий
    public void getAllEvents() throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlGetAllEvents)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("ID\tDATETIME\tTYPE\tTEXT");
            while (rs.next()) {
                System.out.println(rs.getInt("log_id")+
                        "\t"+rs.getDate("time_change")+
                        "\t"+rs.getString("event_type")+
                        "\t"+rs.getString("event_text")
                );
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

    //добавление события
    private String sqlAddEvent = "INSERT INTO event_log (event_type,event_text) VALUES (?,?)";
    public void addEvent(String type, String txt) throws SQLException {
        try (Connection con = DBConnection.connect();
             var ps = con.prepareStatement(sqlAddEvent)) {
            ps.setString(1, type);
            ps.setString(2, txt);
            int rs = ps.executeUpdate();
            if (rs > 0) {
                System.out.println("В таблицу event_log добавлено событие: " + type + " с текстом: " + txt);
            }
            else {
                System.out.println("!!!При добавлении события "+type+" в таблицу event_log что-то пошло не так..." );
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }

}
