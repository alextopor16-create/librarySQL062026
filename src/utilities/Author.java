package utilities;

import java.time.LocalDate;
import java.util.Date;

public class Author {
    private String fullName;
    private LocalDate birth;

    public Author(String fullName,LocalDate birth) {
        this.fullName = fullName;
        this.birth = birth;
    }

    public String getFullName() {return fullName;}

    public LocalDate getDate() {
        return birth;
    }

}
