package configuration;

public enum DefValues {
    DEFAULT_LIMIT_BORROW_BOOKS("Значение по-умолчанию количества книг, которое может взять читатель",3),
    DAYS_BOOK_ON_HAND("Количество дней, на которое выдается книга",3);

    String msg;
    int val;

    DefValues(String msg, int val) {
        this.msg = msg;
        this.val = val;
    }

    public String getMsg() {
        return msg;
    }

    public int getValue() {
        return val;
    }
}
