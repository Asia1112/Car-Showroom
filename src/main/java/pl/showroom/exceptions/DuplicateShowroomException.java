package pl.showroom.exceptions;

public class DuplicateShowroomException extends Exception {
    public DuplicateShowroomException(String name) {
        super("Salon o nazwie '" + name + "' już istnieje.");
    }
}
