package utilities;

import configuration.DefValues;
import repositories.*;

import java.sql.SQLException;
import java.util.List;

public class LibUtil {

    //Процедура добавления новой книги
    public static boolean AddNewBook(String isbn, String title, Integer year, Integer count, List<Author> authors) throws SQLException {
        IO.println("Begin add book");
        Authors rep_authors=new Authors();
        Books rep_books=new Books();
        Books_Authors rep_b_a=new Books_Authors();
        Events rep_events=new Events();
        int a_id;

        //Добавление авторов книги
        for (Author author : authors) {
            //Проверка на отсутсвие автора в таблице authors
            if (rep_authors.isAuthor(author)==0) {
                IO.println("Begin add author"+author.getFullName()+"in authors.table");
                //Вызов формирования запроса добавления в таблицу authors
                rep_authors.addAuthor(author);
                //Вызов формирования запроса добавления в таблицу events
                rep_events.addEvent("Добавлен автор",author.getFullName());
            }
            else {
                IO.println("Ignore add author in authors.table");
            }
        }

        //Добавление книги
        //Проверка на отсутсвие книги в таблице books
        if (!rep_books.isBook(isbn)){
            IO.println("Begin add book ISBN="+isbn+" \""+title+"\" in books.table");
            //Вызов формирования запроса добавления в таблицу authors
            rep_books.addBook(isbn, title, year, count);
            //Вызов формирования запроса добавления в таблицу events
            rep_events.addEvent("Добавлена книга",isbn+", "+title+", "+year);
        }
        else {
            IO.println("Ignore add book in books.table");
        }

        //Добавление связи книга-автор

        for (Author author : authors) {
            a_id=rep_authors.isAuthor(author);
            //Проверка на отсутсвие связи в таблице books_authors
            if (!rep_b_a.isBookAuthor(isbn, a_id)) {
                IO.println("Begin add relation book-author ISBN=" + isbn + " <-> " + a_id + " in books_authors.table");
                //Вызов формирования запроса добавления в таблицу authors
                rep_b_a.addBookAuthor(isbn, a_id);
                //Вызов формирования запроса добавления в таблицу events
                rep_events.addEvent("Добавлена связь книга-автор", isbn + ", " + title + ", " + year+" <-> "+a_id);
            } else {
                IO.println("Ignore add relation book-author in books_authors.table");
            }
        }
        return true;
    }

    //Процедура добавления нового читателя
    public static boolean AddNewReader(String name) throws SQLException {
        IO.println("Begin add reader");
        Readers rep_readers=new Readers();
        Events rep_events=new Events();
        //int reader_id=rep_readers.isReader(name);

        //Проверка на отсутсвие читателя в таблице readers
        if (rep_readers.isReader(name)==0){
            IO.println("Begin add reader name="+name+" in readers.table");
            //Вызов формирования запроса добавления в таблицу authors
            rep_readers.addReader(name);
            rep_readers.changeLimit(rep_readers.isReader(name), DefValues.DEFAULT_LIMIT_BORROW_BOOKS.getValue());
            //Вызов формирования запроса добавления в таблицу events
            rep_events.addEvent("Добавлен читатель",name);
        }
        else {
            IO.println("Ignore add reader in readers.table");
        }
        return true;
    }

    //Процедура взятия книги читателем
    public static boolean BorrowBook(String name, String isbn) throws SQLException {
        IO.println("Reader begin borrow book");
        Books rep_books=new Books();
        Readers rep_readers=new Readers();
        In_Out rep_io=new In_Out();
        Events rep_events=new Events();
        int r_id=rep_readers.isReader(name);
        int io_id;

        //Существует ли читатель в библиотеке
        if (r_id==0) {return false;}

        //Существует ли книга в библиотеке
        if (!rep_books.isBook(isbn)) {return false;}

        //количество книг у читателя на руках
        if (!rep_readers.isNotLimitReached(r_id)) {return false;}

        //проверка нулевого остатка количества книг
        if (rep_books.getTotal(isbn)<=0) {return false;}

        //добавляем связь читатель-книга и получаем id связи
        io_id=rep_io.borrowBook(r_id,isbn);
        if (io_id>0) {
            boolean errChek=false;
            //изменяем total_presents на -1 в books.table
            if (rep_books.ChangeTotal(isbn,-1)) {
                //изменяем total_books_read на +1 в readers.table
                if (rep_readers.plusBook(r_id)) {
                    //логируем изменения
                    rep_events.addEvent("Добавлена связь читатель-книга",r_id+" <-> "+isbn);
                    rep_events.addEvent("total_presents-1","В книге ISBN "+isbn+" уменьшено значение свободных книг на 1");
                    rep_events.addEvent("total_books_read+1","У читателя ID="+r_id+" увеличено значение общего количества взятых книг на 1");
                    return true;
                }
                else {//Если увеличить total_books_read не удалось - изменяем изменяем total_presents на +1 в books.table и чекаем ошибку
                    rep_books.ChangeTotal(isbn,1);
                    errChek=true;
                }
            }
            else{
                errChek=true;
            }

            //Если что-то пошло не так - удаляем связь.
            if (errChek) {
                //-------------------delete io_id
                rep_io.delBorrowBook(io_id);
                return false;
            }
        }
        else {
            //если связь читатель-книга не добавлена
            IO.println("Ignore operetion borrow book");
            return false;
        }
        return true;
    }

    //Процедура возвращения книги читателем
    public static boolean backBook(String name, String isbn) throws SQLException {
        IO.println("Reader begin return book");
        Books rep_books=new Books();
        Readers rep_readers=new Readers();
        In_Out rep_io=new In_Out();
        Events rep_events=new Events();
        int r_id=rep_readers.isReader(name);
        int io_id=rep_io.isReaderBookNotBack(r_id,isbn);

        //Существует ли читатель в библиотеке
        if (r_id==0) {return false;}

        //Существует ли книга в библиотеке
        if (!rep_books.isBook(isbn)) {return false;}

        //Существует ли связь читатель-книга с пустой датой возврата
        if (io_id==0) {return false;}

        //Увеличиваем счетчик свободных книг
        if (rep_books.ChangeTotal(isbn,1)) {
            //вносим дату возврата returned_at в in_out.table
            if (rep_io.setReturnDate(io_id)) {
                //логируем изменения
                rep_events.addEvent("В связь читатель-книга ",r_id+" <-> "+isbn+" добавлена дата возврата книги");
                rep_events.addEvent("total_presents+1","В книге ISBN "+isbn+" увеличено значение свободных книг на 1");
                return true;
            }
            else {return false;}
        }
        else {return false;}
    }


}
