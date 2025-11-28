package pl.showroom.exceptions;

public class NoShowroomSelectedException extends Exception {
    public NoShowroomSelectedException() {
        super("Nie wybrano żadnego salonu.");
    }

    public NoShowroomSelectedException(String message) {
        super(message);
    }
}
