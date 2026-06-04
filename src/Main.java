import repositories.*;
import utilities.Author;
import utilities.LibUtil;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;

public class Main {
    static void main() throws SQLException, ParseException {
        Books rep_books=new Books();
        Authors rep_authors=new Authors();
        Books_Authors rep_b_a=new Books_Authors();
        Readers rep_readers=new Readers();
        In_Out rep_borrowJornal=new In_Out();
        Events rep_log=new Events();

        IO.println("All books:");
        rep_books.getAllBooks();
        IO.println("\nAll authors");
        rep_authors.getAllAuthors();
        IO.println("\nAll records Books_Authors");
        rep_b_a.getAllBooks_Authors();
        IO.println("\nAll Books in the Library");
        rep_b_a.getBooks_Authors();
        IO.println("\nAll readers");
        rep_readers.getAllReaders();
        IO.println("\nBorowed jornal");
        rep_borrowJornal.getAllInOut();
        IO.println("\nLog");
        rep_log.getAllEvents();

        //Предварительные установки
        //SimpleDateFormat sdf=new SimpleDateFormat("dd.MM.yyyy");
        //sdf.parse("26.10.1962")

        //Обработка добавления книги
        IO.println("\nОбработка добавления книги");
        if (LibUtil.AddNewBook(
                "978-5-389-14833-8",
                "Сказки барда Бидля",
                2018,4,
                List.of(
                    new Author("Джоан Роулинг", LocalDate.parse("1965-07-31")),
                    new Author("Мария Спивак",LocalDate.parse("1962-10-26")),
                    new Author("Лизбет Цвергер",LocalDate.parse("1954-01-01"))
                )
            )
        ){
            IO.println("Done");
        }
        else {
            IO.println("Somethings wrong...");
        }

        //Обработка добавления читателя
        IO.println("\nОбработка добавления читателя");
        if (LibUtil.AddNewReader("Шариков П.П.")){
            IO.println("Done");
        }
        else {
            IO.println("Somethings wrong...");
        }


        //Обработка взятия книги
        IO.println("\nОбработка взятия книги читателем");
        if (LibUtil.BorrowBook("Шариков П.П","978-5-17-072346-1")){
            IO.println("Done");
        }
        else {
            IO.println("Somethings wrong...");
        }

        //Обработка возвращения книги
        IO.println("\nОбработка возвращения книги читателем");
        if (LibUtil.backBook("Шариков П.П","978-5-17-072346-1")){
            IO.println("Done");
        }
        else {
            IO.println("Somethings wrong...");
        }

        /*

        */



    }
}
