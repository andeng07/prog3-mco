package ph.edu.dlsu.kiosk.model.common;

public interface Available {
    boolean isAvailable();
    boolean makeAvailable();
    boolean isUnavailable();
    boolean makeUnavailable();
}
