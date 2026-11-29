package dk.kea.projekt3_gruppe_3.Model;

public enum CarStatus {
    AVAILABLE("Ledig"),
    RENTED("Udlejet"),
    RETURNED("Tilbageleveret"),
    DAMAGED("Skadet"),
    READY_FOR_TRANSPORT("Klar til transport");

    private final String displayName;

    CarStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
